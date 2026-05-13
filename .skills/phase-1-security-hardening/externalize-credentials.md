# Skill: Externalize Credentials from Code

**Phase**: 1 - Security Hardening
**Priority**: CRITICAL (secrets exposure)
**Effort**: ~2 days (1-2 developers)
**Prerequisite**: None (can be done in parallel with SQL injection fixes)

---

## Problem Statement

The legacy application **hardcodes database credentials** in source code and plaintext files.

**Evidence**:
- Conexao.java:14-16 - `public static String url, usr, pass` as class fields
- ReadFiles.java:10-12 - Reads `ip.txt`, `usr.txt`, `pass.txt` from filesystem
- ip.txt, usr.txt - Plaintext files in workspace root containing credentials

**Risk**: 
- Credentials visible in source code repositories (even private repos)
- Plaintext files accessible to any process on the server
- When code is deployed to containers, credentials leak in logs or are readable in filesystem
- Credentials not rotated; if compromised, attacker has permanent access

---

## Current Pattern (Insecure)

```java
// Conexao.java:14-16 (INSECURE)
public class Conexao {
    public static String url = "jdbc:postgresql://localhost:5432/sistema";
    public static String usr = "admin";
    public static String pass = "senha123";  // Hardcoded!
    
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(url, usr, pass);
    }
}

// ReadFiles.java:10-12 (INSECURE - reads from plaintext files)
private String readurl() {
    try (BufferedReader br = new BufferedReader(new FileReader("ip.txt"))) {
        return br.readLine();
    }
}
```

### What's Wrong?
- Credentials in source code → visible in Git history forever
- Plaintext files → readable by anyone with filesystem access
- No way to change credentials without redeploying code
- Auditing impossible (no central secret management)

---

## Target Pattern (Secure)

```java
// Secure: Read from environment variables
public class Conexao {
    private static final String url = System.getenv("DB_URL");
    private static final String usr = System.getenv("DB_USER");
    private static final String pass = System.getenv("DB_PASSWORD");
    
    public static Connection connect() throws SQLException {
        if (url == null || usr == null || pass == null) {
            throw new IllegalStateException("Database credentials not configured via environment");
        }
        return DriverManager.getConnection(url, usr, pass);
    }
}

// Later: Azure Key Vault provides credentials to environment variables
// Spring Boot: Use @ConfigurationProperties to inject from properties files
```

---

## Copilot Prompt (Copy & Paste)

```
I need to refactor credential management in the legacy application to remove 
hardcoded passwords and read from environment variables instead.

Current state:
- Conexao.java has public static fields: url, usr, pass (lines 14-16)
- ReadFiles.java reads credentials from plaintext files (lines 10-12)
- ip.txt, usr.txt, pass.txt files contain plaintext credentials

Target state:
- Remove all hardcoded credentials from Conexao.java
- Replace with System.getenv() calls
- Validate that all required environment variables are set
- Provide clear error message if credentials are missing
- Remove ReadFiles.java file entirely (no longer needed)
- Update all code that calls ReadFiles.readurl(), ReadFiles.readusr(), etc.

Constraints:
- Maintain backward compatibility: if env var not set, throw clear error (not silent failure)
- Document required environment variables (see list below)
- No changes to database schema or connection logic

Please refactor the credential loading code.
```

---

## Step-by-Step Execution

### Step 1: List All Credential Usage

Run this to find all places credentials are referenced:
```bash
# In SISTEMA-JAVA codebase
grep -rn "url\|usr\|pass\|Conexao\|ReadFiles" \
  --include="*.java" SISTEMA-JAVA/src/ | \
  grep -E "ReadFiles\.|Conexao\." | head -20
```

**Expected output**:
```
view/ClienteView.java:25: try { Conexao.connect(); ...
view/ProdutosView.java:40: ReadFiles.readurl();
dao/ClienteDAO.java:18: Connection con = Conexao.connect();
...
```

Document all files that use `Conexao.connect()` or `ReadFiles` methods.

### Step 2: Refactor Conexao.java

Replace hardcoded credentials with environment variables:

```java
public class Conexao {
    private static final String DB_URL = System.getenv("DB_URL");
    private static final String DB_USER = System.getenv("DB_USER");
    private static final String DB_PASSWORD = System.getenv("DB_PASSWORD");
    
    public static Connection connect() throws SQLException {
        // Validate environment variables are set
        if (DB_URL == null || DB_USER == null || DB_PASSWORD == null) {
            throw new IllegalStateException(
                "Database credentials not configured. Set DB_URL, DB_USER, DB_PASSWORD environment variables."
            );
        }
        
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
```

### Step 3: Remove ReadFiles.java

Delete the file entirely:
```bash
rm SISTEMA-JAVA/src/control/ReadFiles.java
```

Update any imports:
```bash
grep -rn "import.*ReadFiles" SISTEMA-JAVA/src/ --include="*.java"
```

Remove all imports of ReadFiles from affected files.

### Step 4: Update Configuration for Local Development

Create a `.env` file for local development (DO NOT commit to Git):

```env
# .env (add to .gitignore)
DB_URL=jdbc:postgresql://localhost:5432/sistema
DB_USER=postgres
DB_PASSWORD=postgres
```

For local testing, load this file before running:
```bash
# Bash/Linux
source .env
java -cp ... MainClass

# Or set individually
export DB_URL=jdbc:postgresql://localhost:5432/sistema
export DB_USER=postgres
export DB_PASSWORD=postgres
```

### Step 5: Update Tests

Add a test that validates credentials are required:

```java
@Test
public void testConnectionRequiresEnvironmentVariables() {
    // Simulate missing env var by clearing it temporarily
    String originalUrl = System.getenv("DB_URL");
    
    try {
        // In a real test, you'd use a library like awaitility 
        // to mock System.getenv(), but for now just verify:
        assertNotNull(Conexao.connect());  // Should succeed if env vars set
    } catch (IllegalStateException e) {
        assertTrue(e.getMessage().contains("Database credentials not configured"));
    }
}
```

### Step 6: Document Required Environment Variables

Create a `.env.example` file to document what's needed:

```env
# .env.example (commit this to Git, NOT the actual secrets)
DB_URL=jdbc:postgresql://DATABASE_HOST:5432/DATABASE_NAME
DB_USER=DATABASE_USER
DB_PASSWORD=DATABASE_PASSWORD
```

Include in README.md:
```markdown
## Local Development

1. Copy `.env.example` to `.env`
2. Update `.env` with your local database credentials
3. Run: `source .env && java -cp ... MainClass`

## Production (Azure)

Database credentials are provided by Azure Key Vault and injected as environment variables 
when the container starts. See [deployment-guide.md](../docs/deployment-guide.md).
```

---

## Azure Integration (Phase 3/4)

Once you reach containerization and IaC phases, credentials will flow like this:

```
┌──────────────────────────────┐
│   Azure Key Vault            │
│   - db_url                   │
│   - db_user                  │
│   - db_password              │
└──────────────┬───────────────┘
               │
               ▼
┌──────────────────────────────┐
│   Bicep Template             │
│   - Secrets reference        │
│   - Inject to Container Apps │
└──────────────┬───────────────┘
               │
               ▼
┌──────────────────────────────┐
│   Container Apps Environment │
│   - DB_URL (from Vault)      │
│   - DB_USER (from Vault)     │
│   - DB_PASSWORD (from Vault) │
└──────────────┬───────────────┘
               │
               ▼
┌──────────────────────────────┐
│   Running Container          │
│   Conexao.connect()          │
│   reads System.getenv()      │
└──────────────────────────────┘
```

### Bicep Example (Phase 4):
```bicep
resource containerApp 'Microsoft.App/containerApps@2023-04-01-preview' = {
  properties: {
    template: {
      containers: [
        {
          env: [
            {
              name: 'DB_URL'
              secretRef: 'db-url'  // References Key Vault secret
            }
            {
              name: 'DB_USER'
              secretRef: 'db-user'
            }
            {
              name: 'DB_PASSWORD'
              secretRef: 'db-password'
            }
          ]
        }
      ]
    }
    secrets: [
      {
        name: 'db-url'
        keyVaultUrl: '${keyVault.properties.vaultUri}secrets/db-url'
        identity: 'System'
      }
      // ... repeat for db-user, db-password
    ]
  }
}
```

---

## Validation Checklist

- [ ] **Code Changes**:
  - [ ] Conexao.java uses `System.getenv()` for DB_URL, DB_USER, DB_PASSWORD
  - [ ] No hardcoded credentials remain in any .java file
  - [ ] ReadFiles.java deleted
  - [ ] All imports of ReadFiles removed

- [ ] **Configuration**:
  - [ ] `.env.example` committed to Git (with dummy values)
  - [ ] `.env` added to `.gitignore` (actual secrets not committed)
  - [ ] README.md documents how to set environment variables

- [ ] **Testing**:
  - [ ] Unit tests pass with environment variables set
  - [ ] Tests fail gracefully if environment variables missing
  - [ ] Local development runs with sourced `.env` file

- [ ] **Security Review**:
  - [ ] No credentials in Git history (verify: `git log -p --all | grep -i password | wc -l` = 0)
  - [ ] No plaintext credential files in workspace
  - [ ] Code review approved by security lead

---

## Common Pitfalls

### ❌ Pitfall 1: Committing Actual Secrets

```bash
# WRONG - Never commit actual credentials!
git add .env
git commit -m "Add database credentials"

# CORRECT - Only commit .env.example (template)
git add .env.example
echo ".env" >> .gitignore
git add .gitignore
```

### ❌ Pitfall 2: Silent Failure if Env Vars Missing

```java
// WRONG
private static final String DB_URL = System.getenv("DB_URL");  // Returns null if not set

// CORRECT
private static final String DB_URL = System.getenv("DB_URL");
if (DB_URL == null) {
    throw new IllegalStateException("DB_URL environment variable not set");
}
```

### ❌ Pitfall 3: Logging Credentials

```java
// WRONG
System.out.println("Connecting to: " + DB_URL + " as user: " + DB_USER);
// Output: "Connecting to: jdbc:postgresql://localhost:5432/sistema as user: admin"
// This logs credentials!

// CORRECT
System.out.println("Connecting to database...");  // Don't log connection details
```

### ❌ Pitfall 4: Hardcoding Env Var Names

```java
// WRONG - Magic strings scattered everywhere
String url = System.getenv("DATABASE_URL");
String user = System.getenv("POSTGRES_USER");
String pass = System.getenv("DB_PASS");
// Inconsistent naming!

// CORRECT - Define constants
private static final String ENV_DB_URL = "DB_URL";
private static final String ENV_DB_USER = "DB_USER";
private static final String ENV_DB_PASSWORD = "DB_PASSWORD";

String url = System.getenv(ENV_DB_URL);
```

---

## Effort Breakdown

| Task | Time | Owner |
|------|------|-------|
| Refactor Conexao.java (remove hardcoded fields) | 0.5 day | Dev 1 |
| Remove ReadFiles.java and update imports | 0.5 day | Dev 1 |
| Create .env.example and update README | 0.5 day | Dev 1 |
| Write tests for credential loading | 0.5 day | QA |
| **Total** | **2 days** | |

---

## Success Criteria

✅ **No hardcoded credentials in source code**
✅ **All credentials read from environment variables**
✅ **ReadFiles.java deleted and removed from all imports**
✅ **.env.example committed to Git (template only)**
✅ **.env added to .gitignore (secrets not versioned)**
✅ **Tests pass with environment variables set**
✅ **Clear error message if credentials missing**

---

## Next Steps

Once this skill is complete:
1. Move to **[setup-connection-pooling.md](setup-connection-pooling.md)** to fix connection leaks
2. Then **[implement-structured-logging.md](implement-structured-logging.md)** to replace System.out.println
3. In Phase 3-4, credentials will be injected from Azure Key Vault via Bicep templates

Together with SQL injection fixes, this completes critical security hardening for Phase 1.
