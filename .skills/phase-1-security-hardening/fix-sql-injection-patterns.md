# Skill: Fix SQL Injection Vulnerabilities

**Phase**: 1 - Security Hardening
**Priority**: CRITICAL (blocks production deployment)
**Effort**: ~5 days (2 developers)
**Prerequisite**: None (can be done first)

---

## Problem Statement

The legacy application uses **dynamic SQL with string concatenation** in all 4 DAO classes, creating SQL injection vulnerabilities.

**Evidence**:
- ClienteDAO.java:34-36 (INSERT with string concatenation)
- ProdutoDAO.java:30-33 (INSERT), 90-93 (UPDATE), 130 (SELECT LIKE)
- FornecedorDAO.java:33-36 (INSERT), 97-98 (UPDATE)
- FuncionarioDAO.java:34-37 (INSERT), 99-101 (UPDATE)

**Total instances**: 22 vulnerable SQL statements

**Risk**: Attacker can inject SQL to bypass authentication, exfiltrate data, or delete records.

---

## Current Pattern (Vulnerable)

```java
// ClienteDAO.java:34-36 (VULNERABLE)
String sql = "INSERT INTO cliente (nome, cpf, endereco, numero, complemento, " +
             "cidade, estado, cep, telefone, email) VALUES ('" + nome + "','" + 
             cpf + "','" + endereco + "',...";
stmt.execute(sql);

// ProdutoDAO.java:130 (VULNERABLE - LIKE search)
String sql = "SELECT * FROM produto WHERE descricao LIKE '%" + termo + "%'";
ResultSet rs = stmt.executeQuery(sql);
```

### What's Wrong?
- If `nome` contains `' OR '1'='1`, the SQL becomes: `INSERT INTO cliente (...) VALUES ('', ' OR '1'='1', ...)`
- The attacker escapes the string, breaks query logic, and injects their own SQL

---

## Target Pattern (Parameterized Queries)

```java
// SECURE: Parameterized query with PreparedStatement
String sql = "INSERT INTO cliente (nome, cpf, endereco, numero, complemento, " +
             "cidade, estado, cep, telefone, email) VALUES (?, ?, ?, ...)";
PreparedStatement pstmt = conn.prepareStatement(sql);
pstmt.setString(1, nome);
pstmt.setString(2, cpf);
pstmt.setString(3, endereco);
// ... set remaining parameters
pstmt.executeUpdate();
pstmt.close();

// SECURE: Parameterized LIKE query
String sql = "SELECT * FROM produto WHERE descricao LIKE ?";
PreparedStatement pstmt = conn.prepareStatement(sql);
pstmt.setString(1, "%" + termo + "%");
ResultSet rs = pstmt.executeQuery();
```

### Why This Works?
- Database driver separates **SQL structure** (template) from **data** (parameters)
- Attacker-supplied values cannot break query logic
- Parameters automatically escaped based on data type

---

## Copilot Prompt (Copy & Paste)

Use this prompt with Copilot to refactor each DAO class:

```
I need to refactor SQL injection vulnerabilities in [FILENAME] by converting 
dynamic SQL statements to parameterized queries using PreparedStatement.

File: [FILENAME]
Issues:
- Lines [LINE_RANGE]: String concatenation in SQL statements
- Create queries with ? placeholders instead of concatenating strings
- Set parameters using pstmt.setString(), pstmt.setInt(), etc.
- Add try-with-resources (try (...)) for automatic resource cleanup

Constraints:
- Keep the same SQL logic (same WHERE clauses, ORDER BY, etc.)
- Maintain backward compatibility (same method signatures)
- Add null checks for parameters
- Close all PreparedStatements in finally block or try-with-resources

Please refactor all SQL statements in this file to use parameterized queries.
```

---

## Step-by-Step Execution

### Step 1: Audit Each DAO File

Run this command to find all vulnerable patterns:
```bash
grep -n "LIKE\|INSERT\|UPDATE\|DELETE\|SELECT" SISTEMA-JAVA/src/dao/*.java | \
  grep -E "\+.*\+.*\+|\".*\+|concatenate" | head -30
```

**Expected output** (sample):
```
ClienteDAO.java:34:... VALUES ('" + nome + "','" + cpf
ClienteDAO.java:35:endereco + "','" + numero + "')";
ProdutoDAO.java:30:... VALUES ('" + descricao + "','" + marca
```

### Step 2: Start with ClienteDAO.java (Simplest DAO)

**Show Copilot the problematic code**:
```
Here's the CREATE method in ClienteDAO.java (lines 34-36):

    String sql = "INSERT INTO cliente (nome, cpf, endereco, numero, complemento, " +
                 "cidade, estado, cep, telefone, email) VALUES ('" + nome + "','" + 
                 cpf + "','" + endereco + "',...";
```

**Ask Copilot**:
```
Refactor this to use PreparedStatement with parameterized queries. 
Include null checks and try-with-resources.
```

**Expected output**: Copilot generates code like:
```java
public void criar(String nome, String cpf, String endereco, ...) {
    String sql = "INSERT INTO cliente (nome, cpf, endereco, numero, complemento, " +
                 "cidade, estado, cep, telefone, email) VALUES (?, ?, ?, ?)";
    
    try (PreparedStatement pstmt = Conexao.connect().prepareStatement(sql)) {
        pstmt.setString(1, nome);
        pstmt.setString(2, cpf);
        pstmt.setString(3, endereco);
        // ... set remaining parameters
        pstmt.executeUpdate();
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
```

### Step 3: Generate Fixes for All Methods

**For CREATE methods**: Copy the pattern above to all INSERT statements
**For UPDATE methods**: Convert WHERE clause parameters
**For DELETE methods**: Convert WHERE clause parameters  
**For READ methods**: Convert all SELECT statements (including LIKE clauses)

### Step 4: Handle Special Cases

#### LIKE Searches (ProdutoDAO.java:130)
```java
// BEFORE (vulnerable)
String sql = "SELECT * FROM produto WHERE descricao LIKE '%" + termo + "%'";

// AFTER (parameterized)
String sql = "SELECT * FROM produto WHERE descricao LIKE ?";
pstmt.setString(1, "%" + termo + "%");
```

#### IN Clauses (if any exist)
```java
// BEFORE (vulnerable)
String sql = "SELECT * FROM cliente WHERE id IN (" + ids + ")";

// AFTER (parameterized - less common)
String sql = "SELECT * FROM cliente WHERE id IN (?, ?, ?)";
pstmt.setInt(1, ids[0]);
pstmt.setInt(2, ids[1]);
// ... or use dynamic query building with Spring Data JPA (Phase 2)
```

### Step 5: Testing

Create a simple test for each DAO method:

```java
@Test
public void testCreateClienteWithSqlInjection() {
    ClienteDAO dao = new ClienteDAO();
    
    // This should NOT execute SQL injection
    String maliciousName = "'; DROP TABLE cliente; --";
    
    dao.criar(maliciousName, "999999999", ...);
    
    // Verify table still exists and data was inserted safely
    List<ClienteWrite> clientes = dao.listar();
    assertEquals(1, clientes.size());
    assertEquals(maliciousName, clientes.get(0).getNome()); // Name is literal, not executed
}
```

---

## Validation Checklist

- [ ] **ClienteDAO.java**: All 4 CRUD methods use PreparedStatement
  - [ ] CREATE (INSERT)
  - [ ] READ (SELECT)
  - [ ] UPDATE
  - [ ] DELETE (if exists)
  
- [ ] **ProdutoDAO.java**: All 5 methods refactored
  - [ ] CREATE, READ, UPDATE, DELETE, searchByDescription
  
- [ ] **FornecedorDAO.java**: All 4 CRUD methods refactored
  
- [ ] **FuncionarioDAO.java**: All 4 CRUD methods refactored

- [ ] **Code Quality**:
  - [ ] No string concatenation in SQL statements
  - [ ] All parameters set using pstmt.setString/setInt/etc.
  - [ ] Try-with-resources used for PreparedStatement cleanup
  - [ ] Null checks for all input parameters

- [ ] **Testing**:
  - [ ] Unit tests pass for all CRUD methods
  - [ ] SQL injection test passes (malicious input handled safely)
  - [ ] Integration tests pass against test database

- [ ] **Security Review**:
  - [ ] No `Statement` class used (only `PreparedStatement`)
  - [ ] No string concatenation in SQL (grep: `".*+.*"` returns 0 matches)
  - [ ] Code review checklist passed (see [../../.instructions/security-checklist.md](../../.instructions/security-checklist.md))

---

## Common Pitfalls

### ❌ Pitfall 1: Forgetting Parameters in WHERE Clauses

```java
// WRONG
String sql = "DELETE FROM cliente WHERE id = " + id;  // Still vulnerable!

// CORRECT
String sql = "DELETE FROM cliente WHERE id = ?";
pstmt.setInt(1, id);
```

### ❌ Pitfall 2: Concatenating LIKE Term

```java
// WRONG
String sql = "SELECT * FROM produto WHERE descricao LIKE '%?%'";  // ? is literal
pstmt.setString(1, termo);

// CORRECT
String sql = "SELECT * FROM produto WHERE descricao LIKE ?";
pstmt.setString(1, "%" + termo + "%");  // Concatenate wildcard OUTSIDE the query
```

### ❌ Pitfall 3: Not Closing PreparedStatement

```java
// WRONG - Resource leak
PreparedStatement pstmt = conn.prepareStatement(sql);
pstmt.executeUpdate();
// pstmt is never closed → connection pool exhausted

// CORRECT - Try-with-resources
try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.executeUpdate();
}  // Automatically closed
```

### ❌ Pitfall 4: Mixing String Concatenation and Parameters

```java
// WRONG
String sql = "SELECT * FROM cliente WHERE nome LIKE '%" + termo + "%' AND estado = ?";

// CORRECT
String sql = "SELECT * FROM cliente WHERE nome LIKE ? AND estado = ?";
pstmt.setString(1, "%" + termo + "%");
pstmt.setString(2, estado);
```

---

## Effort Breakdown

| Task | Time | Owner |
|------|------|-------|
| Refactor ClienteDAO.java (4 methods) | 1 day | Dev 1 |
| Refactor ProdutoDAO.java (5 methods, incl. search) | 1 day | Dev 1 |
| Refactor FornecedorDAO.java (4 methods) | 1 day | Dev 2 |
| Refactor FuncionarioDAO.java (4 methods) | 1 day | Dev 2 |
| Write + run tests (all DAOs) | 1 day | QA |
| **Total** | **5 days** | |

---

## Success Criteria

✅ **All 22 SQL injection instances refactored to parameterized queries**
✅ **No string concatenation in SQL statements (grep returns 0 matches)**
✅ **Unit tests pass (>70% coverage)**
✅ **SQL injection test passes (malicious input handled)**
✅ **Code review approved by security lead**

---

## Next Steps

Once this skill is complete:
1. Move to **[externalize-credentials.md](externalize-credentials.md)** to remove hardcoded database passwords
2. Then **[setup-connection-pooling.md](setup-connection-pooling.md)** to fix connection leaks
3. Finally **[implement-structured-logging.md](implement-structured-logging.md)** to replace System.out.println

Together, these 4 Phase 1 skills eliminate critical vulnerabilities and prepare the codebase for Spring Boot migration.
