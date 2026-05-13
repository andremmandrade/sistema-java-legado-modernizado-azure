# Skill: Setup Connection Pooling

**Phase**: 1 - Security Hardening
**Priority**: HIGH (prevents connection exhaustion)
**Effort**: ~1 day
**Prerequisite**: None (independent skill)

---

## Problem Statement

The application creates a **new database connection for every query** without pooling, causing connection exhaustion and memory leaks.

**Evidence**:
- Conexao.java:22-26 - `DriverManager.getConnection()` called per request (no pooling)
- Conexao.java:54 - `con.close()` is **commented out** → connection leaks
- No connection pool library (HikariCP, C3P0, etc.)

**Risk**:
- After 50-100 queries, PostgreSQL max connections reached → application hangs
- Memory leaks (unclosed connections held in memory)
- Slow performance (TCP handshake overhead per query)

---

## Current Pattern (Vulnerable)

```java
// Conexao.java:22-26, 54 (VULNERABLE)
public class Conexao {
    public static Connection connect() throws SQLException {
        // New connection created EVERY TIME
        con = DriverManager.getConnection(url, usr, pass);
        return con;
    }
    
    public static void executeQuery(String sql) throws SQLException {
        Statement stmt = con.createStatement();
        // ... execute query
        
        // BUG: Connection close is commented out!
        // con.close();  ← LEAK!
        stmt.close();
    }
}
```

### What's Wrong?
- `DriverManager.getConnection()` = expensive TCP connection (overhead)
- No reuse of connections
- `con.close()` commented out = connection never returns to OS
- After 100 queries, PostgreSQL has 100 open connections → timeout

---

## Target Pattern (HikariCP Connection Pool)

```java
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;

public class Conexao {
    private static HikariDataSource dataSource;
    
    static {
        // Initialize connection pool once
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(System.getenv("DB_URL"));
        config.setUsername(System.getenv("DB_USER"));
        config.setPassword(System.getenv("DB_PASSWORD"));
        config.setMaximumPoolSize(10);  // Max 10 concurrent connections
        config.setMinimumIdle(2);        // Always keep 2 ready
        config.setIdleTimeout(600000);   // 10 min idle timeout
        config.setMaxLifetime(1800000);  // 30 min max lifetime
        
        dataSource = new HikariDataSource(config);
    }
    
    public static Connection connect() throws SQLException {
        // Return connection from pool (reused!)
        return dataSource.getConnection();
    }
    
    public static void shutdown() {
        dataSource.close();  // Close pool on application shutdown
    }
}
```

**Benefits**:
- Reuses 10 connections across ALL queries
- Automatic connection validation
- Timeout and retry handling
- Metrics (active, idle, queued connections)

---

## Copilot Prompt (Copy & Paste)

```
I need to add connection pooling to the legacy application using HikariCP 
to prevent connection exhaustion and leaks.

Current state:
- Conexao.java creates new connection for every query (lines 22-26)
- Connection closes commented out (line 54) → memory leaks
- No pooling library in use

Target state:
- Add HikariCP dependency (com.zaxxer:hikari:5.0.0+)
- Create HikariDataSource in static initializer
- Configure pool size (max 10, min idle 2)
- Return pooled connections from connect() method
- Ensure connection closes properly in all code paths
- Add shutdown hook to close pool on JVM exit

Constraints:
- Maintain backward compatibility: connect() method signature unchanged
- All existing DAO code continues to work without modification
- Connection timeout/retry logic handled by HikariCP
- Add clear error messages for pool exhaustion

Please refactor Conexao.java to use HikariCP connection pooling.
```

---

## Step-by-Step Execution

### Step 1: Add HikariCP Dependency

Update `pom.xml` (or build.xml if using Maven):

```xml
<!-- Maven pom.xml -->
<dependency>
    <groupId>com.zaxxer</groupId>
    <artifactId>HikariCP</artifactId>
    <version>5.0.1</version>
</dependency>
```

Or for Ant (build.xml):
```bash
# Download HikariCP JAR manually
wget https://repo1.maven.org/maven2/com/zaxxer/HikariCP/5.0.1/HikariCP-5.0.1.jar
wget https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.7/slf4j-api-2.0.7.jar
# Add to classpath
```

### Step 2: Refactor Conexao.java

Replace all connection creation logic:

```java
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class Conexao {
    private static HikariDataSource dataSource;
    
    // Static initializer runs once when class loads
    static {
        try {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(System.getenv("DB_URL"));
            config.setUsername(System.getenv("DB_USER"));
            config.setPassword(System.getenv("DB_PASSWORD"));
            
            // Pool configuration
            config.setMaximumPoolSize(10);      // Max 10 concurrent connections
            config.setMinimumIdle(2);           // Keep 2 idle connections ready
            config.setConnectionTimeout(30000); // 30s timeout to get connection
            config.setIdleTimeout(600000);      // 10m idle timeout
            config.setMaxLifetime(1800000);     // 30m max lifetime per connection
            config.setAutoCommit(true);         // Auto-commit by default
            
            dataSource = new HikariDataSource(config);
            
            // Log pool initialized
            System.out.println("[POOL] HikariCP initialized - max connections: 10");
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize connection pool", e);
        }
    }
    
    // Public method - unchanged from outside perspective
    public static Connection connect() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("Connection pool not initialized");
        }
        return dataSource.getConnection();
    }
    
    // Graceful shutdown
    public static void closePool() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("[POOL] Connection pool closed");
        }
    }
    
    // For monitoring (optional)
    public static void printPoolStats() {
        if (dataSource != null) {
            System.out.println("[POOL] Active: " + dataSource.getHikariPoolMXBean().getActiveConnections());
            System.out.println("[POOL] Idle: " + dataSource.getHikariPoolMXBean().getIdleConnections());
            System.out.println("[POOL] Total: " + dataSource.getHikariPoolMXBean().getTotalConnections());
            System.out.println("[POOL] Waiting: " + dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection());
        }
    }
}
```

### Step 3: Update Applications Shutdown

Add shutdown hook in main application class (Menu.java or startup point):

```java
public class Menu extends JFrame {
    public Menu() {
        super();
        
        // ... existing init code ...
        
        // Add window close listener
        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                // Close connection pool when app exits
                Conexao.closePool();
                System.exit(0);
            }
        });
    }
    
    public static void main(String[] args) {
        // Ensure pool closes on shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            Conexao.closePool();
        }));
        
        // ... rest of main ...
    }
}
```

### Step 4: Verify Connection Reuse

Update `ClienteDAO.connect()` calls to use try-with-resources:

```java
// BEFORE (connection leak)
public List<ClienteWrite> listar() {
    Connection con = Conexao.connect();  // Gets from pool
    Statement stmt = con.createStatement();
    // ... execute query
    stmt.close();
    // Missing: con.close()  ← BUG!
}

// AFTER (connection returned to pool)
public List<ClienteWrite> listar() {
    try (Connection con = Conexao.connect();
         Statement stmt = con.createStatement()) {
        // ... execute query
        // Try-with-resources automatically closes both stmt and con
        // (con goes back to pool, not actually closed)
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
```

### Step 5: Testing

Create a test to verify pooling works:

```java
@Test
public void testConnectionPooling() throws SQLException {
    // Get connection 1
    Connection con1 = Conexao.connect();
    int id1 = System.identityHashCode(con1);  // Hash of object
    con1.close();  // Return to pool
    
    // Get connection 2
    Connection con2 = Conexao.connect();
    int id2 = System.identityHashCode(con2);  // Should be SAME as con1
    con2.close();
    
    // Verify pooling worked (same connection reused)
    assertEquals("Connection pooling failed - different objects returned", id1, id2);
}

@Test
public void testPoolExhaustion() throws SQLException {
    // Attempt to get more connections than pool size (10)
    Connection[] cons = new Connection[15];
    
    try {
        for (int i = 0; i < 10; i++) {
            cons[i] = Conexao.connect();  // Should succeed
        }
        
        // 11th connection should timeout (pool exhausted)
        assertThrows(SQLException.class, () -> Conexao.connect());
    } finally {
        // Return all connections
        for (Connection con : cons) {
            if (con != null) con.close();
        }
    }
}
```

---

## Configuration Tuning

### Pool Size Recommendations

```
Pool Size = (Core Connections × 2) + Overhead Connections

For SISTEMA-JAVA with 4 domain services:
- Expected concurrent users: 50 (desktop + web)
- Queries per user session: ~5 concurrent
- Recommended pool size: (50 / 4) × 2 + 2 = 27 per service

But start smaller:
- Development: maxPoolSize = 5
- Testing: maxPoolSize = 10
- Production: maxPoolSize = 20-30
```

### Tuning Parameters

```java
config.setMaximumPoolSize(20);         // Max connections
config.setMinimumIdle(5);              // Keep ready (faster response)
config.setConnectionTimeout(30000);    // Wait max 30s for a connection
config.setIdleTimeout(600000);         // Close idle after 10m
config.setMaxLifetime(1800000);        // Max 30m per connection
config.setLeakDetectionThreshold(15000); // Warn if connection held >15s
```

---

## Validation Checklist

- [ ] **Code Changes**:
  - [ ] HikariCP dependency added to pom.xml/build.xml
  - [ ] Conexao.java imports HikariCP classes
  - [ ] Static initializer creates HikariDataSource
  - [ ] connect() method returns pooled connection
  - [ ] closePool() method added (graceful shutdown)

- [ ] **DAO Updates**:
  - [ ] All DAO classes use try-with-resources with Conexao.connect()
  - [ ] No unclosed Connection objects remain
  - [ ] Commented-out con.close() removed

- [ ] **Testing**:
  - [ ] Connection pooling test passes (same object reused)
  - [ ] Pool exhaustion test passes (timeout on 11+ concurrent)
  - [ ] All existing DAO tests pass unchanged
  - [ ] No memory leaks detected (run for 1h, check memory usage)

- [ ] **Monitoring**:
  - [ ] Connection pool stats logged at startup
  - [ ] Pool metrics visible: active, idle, waiting connections
  - [ ] Shutdown hook closes pool cleanly

---

## Common Pitfalls

### ❌ Pitfall 1: Multiple DataSource Instances

```java
// WRONG
public static Connection connect() {
    HikariConfig config = new HikariConfig();  // Creates NEW config each time!
    return new HikariDataSource(config).getConnection();  // NEW pool each time!
}

// CORRECT
private static HikariDataSource dataSource;  // Single instance
static {
    // Initialize ONCE
    dataSource = new HikariDataSource(config);
}
```

### ❌ Pitfall 2: Not Returning Connections to Pool

```java
// WRONG
Connection con = Conexao.connect();
Statement stmt = con.createStatement();
// ... execute query
stmt.close();
// Missing: con.close()  ← Connection stays in use forever!

// CORRECT
try (Connection con = Conexao.connect();
     Statement stmt = con.createStatement()) {
    // ... execute query
}  // Auto-closes both
```

### ❌ Pitfall 3: Pool Size Too Small

```java
// WRONG
config.setMaximumPoolSize(2);  // Only 2 connections for entire app!
// After 2 concurrent queries, 3rd query waits 30s → timeout

// CORRECT
config.setMaximumPoolSize(10);  // Reasonable for moderate load
```

### ❌ Pitfall 4: Closing DataSource in Middle of Requests

```java
// WRONG
public void shutdown() {
    Conexao.closePool();  // Closes pool
    // But DAO methods still try to get connections → exception!
}

// CORRECT
// Only call closePool() on application shutdown (Main exit)
// Or use shutdown hook
```

---

## Effort Breakdown

| Task | Time | Owner |
|------|------|-------|
| Add HikariCP dependency | 0.25 day | Dev |
| Refactor Conexao.java with HikariDataSource | 0.25 day | Dev |
| Update all DAO classes to use try-with-resources | 0.3 day | Dev |
| Write pooling tests | 0.2 day | QA |
| **Total** | **1 day** | |

---

## Success Criteria

✅ **HikariCP dependency added and compiles**
✅ **Single HikariDataSource instance initialized in static block**
✅ **All connections obtained from pool (no DriverManager.getConnection)**
✅ **All connections return to pool (try-with-resources or explicit close)**
✅ **Connection pooling test passes (same object reused)**
✅ **No memory leaks (run 1h load test, memory stable)**
✅ **Pool metrics logged and visible**

---

## Next Steps

Once this skill is complete:
1. Move to **[implement-structured-logging.md](implement-structured-logging.md)** to replace System.out.println
2. All Phase 1 security hardening complete
3. Ready for Phase 2 Spring Boot migration

All three Phase 1 security skills (SQL injection, credentials, connection pooling) work together to create a stable, secure foundation for modernization.
