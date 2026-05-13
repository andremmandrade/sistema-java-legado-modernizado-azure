# Skill: Implement Structured Logging

**Phase**: 1 - Security Hardening
**Priority**: HIGH (observability baseline)
**Effort**: ~3 days
**Prerequisite**: None (independent skill)

---

## Problem Statement

The application uses **System.out.println() and JOptionPane** for logging, making it impossible to search, filter, or aggregate logs in production.

**Evidence**:
- 81+ instances of `System.out.println()`, `System.err.println()` across DAO, View, and Control classes
- No logging configuration (no Logback, Log4j)
- No log levels (DEBUG, INFO, WARN, ERROR)
- No timestamps or context (which method? which user?)
- Empty catch blocks with silent failures

**Risk**:
- In production, logs go to console → no persistence, no history
- Cannot troubleshoot customer issues (logs are gone)
- Cannot detect security incidents (no audit trail)
- Cannot correlate logs across services (Phase 2-5)

---

## Current Pattern (Insecure)

```java
// ClienteDAO.java (typical example)
public List<ClienteWrite> listar() {
    try {
        Connection con = Conexao.connect();
        Statement stmt = con.createStatement();
        
        System.out.println("SELECT cliente");  // No timestamp, no level
        ResultSet rs = stmt.executeQuery("SELECT * FROM cliente");
        
        // ... process results ...
        return clientes;
    } catch (SQLException e) {
        // Silent failure - no logging!
        e.printStackTrace();  // Goes to stderr, not captured
        return null;
    }
}

// View code
public class ClienteView extends JFrame {
    public void updateTable() {
        System.out.println("Updating table...");  // For debugging only
        System.out.println("Loaded " + count + " records");
    }
}
```

### What's Wrong?
- No timestamps → cannot determine when issue occurred
- No log levels → all output is equal, hard to filter
- System.out → goes to console, lost on restart
- Not compatible with structured logging (JSON) needed for cloud observability
- Cannot route logs to Azure Application Insights (Phase 3)

---

## Target Pattern (SLF4J + Logback)

> **⚠️ Note**: Phase 1 uses SLF4J + Logback for simplicity. In Phase 3 (containerization), 
> we'll integrate **OpenTelemetry** for distributed tracing across microservices. 
> See [ADR-0003-observability.md](../../docs/sdd/09-adr/ADR-0003-observability.md) for details.

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClienteDAO {
    private static final Logger logger = LoggerFactory.getLogger(ClienteDAO.class);
    
    public List<ClienteWrite> listar() {
        try {
            logger.debug("Starting cliente list query");  // DEBUG level
            
            Connection con = Conexao.connect();
            Statement stmt = con.createStatement();
            
            ResultSet rs = stmt.executeQuery("SELECT * FROM cliente");
            List<ClienteWrite> clientes = new ArrayList<>();
            
            while (rs.next()) {
                clientes.add(/* ... */);
            }
            
            logger.info("Successfully loaded {} clientes", clientes.size());  // INFO with context
            return clientes;
        } catch (SQLException e) {
            logger.error("Failed to load clientes", e);  // ERROR with exception
            return null;
        }
    }
}
```

**With Logback configuration**, output becomes:

```
2026-05-13 09:15:23.456 [main] DEBUG dao.ClienteDAO - Starting cliente list query
2026-05-13 09:15:23.512 [main] INFO  dao.ClienteDAO - Successfully loaded 42 clientes
2026-05-13 09:15:24.100 [main] DEBUG dao.ClienteDAO - Starting cliente list query
2026-05-13 09:15:24.150 [main] ERROR dao.ClienteDAO - Failed to load clientes
  java.sql.SQLException: Connection timeout
    at com.zaxxer.hikari.HikariDataSource.getConnection(HikariDataSource.java:128)
    at dao.Conexao.connect(Conexao.java:40)
```

Benefits:
- Timestamps for every log
- Log levels for filtering (DEBUG, INFO, WARN, ERROR)
- Class/method context (which code logged this?)
- Exception stack traces for debugging
- Can be routed to files, Azure Application Insights, Splunk, etc.

---

## Copilot Prompt (Copy & Paste)

```
I need to replace all System.out.println() and JOptionPane calls with structured 
logging using SLF4J + Logback.

Current state:
- 81+ instances of System.out.println() and System.err.println()
- No logging framework
- Empty catch blocks with silent failures
- No context (timestamps, method names, etc.)

Target state:
- Add SLF4J + Logback dependencies
- Replace all System.out.println with logger.info/debug/warn/error
- Replace empty catch blocks with proper error logging
- Create logback.xml configuration (DEBUG in dev, INFO in prod)
- Add logger instance to all classes (static final Logger)
- Include context in logs (object counts, IDs, user actions)

Constraints:
- Maintain same functionality (just change logging mechanism)
- Log sensitive data only at DEBUG level (production will filter)
- Error logs must include exception stack traces
- Configuration file supports environment-specific levels

Please refactor all logging to use SLF4J.
```

---

## Step-by-Step Execution

### Step 1: Add SLF4J + Logback Dependencies

Update `pom.xml`:

```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.slf4j</groupId>
    <artifactId>slf4j-api</artifactId>
    <version>2.0.9</version>
</dependency>

<dependency>
    <groupId>ch.qos.logback</groupId>
    <artifactId>logback-classic</artifactId>
    <version>1.4.11</version>
</dependency>
```

### Step 2: Create Logback Configuration

Create `src/main/resources/logback.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <!-- Console appender for development -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>
                %d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n
            </pattern>
        </encoder>
    </appender>

    <!-- File appender for production -->
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/application.log</file>
        <encoder>
            <pattern>
                %d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n
            </pattern>
        </encoder>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <fileNamePattern>logs/application-%d{yyyy-MM-dd}.%i.log</fileNamePattern>
            <maxFileSize>100MB</maxFileSize>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
    </appender>

    <!-- Development: verbose logging -->
    <logger name="dao" level="DEBUG" />
    <logger name="view" level="DEBUG" />
    <logger name="control" level="DEBUG" />
    
    <!-- Suppress noisy libraries -->
    <logger name="org.hibernate" level="WARN" />
    <logger name="com.zaxxer.hikari" level="INFO" />

    <!-- Root logger configuration -->
    <root level="INFO">
        <appender-ref ref="CONSOLE" />
        <!-- Uncomment for file logging
        <appender-ref ref="FILE" />
        -->
    </root>
</configuration>
```

### Step 3: Refactor Each DAO Class

Add logger to top of class:

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClienteDAO {
    private static final Logger logger = LoggerFactory.getLogger(ClienteDAO.class);
    
    public void criar(String nome, String cpf, ...) {
        try {
            logger.debug("Creating cliente with nome={}, cpf={}", nome, cpf);
            
            String sql = "INSERT INTO cliente (...) VALUES (?, ?, ...)";
            PreparedStatement pstmt = Conexao.connect().prepareStatement(sql);
            // ... set parameters
            pstmt.executeUpdate();
            
            logger.info("Successfully created cliente with cpf={}", cpf);
        } catch (SQLException e) {
            logger.error("Failed to create cliente", e);  // Exception logged
            throw new RuntimeException(e);
        }
    }
    
    public List<ClienteWrite> listar() {
        try {
            logger.debug("Listing all clientes");
            // ... execute query
            logger.info("Loaded {} clientes", clientes.size());
            return clientes;
        } catch (SQLException e) {
            logger.error("Failed to list clientes", e);
            return new ArrayList<>();
        }
    }
    
    public ClienteWrite buscar(int id) {
        try {
            logger.debug("Searching cliente by id={}", id);
            // ... execute query
            logger.info("Found cliente id={}, name={}", id, cliente.getNome());
            return cliente;
        } catch (SQLException e) {
            logger.error("Failed to search cliente id={}", id, e);
            return null;
        }
    }
}
```

### Step 4: Refactor View Classes

Replace JOptionPane and System.out.println:

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClienteView extends JFrame {
    private static final Logger logger = LoggerFactory.getLogger(ClienteView.class);
    
    public void updateTable() {
        try {
            logger.debug("Updating cliente table");
            
            ClienteDAO dao = new ClienteDAO();
            List<ClienteWrite> clientes = dao.listar();
            
            // Update UI
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (ClienteWrite c : clientes) {
                model.addRow(c.toArray());
            }
            
            logger.info("Table updated with {} rows", clientes.size());
        } catch (Exception e) {
            logger.error("Error updating table", e);
            // Still show user-facing error dialog, but also log details
            JOptionPane.showMessageDialog(this, "Error loading clientes");
        }
    }
    
    public void deleteCliente(int id) {
        try {
            logger.debug("Deleting cliente id={}", id);
            ClienteDAO dao = new ClienteDAO();
            dao.deletar(id);
            logger.info("Successfully deleted cliente id={}", id);
            updateTable();
        } catch (Exception e) {
            logger.error("Failed to delete cliente id={}", id, e);
            JOptionPane.showMessageDialog(this, "Error deleting cliente");
        }
    }
}
```

### Step 5: Handle Control Classes

Similar refactoring for control layer:

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Cliente {
    private static final Logger logger = LoggerFactory.getLogger(Cliente.class);
    
    public boolean isValid(String cpf) {
        logger.debug("Validating CPF: {}", cpf);
        
        // Validation logic
        boolean valid = /* ... */;
        
        if (valid) {
            logger.debug("CPF {} is valid", cpf);
        } else {
            logger.warn("CPF {} is invalid", cpf);
        }
        
        return valid;
    }
}
```

### Step 6: Testing

Test that logging works:

```java
@Test
public void testLoggingWorks() {
    logger.info("Test message at INFO level");
    logger.debug("Test message at DEBUG level");
    logger.warn("Test message at WARN level");
    logger.error("Test message at ERROR level");
    // Should see these in console output
}

@Test
public void testErrorLoggingWithException() {
    try {
        throw new SQLException("Test error");
    } catch (SQLException e) {
        logger.error("Caught exception", e);
        // Should show full stack trace
    }
}
```

### Step 7: Verify System.out Elimination

Check no more System.out.println remaining:

```bash
# Count remaining System.out.println instances
grep -r "System.out.println\|System.err.println" SISTEMA-JAVA/src --include="*.java" | wc -l

# Should return: 0 (after refactoring)
```

---

## Log Levels Guide

Use appropriate level for each message:

| Level | When to Use | Example |
|-------|-----------|---------|
| **DEBUG** | Development troubleshooting | `logger.debug("Starting cliente query with filter: {}", filter)` |
| **INFO** | Important business events | `logger.info("Successfully created cliente id={}", id)` |
| **WARN** | Potential issues | `logger.warn("Connection pool has {} waiting threads", waitingCount)` |
| **ERROR** | Failures that need attention | `logger.error("Failed to connect to database", exception)` |

### Production Configuration

In production, filter to INFO+ (hide DEBUG):

```xml
<!-- logback.xml for production -->
<root level="INFO">  <!-- Changed from DEBUG -->
    <appender-ref ref="FILE" />
</root>
```

---

## Structured Logging for Azure Application Insights (Phase 3)

When you reach Phase 3 containerization, logs will be automatically collected by Application Insights:

```
Application Insights SDK (added in Phase 3)
  ↓ (reads logs)
Logback appender
  ↓ (JSON format)
2026-05-13 09:15:23 [main] INFO dao.ClienteDAO - Successfully loaded 42 clientes
  ↓ (converted to JSON)
{"timestamp":"2026-05-13T09:15:23Z","level":"INFO","logger":"dao.ClienteDAO",
 "message":"Successfully loaded 42 clientes","environment":"production"}
  ↓ (sent to)
Azure Application Insights
```

---

## Validation Checklist

- [ ] **Code Changes**:
  - [ ] SLF4J + Logback dependencies added
  - [ ] logback.xml created in src/main/resources
  - [ ] Logger instance added to all DAO/View/Control classes
  - [ ] All System.out.println replaced with logger.info/debug/warn/error
  - [ ] All empty catch blocks now log errors
  - [ ] Exception stack traces logged with logger.error(..., exception)

- [ ] **Testing**:
  - [ ] Application starts and logs appear in console
  - [ ] Log levels work (DEBUG only shows at DEBUG level, etc.)
  - [ ] Exception stack traces appear in logs
  - [ ] No System.out.println remaining (grep returns 0)

- [ ] **Verification**:
  - [ ] Run application for 1 minute
  - [ ] Verify logs include timestamps, levels, class names
  - [ ] Perform CRUD operations, verify logs show operations
  - [ ] Trigger error condition, verify full stack trace logged

---

## Common Pitfalls

### ❌ Pitfall 1: Logging Sensitive Data at INFO Level

```java
// WRONG - PASSWORD visible at INFO level (production!)
logger.info("Connected as user {} with password {}", username, password);

// CORRECT - Only log at DEBUG (not in production)
logger.debug("Connected as user {} with password {}", username, password);
logger.info("Connected as user {}", username);
```

### ❌ Pitfall 2: Logging Without Exception

```java
// WRONG - Lost the exception details!
catch (SQLException e) {
    logger.error("Database error");  // WHERE?? WHAT ERROR??
}

// CORRECT - Include exception
catch (SQLException e) {
    logger.error("Failed to update cliente", e);  // Stack trace included
}
```

### ❌ Pitfall 3: String Concatenation in Logs

```java
// WRONG - String built even if log is filtered out!
logger.debug("Loading " + clientes.size() + " records");  // Overhead

// CORRECT - Parameter substitution
logger.debug("Loading {} records", clientes.size());  // Lazy evaluation
```

### ❌ Pitfall 4: Not Including Context

```java
// WRONG - No way to know which cliente failed
logger.error("Failed to create cliente", e);

// CORRECT - Include identifying information
logger.error("Failed to create cliente with cpf={}", cpf, e);
```

---

## Effort Breakdown

| Task | Time | Owner |
|------|------|-------|
| Add SLF4J + Logback dependencies | 0.5 day | Dev |
| Create logback.xml configuration | 0.5 day | Dev |
| Refactor all DAO classes (4 files) | 1 day | Dev 1 + Dev 2 |
| Refactor all View classes (5 files) | 1 day | Dev 1 + Dev 2 |
| Refactor Control classes (7 files) | 0.5 day | Dev |
| Test and verification | 0.5 day | QA |
| **Total** | **3 days** | |

---

## Success Criteria

✅ **SLF4J + Logback dependencies added**
✅ **logback.xml configuration created**
✅ **All System.out.println replaced with SLF4J (0 matches remaining)**
✅ **All catch blocks log exceptions with full stack traces**
✅ **Logs include timestamps, levels, class names, and context**
✅ **DEBUG logs hidden in production (INFO+ only)**
✅ **No sensitive data (passwords) at INFO+ levels**

---

## Next Steps

Once this skill is complete:
- ✅ **Phase 1 Security Hardening complete** (SQL injection, credentials, pooling, logging)
- → Ready for **Phase 2 Spring Boot Migration**
- → In Phase 3, logs will flow to Azure Application Insights for production monitoring

All four Phase 1 skills work together to create a secure, observable, production-ready foundation.
