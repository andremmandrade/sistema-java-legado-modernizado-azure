# Copilot Prompts Library

This file contains **pre-tested Copilot prompts** for common modernization tasks. Each prompt:
- ✅ Tested against SISTEMA-JAVA codebase (real examples)
- 📋 Includes expected output format
- ✔️ Has validation steps to verify correctness
- 🔗 References related skills for deeper context

**How to Use**:
1. Find your task in the table of contents below
2. Copy the prompt verbatim (or adapt with your filenames)
3. Paste into GitHub Copilot Chat
4. Follow the validation steps to confirm correctness

---

## Table of Contents

- **[Phase 1: Security Hardening](#phase-1-security-hardening)**
  - SQL Injection Refactoring
  - Credential Externalization
  - Connection Pooling Setup
  - Logging Migration

- **[Phase 2: Spring Boot Migration](#phase-2-spring-boot-migration)**
  - Spring Boot Project Setup
  - JPA Entity Mapping
  - Repository Implementation
  - REST Controller Creation
  - Input Validation

- **[Phase 3: Containerization](#phase-3-containerization)**
  - Dockerfile Creation
  - Health Checks
  - Application Insights Integration

- **[Phase 4: IaC & CI/CD](#phase-4-iac--cicd)**
  - Bicep Templates
  - GitHub Actions Workflows
  - Progressive Deployment

- **[Phase 5: Frontend & Integration](#phase-5-frontend--integration)**
  - React Setup
  - BFF Implementation
  - Entra ID Integration

---

## Phase 1: Security Hardening

### Prompt: Fix SQL Injection in DAO Class

**Skill**: [fix-sql-injection-patterns.md](../phase-1-security-hardening/fix-sql-injection-patterns.md)

```
I need to refactor SQL injection vulnerabilities in [DAO_CLASS].java by 
converting dynamic SQL statements to parameterized queries using PreparedStatement.

Current pattern in the file:
- Lines [LINE_RANGE]: String concatenation in SQL statements like:
  String sql = "INSERT INTO ... VALUES ('" + field1 + "','" + field2 + "'...";

Target pattern:
- Use PreparedStatement with ? placeholders instead of concatenating strings
- Set parameters using pstmt.setString(), pstmt.setInt(), etc.
- Use try-with-resources for automatic resource cleanup
- Keep the same SQL logic (same WHERE clauses, ORDER BY, etc.)
- Maintain backward compatibility (same method signatures)
- Add null checks for parameters

Refactor all SQL statements (INSERT, UPDATE, DELETE, SELECT) in this file 
to use parameterized queries.
```

**Expected Output**:
```java
try (PreparedStatement pstmt = Conexao.connect().prepareStatement(sql)) {
    pstmt.setString(1, parameter1);
    pstmt.setInt(2, parameter2);
    // ...
    pstmt.executeUpdate();
}
```

**Validation**:
- [ ] No string concatenation in SQL (grep for `" + ` returns 0 matches in this file)
- [ ] All parameters use pstmt.setString/setInt
- [ ] Try-with-resources used for PreparedStatement cleanup
- [ ] Tests pass without modification

---

### Prompt: Remove Hardcoded Credentials

**Skill**: [externalize-credentials.md](../phase-1-security-hardening/externalize-credentials.md)

```
I need to refactor credential management to use environment variables 
instead of hardcoded strings.

Current code in Conexao.java (lines 14-16):
public static String url = "jdbc:postgresql://localhost:5432/sistema";
public static String usr = "admin";
public static String pass = "senha123";

And in ReadFiles.java (lines 10-12):
private String readurl() { ... reads from ip.txt file ... }

Target:
- Replace hardcoded fields with System.getenv() calls
- Validate that all required environment variables are set
- Throw clear error message if credentials missing
- Remove ReadFiles.java file entirely
- Update all code that calls ReadFiles methods

Required environment variables:
- DB_URL
- DB_USER
- DB_PASSWORD

Please refactor the credential loading.
```

**Expected Output**:
```java
private static final String DB_URL = System.getenv("DB_URL");
private static final String DB_USER = System.getenv("DB_USER");
private static final String DB_PASSWORD = System.getenv("DB_PASSWORD");

static {
    if (DB_URL == null || DB_USER == null || DB_PASSWORD == null) {
        throw new IllegalStateException(
            "Database credentials not configured. Set DB_URL, DB_USER, DB_PASSWORD environment variables."
        );
    }
}
```

**Validation**:
- [ ] grep for "senha" returns 0 matches (no passwords in code)
- [ ] grep for "admin" returns 0 matches (if that was your password)
- [ ] ReadFiles.java deleted
- [ ] All imports of ReadFiles removed
- [ ] Environment variables documented in .env.example

---

### Prompt: Setup HikariCP Connection Pooling

**Skill**: [setup-connection-pooling.md](../phase-1-security-hardening/setup-connection-pooling.md)

```
I need to add connection pooling to Conexao.java using HikariCP 
to prevent connection exhaustion and leaks.

Current code creates new connection per request:
- DriverManager.getConnection() called every time
- Connection close is commented out (line 54): // con.close();

Target:
- Add HikariCP dependency: com.zaxxer:hikari:5.0.1
- Create HikariDataSource in static initializer
- Configure pool: maxPoolSize=10, minIdle=2, idleTimeout=10min, maxLifetime=30min
- Replace connect() method to return pooled connection
- Add closePool() method for graceful shutdown
- Keep connect() signature unchanged (backward compatible)

Please refactor Conexao.java to use HikariCP connection pooling.
```

**Expected Output**:
```java
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class Conexao {
    private static HikariDataSource dataSource;
    
    static {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(System.getenv("DB_URL"));
        config.setUsername(System.getenv("DB_USER"));
        config.setPassword(System.getenv("DB_PASSWORD"));
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        dataSource = new HikariDataSource(config);
    }
    
    public static Connection connect() throws SQLException {
        return dataSource.getConnection();
    }
}
```

**Validation**:
- [ ] HikariCP dependency added to pom.xml
- [ ] HikariDataSource initialized in static block
- [ ] connect() method returns pooled connection
- [ ] Connection pooling test passes (same object reused)
- [ ] No memory leaks (run 1h, monitor memory usage)

---

### Prompt: Replace System.out.println with SLF4J

**Skill**: [implement-structured-logging.md](../phase-1-security-hardening/implement-structured-logging.md)

```
I need to replace all System.out.println() calls with SLF4J structured logging 
in [CLASS_NAME].java.

Current code has 81+ instances like:
- System.out.println("SELECT cliente");
- System.err.println("Error: " + e);
- Empty catch blocks with silent failures

Target:
- Add SLF4J Logger: private static final Logger logger = LoggerFactory.getLogger([CLASS_NAME].class);
- Replace System.out.println with logger.info/debug
- Replace System.err.println with logger.error
- Replace empty catch blocks with: logger.error("Failed to ...", exception);
- Include context in logs (field values, object IDs)
- Use parameter substitution (logger.info("Loaded {} items", count))

SLF4J + Logback already configured (logback.xml in src/main/resources).

Please refactor all logging in this file to use SLF4J.
```

**Expected Output**:
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClienteDAO {
    private static final Logger logger = LoggerFactory.getLogger(ClienteDAO.class);
    
    public void criar(String nome, String cpf, ...) {
        try {
            logger.debug("Creating cliente with nome={}, cpf={}", nome, cpf);
            // ... execute query
            logger.info("Successfully created cliente with cpf={}", cpf);
        } catch (SQLException e) {
            logger.error("Failed to create cliente", e);
        }
    }
}
```

**Validation**:
- [ ] Logger instance added to class
- [ ] All System.out.println replaced with logger.info/debug
- [ ] All System.err.println replaced with logger.error
- [ ] All catch blocks log exception with logger.error(..., e)
- [ ] grep for "System.out.println\|System.err.println" returns 0 matches

---

## Phase 2: Spring Boot Migration

### ⚠️ DECISION: Spring Boot vs Quarkus?

Before using the prompts below, consider this critical choice:

| Aspect | Spring Boot 3.2 | Quarkus 3.x |
|--------|---|---|
| **Startup Time** | ~5 seconds | ~0.3 seconds (100x faster) |
| **Memory (JVM)** | ~256-512MB | ~50-100MB (5x smaller) |
| **Memory (Native)** | N/A | ~10-20MB with GraalVM |
| **Cold Start (Container)** | ~7s (bad for serverless) | ~1s (excellent for serverless) |
| **Documentation** | ⭐⭐⭐⭐⭐ (massive) | ⭐⭐⭐ (growing) |
| **Libraries** | ⭐⭐⭐⭐⭐ (~10k) | ⭐⭐⭐ (~1k) |
| **Learning Curve** | Easy (familiar) | Moderate (new patterns) |
| **Enterprise Support** | Red Hat/VMware | Red Hat |
| **Cost (Container Apps)** | Higher (more memory) | Lower (less resource) |
| **Legacy Migration** | Better (more patterns) | Harder (fewer patterns) |

**Recommendation for SISTEMA-JAVA**:
- **Phase 1-2: Use Spring Boot** (legacy migration smoother, more libraries, better docs)
- **Phase 4-5: Consider Quarkus** (container efficiency, lower Azure costs, native images)
- **Hybrid Approach**: Spring Boot for customer-facing services, Quarkus for async/processing services

### Prompt: Generate Spring Boot Project with Maven

**Skill**: [setup-spring-boot-project.md](../phase-2-spring-boot-migration/setup-spring-boot-project.md)

```
I need to generate a Spring Boot 3.x project structure with Maven 
for microservices modernization.

Framework: Spring Boot 3.2 LTS
Rationale:
- Large ecosystem (legacy patterns well-covered)
- Excellent documentation (easier onboarding)
- JPA/Hibernate mature (better for existing schema)
- Performance acceptable for Container Apps ($0.10/core-hour)

Target structure:
- 4 domain services: cliente-service, fornecedor-service, funcionario-service, produto-service
- Each service with: src/main/java, src/test/java, pom.xml
- Shared parent pom.xml for dependency management
- Spring Boot 3.2 LTS
- Spring Data JPA
- PostgreSQL driver
- JUnit 5, Mockito, TestContainers
- SLF4J + Logback pre-configured

Please generate the Maven project structure and pom.xml files.
```

**Validation**:
- [ ] `mvn clean package` builds successfully
- [ ] `java -jar target/cliente-service-1.0.0.jar` starts in ~5 seconds
- [ ] Application logs show Spring Boot startup
- [ ] Memory usage: ~256-512MB (acceptable for Container Apps)

---

### Prompt: Alternative - Generate Quarkus Project with Maven

If you choose **Quarkus** for better cloud efficiency:

```
I need to generate a Quarkus 3.x project structure with Maven 
for microservices modernization with cloud-native optimization.

Framework: Quarkus 3.2 LTS
Rationale:
- Excellent for serverless/container deployments
- Native images with GraalVM (10-20MB footprint)
- Sub-second startup (excellent for Container Apps autoscaling)
- Lower Azure costs (less memory allocated, less compute)

Trade-off:
- Fewer legacy patterns (smaller library ecosystem)
- Different programming model (reactive-first)
- Learning curve (new Spring Boot users need ramp-up)

Use Quarkus for:
- Stateless microservices (good fit)
- High-scale deployments (cost-sensitive)
- Native deployment (GraalVM required)

Use Spring Boot for:
- Legacy code patterns (more libraries)
- Team familiarity (broader knowledge)
- Complex JPA relationships (better ORM support)

Target structure (same as Spring Boot):
- 4 domain services with Quarkus
- OpenTelemetry for observability (same stack)
- Same database schema (PostgreSQL)
- Same REST API contracts

Please generate Quarkus Maven project structure.
```

**Validation**:
- [ ] `mvn clean package` builds successfully
- [ ] `java -jar target/quarkus-app/quarkus-run.jar` starts in <1 second
- [ ] Memory usage: ~50-100MB JVM (5x smaller than Spring Boot)
- [ ] `mvn package -Dquarkus.package.type=native` builds native image (~100-150MB)
- [ ] Native image starts in ~300ms with ~20MB memory (excellent for Container Apps)

---

### Decision Tree: Spring Boot vs Quarkus

```
Question 1: Is the team familiar with Spring Boot?
├─ YES → Start with Spring Boot (Phase 1-2)
│         └─ Reconsider Quarkus later for Phase 4+ services
└─ NO → Choose based on cost/performance priority

Question 2: Is cost/performance the primary driver?
├─ YES → Use Quarkus
│         ├─ Startup: 0.3s vs 5s (17x faster)
│         ├─ Memory: 50-100MB vs 256-512MB (3-5x less)
│         └─ Native: 10-20MB with GraalVM (unbeatable)
└─ NO → Use Spring Boot
         ├─ Documentation: Massive ecosystem
         ├─ Libraries: 10k+ vs 1k for Quarkus
         └─ Legacy: Better patterns for old code

Question 3: Is legacy code complexity high?
├─ YES → Spring Boot (better JPA, more libraries, patterns)
└─ NO → Quarkus acceptable (simpler services don't need all of Spring)
```

**For SISTEMA-JAVA specifically**:
1. **Phase 1**: Both work equally (no code generation yet)
2. **Phase 2**: Spring Boot recommended (legacy schema complex, many libraries needed)
3. **Phase 3-4**: Deploy Spring Boot to Container Apps (works fine at $0.10/core-hour)
4. **Phase 5**: If cost is issue, extract heavy async services to Quarkus (best of both worlds)

**Expected Output**:
```
cliente-service/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/sistema/cliente/
│   │   │   ├── ClienteApplication.java
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── controller/
│   │   └── resources/
│   │       ├── application.properties
│   │       └── logback.xml
│   └── test/
│       └── java/com/sistema/cliente/
│           └── ClienteApplicationTests.java
```

**Validation**:
- [ ] `mvn clean package` builds successfully
- [ ] No compilation errors
- [ ] `java -jar target/cliente-service-1.0.0.jar` starts without errors
- [ ] Application logs show Spring Boot startup message

---

### Prompt: Map JPA Entities from Legacy Models

**Skill**: [jpa-entity-mapping.md](../phase-2-spring-boot-migration/jpa-entity-mapping.md)

```
I need to create JPA entities that map to the existing PostgreSQL schema 
for the SISTEMA-JAVA database.

Database tables (existing schema):
- cliente (id, nome, cpf, endereco, numero, complemento, cidade, estado, cep, telefone, email)
- fornecedor (id, nome, cnpj, endereco, numero, complemento, cidade, estado, cep, telefone, email)
- funcionario (id, nome, cpf, cargo, salario, endereco, numero, complemento, cidade, estado, cep, telefone, email)
- produto (id, descricao, marca, preco, quantidade, fornecedor_id)

Please generate:
1. JPA @Entity classes with @Column mappings (one per domain)
2. Relationships (@ManyToOne from produto to fornecedor)
3. Use @GeneratedValue(strategy = GenerationType.IDENTITY) for auto-increment IDs
4. Add @ToString, @EqualsAndHashCode for debugging
5. Keep existing column names (no renaming)
6. Add timestamps: @CreatedDate, @LastModifiedDate

Target package: com.sistema.[domain].entity

Generate JPA entities for all 4 domains.
```

**Expected Output**:
```java
@Entity
@Table(name = "cliente")
@Getter
@Setter
@ToString
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 255)
    private String nome;
    
    @Column(length = 11)
    private String cpf;
    
    // ... other fields ...
}
```

**Validation**:
- [ ] Entities compile without errors
- [ ] `@Table` names match existing database tables
- [ ] `@Column` names match existing database columns
- [ ] All non-nullable columns have `nullable = false`
- [ ] Relationships correctly defined (@ManyToOne)

---

### Prompt: Create Spring Data JPA Repositories

**Skill**: [implement-repositories.md](../phase-2-spring-boot-migration/implement-repositories.md)

```
I need to create Spring Data JPA repositories to replace the legacy DAO classes.

Legacy DAO methods to replace:
- ClienteDAO: criar(), listar(), buscar(id), atualizar(), deletar()
- ProdutoDAO: criar(), listar(), buscar(id), atualizar(), deletar(), searchByDescricao()
- FornecedorDAO: criar(), listar(), buscar(id), atualizar(), deletar()
- FuncionarioDAO: criar(), listar(), buscar(id), atualizar(), deletar()

For each entity ([ENTITY_NAME]), create:
1. Repository interface extending JpaRepository<[ENTITY], Long>
2. Custom query methods using @Query for complex searches
3. @Modifying for update/delete operations
4. Package: com.sistema.[domain].repository

Please generate repository interfaces for all 4 domains.
```

**Expected Output**:
```java
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByCpf(String cpf);
    
    List<Cliente> findByCidade(String cidade);
    
    @Query("SELECT c FROM Cliente c WHERE c.nome LIKE %?1%")
    List<Cliente> searchByNome(String nome);
}
```

**Validation**:
- [ ] Repositories extend JpaRepository<[Entity], Long>
- [ ] Custom query methods match legacy DAO methods
- [ ] Tests pass (CRUD operations work)
- [ ] No DAO classes remain in use (legacy DAO files can be deleted)

---

### Prompt: Create REST Controllers

**Skill**: [create-rest-controllers.md](../phase-2-spring-boot-migration/create-rest-controllers.md)

```
I need to create REST controllers to expose API endpoints for each domain service.

Each domain ([DOMAIN]) needs:
1. GET /api/[domains]          - List all (with pagination)
2. GET /api/[domains]/{id}     - Get one by ID
3. POST /api/[domains]         - Create new
4. PUT /api/[domains]/{id}     - Update
5. DELETE /api/[domains]/{id}  - Delete

Constraints:
- Use @RestController with @RequestMapping("/api/[domains]")
- @GetMapping, @PostMapping, etc. for HTTP verbs
- Return DTO objects (not JPA entities directly)
- Use ResponseEntity<> for status codes (200, 201, 204, 400, 404)
- Add validation with @Valid and @RequestBody
- Add error handling (GlobalExceptionHandler)
- Package: com.sistema.[domain].controller

Please generate controllers for all 4 domains.
```

**Expected Output**:
```java
@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {
    private final ClienteService service;
    
    @GetMapping
    public ResponseEntity<Page<ClienteDTO>> list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.list(page, size));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ClienteDTO> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }
    
    @PostMapping
    public ResponseEntity<ClienteDTO> create(@Valid @RequestBody CreateClienteDTO dto) {
        return ResponseEntity.status(201).body(service.create(dto));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ClienteDTO> update(@PathVariable Long id, 
                                             @Valid @RequestBody UpdateClienteDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
```

**Validation**:
- [ ] All 5 HTTP methods (GET list, GET single, POST, PUT, DELETE) implemented
- [ ] Controllers return ResponseEntity<> with correct status codes
- [ ] @RequestMapping URLs follow REST conventions
- [ ] Tests pass (Postman or curl can call endpoints)
- [ ] Swagger/OpenAPI documentation generated automatically

---

### Prompt: Add Input Validation and Error Handling

**Skill**: [validation-and-error-handling.md](../phase-2-spring-boot-migration/validation-and-error-handling.md)

```
I need to add input validation and global error handling to the REST API.

Validation rules (from legacy code):
- Cliente.nome: required, max 255 chars
- Cliente.cpf: required, format XXX.XXX.XXX-XX (11 digits)
- Cliente.email: optional, valid email format
- Produto.descricao: required, min 3 chars
- Produto.preco: required, > 0

Error handling:
- 400 Bad Request: validation errors (return field errors)
- 404 Not Found: resource not found
- 409 Conflict: unique constraint violated (cpf already exists)
- 500 Internal Server Error: unexpected errors

Please add:
1. Validation annotations (@NotBlank, @Email, @Min, etc.) to DTO classes
2. GlobalExceptionHandler to catch validation errors
3. Custom exceptions for business errors
4. Structured error response (error code, message, details)

Target package: com.sistema.common.exception
```

**Expected Output**:
```java
// DTO with validation
@Getter
@Setter
public class CreateClienteDTO {
    @NotBlank(message = "Nome is required")
    @Size(max = 255, message = "Nome max 255 chars")
    private String nome;
    
    @NotBlank(message = "CPF is required")
    @Pattern(regexp = "\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}", 
             message = "CPF format: XXX.XXX.XXX-XX")
    private String cpf;
    
    @Email(message = "Email must be valid")
    private String email;
}

// Global error handler
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
            .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        
        ErrorResponse response = ErrorResponse.builder()
            .code("VALIDATION_ERROR")
            .message("Validation failed")
            .details(errors)
            .build();
        
        return ResponseEntity.badRequest().body(response);
    }
}
```

**Validation**:
- [ ] DTOs have @NotBlank, @Email, @Pattern annotations
- [ ] GlobalExceptionHandler catches MethodArgumentNotValidException
- [ ] Invalid requests return 400 with error details
- [ ] Valid requests pass through validation
- [ ] Tests pass (integration tests with MockMvc)

---

## Phase 3: Containerization

### Prompt: Generate Dockerfile with Multi-Stage Build

**Skill**: [dockerfile-best-practices.md](../phase-3-containerization/dockerfile-best-practices.md)

```
I need to create a Dockerfile for a Spring Boot microservice with multi-stage build.

Requirements:
- Build stage: Maven build with dependency caching
- Runtime stage: OpenJDK 21 slim image (minimal size)
- Non-root user for security
- Health check endpoint (/actuator/health)
- Exposedport: 8080
- Final image size target: <300MB per service

Service details:
- Name: [SERVICE_NAME]
- Build command: mvn clean package
- JAR location: target/[service-name]-1.0.0.jar
- Main class: com.sistema.[domain].[DomainName]Application

Please generate Dockerfile with multi-stage build.
```

**Expected Output**:
```dockerfile
# Stage 1: Builder
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -g 1001 appuser && \
    adduser -D -u 1001 -G appuser appuser
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
RUN chown appuser:appuser /app/app.jar
USER appuser

EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=10s --start-period=10s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Validation**:
- [ ] Dockerfile builds without errors
- [ ] `docker build -t [service]:latest .` produces image <300MB
- [ ] `docker run -p 8080:8080 [service]:latest` starts successfully
- [ ] `curl http://localhost:8080/actuator/health` returns 200 UP
- [ ] Non-root user enforced (docker ps shows appuser running)

---

### Prompt: Integrate Application Insights SDK

**Skill**: [logging-to-application-insights.md](../phase-3-containerization/logging-to-application-insights.md)

**⭐ RECOMMENDED: Use OpenTelemetry Instead of Direct App Insights SDK**

OpenTelemetry provides better distributed tracing, metrics, and vendor-neutral observability:

```
I need to integrate Azure Application Insights into a Spring Boot 3.x microservice 
using OpenTelemetry for distributed tracing, metrics, and structured logging.

Why OpenTelemetry?
- Vendor-neutral (works with App Insights, Jaeger, Prometheus, etc.)
- Auto-instruments HTTP, database, async calls
- Correlation IDs for tracing requests across microservices
- Better for microservices architecture (Phase 5 integration)

Dependencies:
- opentelemetry-api
- opentelemetry-sdk
- opentelemetry-exporter-azure-monitor
- opentelemetry-instrumentation-spring-web
- opentelemetry-instrumentation-jdbc
- opentelemetry-exporter-prometheus (optional, for metrics)

Configuration:
1. Add OpenTelemetry starter to pom.xml
2. Configure exporter to Azure Monitor
3. Set instrumentation key from environment variable
4. Auto-instrument HTTP requests, database calls, exceptions
5. Add correlation IDs to all logs

Please configure OpenTelemetry with Azure Application Insights exporter.
```

**Expected Output**:
```xml
<!-- pom.xml -->
<dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-api</artifactId>
    <version>1.32.0</version>
</dependency>
<dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-sdk</artifactId>
    <version>1.32.0</version>
</dependency>
<dependency>
    <groupId>io.opentelemetry.exporter</groupId>
    <artifactId>opentelemetry-exporter-azuremonitor</artifactId>
    <version>1.0.0-beta.7</version>
</dependency>
<dependency>
    <groupId>io.opentelemetry.instrumentation</groupId>
    <artifactId>opentelemetry-spring-web-3.1</artifactId>
    <version>2.0.0-alpha</version>
</dependency>
```

```properties
# application.properties
otel.service.name=cliente-service
otel.sdk.disabled=false
otel.traces.exporter=azuremonitor
otel.exporter.azuremonitor.connection.string=${APPLICATIONINSIGHTS_CONNECTION_STRING}
otel.metrics.exporter=none  # Optional: prometheus for metrics
```

**Benefits Over Direct SDK**:
- Distributed tracing: Automatic correlation IDs across service calls
- Better integration: Works with Spring Boot, async, JDBC out-of-box
- Vendor-neutral: Can switch to other providers without code change
- Metrics: Built-in Prometheus export (useful for Container Apps autoscaling)

**Validation**:
- [ ] OpenTelemetry dependencies added
- [ ] Traces appear in Application Insights Portal (Distributed tracing tab)
- [ ] Correlation IDs visible in logs across services
- [ ] HTTP requests, DB calls auto-instrumented
- [ ] Custom events tracked in Application Insights

---

### Prompt: Integrate Application Insights SDK (Legacy - SLF4J Only)

If you prefer simpler Phase 1 without distributed tracing:

```
I need to integrate Azure Application Insights SDK into a Spring Boot application 
for distributed tracing and monitoring.

Requirements:
- Add applicationinsights-spring-boot-starter dependency
- Configure instrumentation key from environment variable
- Auto-collect: HTTP requests, database calls, exceptions
- Custom tracking: business events (cliente created, product updated)
- Correlation IDs for distributed tracing across services

Environment variables:
- APPLICATIONINSIGHTS_INSTRUMENTATION_KEY (from Key Vault)
- APPLICATIONINSIGHTS_CONNECTION_STRING (alternative)

Please configure Application Insights in Spring Boot.
```

**This is simpler but less powerful than OpenTelemetry.** Use if:
- You want minimal dependencies
- You're not doing distributed tracing across microservices yet
- Phase 1 focus on logging, not observability

**Expected Output**:
```xml
<!-- pom.xml -->
<dependency>
    <groupId>com.microsoft.azure</groupId>
    <artifactId>applicationinsights-spring-boot-starter</artifactId>
    <version>3.4.17</version>
</dependency>
```

```properties
# application.properties
spring.application.name=cliente-service
azure.application-insights.instrumentation-key=${APPLICATIONINSIGHTS_INSTRUMENTATION_KEY:}
```

```java
// Custom tracking in service
@Service
@Slf4j
public class ClienteService {
    @Autowired
    private TelemetryClient telemetryClient;
    
    public ClienteDTO create(CreateClienteDTO dto) {
        // ... business logic ...
        
        // Track custom event
        telemetryClient.trackEvent("ClienteCreated", 
            Map.of("cpf", dto.getCpf()), 
            Map.of("duration", duration));
        
        return cliente;
    }
}
```

**Validation**:
- [ ] Application Insights SDK dependency added
- [ ] Instrumentation key configured from environment variable
- [ ] Application starts with `INFO Application Insights SDK started`
- [ ] HTTP requests appear in Application Insights Portal (Requests tab)
- [ ] Custom events appear in Portal (Events tab)

---

## Phase 4: IaC & CI/CD

### Prompt: Generate Bicep Template for Container Apps

**Skill**: [bicep-for-container-apps.md](../phase-4-iac-and-cicd/bicep-for-container-apps.md)

```
I need to create Bicep templates to deploy Spring Boot microservices 
to Azure Container Apps with Key Vault integration.

Resources needed:
- Container Apps environment (with shared Dapr sidecar config)
- 4 container apps (one per domain service)
- Key Vault (pre-existing reference)
- PostgreSQL database (pre-existing reference)
- Application Insights (pre-existing reference)
- Managed identities for each service (for Key Vault access)
- Autoscaling rules (min 1, max 10 replicas, trigger on CPU >70%)

Parameters:
- environment (dev/staging/prod)
- image versions (docker.azurecr.io/cliente-service:v1.0.0)
- Key Vault reference for DB credentials
- Application Insights instrumentation key

Please generate main.bicep, parameters.dev.json, parameters.prod.json.
```

**Expected Output**:
```bicep
// main.bicep
param environment string
param containerRegistryUrl string
param keyVaultId string
param dbUrl string
param appInsightsKey string

resource containerAppEnv 'Microsoft.App/managedEnvironments@2023-04-01-preview' = {
  name: 'env-${environment}'
  location: resourceGroup().location
  properties: {
    appLogsConfiguration: {
      destination: 'azure-monitor'
    }
  }
}

resource clienteService 'Microsoft.App/containerApps@2023-04-01-preview' = {
  name: 'cliente-service-${environment}'
  location: resourceGroup().location
  identity: {
    type: 'SystemAssigned'
  }
  properties: {
    managedEnvironmentId: containerAppEnv.id
    configuration: {
      ingress: {
        external: true
        targetPort: 8080
        transport: 'http'
      }
      secrets: [
        {
          name: 'db-url'
          keyVaultUrl: '${keyVaultId}/secrets/db-url'
          identity: 'System'
        }
      ]
    }
    template: {
      containers: [
        {
          name: 'cliente-service'
          image: '${containerRegistryUrl}/cliente-service:latest'
          env: [
            {
              name: 'DB_URL'
              secretRef: 'db-url'
            }
            {
              name: 'APPLICATIONINSIGHTS_INSTRUMENTATION_KEY'
              value: appInsightsKey
            }
          ]
          resources: {
            cpu: '0.5'
            memory: '1Gi'
          }
        }
      ]
      scale: {
        minReplicas: 1
        maxReplicas: 10
        rules: [
          {
            name: 'cpu'
            custom: {
              rule: 'cpu > 70'
            }
          }
        ]
      }
    }
  }
}
```

**Validation**:
- [ ] `az deployment group validate --template-file main.bicep` passes
- [ ] `az deployment group create --template-file main.bicep` deploys successfully
- [ ] Services appear in Azure Portal (Container Apps resource group)
- [ ] Secrets from Key Vault are injected as environment variables
- [ ] Services respond to HTTP requests on port 8080

---

### Prompt: Create GitHub Actions CI/CD Pipeline

**Skill**: [github-actions-pipeline.md](../phase-4-iac-and-cicd/github-actions-pipeline.md)

```
I need to create a GitHub Actions workflow to build, test, scan, and deploy 
a Spring Boot microservice to Azure Container Apps.

Pipeline stages:
1. Build: Maven build, unit tests
2. Security: Dependency scan (OWASP)
3. Docker: Build multi-stage Docker image
4. Push: Push image to Azure Container Registry
5. Deploy: Deploy to Azure Container Apps (with health check)

Triggers:
- On push to main branch
- On pull requests (build only, no deploy)
- Manual dispatch with environment parameter

Environment variables:
- REGISTRY_URL: docker.azurecr.io
- REGISTRY_NAME: [your-acr-name]
- SERVICE_NAME: cliente-service
- ACR_USERNAME, ACR_PASSWORD (from GitHub Secrets)

Artifacts:
- Test reports (published)
- Docker image pushed to ACR

Please generate .github/workflows/[service]-deploy.yml
```

**Expected Output**:
```yaml
name: Cliente Service CI/CD

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]
  workflow_dispatch:

env:
  REGISTRY_URL: docker.azurecr.io
  SERVICE_NAME: cliente-service
  IMAGE: docker.azurecr.io/${{ secrets.ACR_NAME }}/cliente-service:${{ github.sha }}

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Set up JDK 21
        uses: actions/setup-java@v3
        with:
          java-version: '21'
          distribution: 'temurin'
          cache: maven
      
      - name: Build and test with Maven
        run: mvn clean verify
      
      - name: Upload test results
        if: always()
        uses: actions/upload-artifact@v3
        with:
          name: test-results
          path: target/surefire-reports/
  
  security-scan:
    runs-on: ubuntu-latest
    needs: build
    steps:
      - uses: actions/checkout@v3
      
      - name: Dependency Check
        uses: dependency-check/Dependency-Check_Action@main
        with:
          project: 'Cliente Service'
          path: '.'
          format: 'JSON'

  docker-build:
    runs-on: ubuntu-latest
    needs: [ build, security-scan ]
    if: github.ref == 'refs/heads/main'
    steps:
      - uses: actions/checkout@v3
      
      - name: Build Docker image
        run: docker build -t ${{ env.IMAGE }} .
      
      - name: Push to ACR
        run: |
          echo ${{ secrets.ACR_PASSWORD }} | docker login -u ${{ secrets.ACR_USERNAME }} --password-stdin ${{ env.REGISTRY_URL }}
          docker push ${{ env.IMAGE }}
  
  deploy:
    runs-on: ubuntu-latest
    needs: docker-build
    if: github.ref == 'refs/heads/main'
    steps:
      - uses: actions/checkout@v3
      
      - name: Azure CLI login
        uses: azure/login@v1
        with:
          creds: ${{ secrets.AZURE_CREDENTIALS }}
      
      - name: Deploy to Container Apps
        run: |
          az containerapp update \
            --name ${{ env.SERVICE_NAME }} \
            --resource-group ${{ secrets.AZURE_RESOURCE_GROUP }} \
            --image ${{ env.IMAGE }}
      
      - name: Health check
        run: |
          for i in {1..30}; do
            if curl -f http://${{ env.SERVICE_NAME }}.azurecontainerapps.io/actuator/health; then
              echo "Service is healthy"
              exit 0
            fi
            sleep 10
          done
          exit 1
```

**Validation**:
- [ ] Workflow file is syntactically valid (check GitHub)
- [ ] On push to main, workflow runs automatically
- [ ] Build stage completes within 5 minutes
- [ ] Image is pushed to ACR
- [ ] Service is deployed to Container Apps
- [ ] Health check passes (returns 200)

---

## Phase 5: Frontend & Integration

### Prompt: Create React Vite SPA

**Skill**: [react-vite-spa-scaffold.md](../phase-5-frontend-and-integration/react-vite-spa-scaffold.md)

```
I need to create a React + Vite + TypeScript single-page application 
for the SISTEMA-JAVA modernization project.

Project structure:
- Vite + React 18 + TypeScript
- React Router for navigation (Clientes, Fornecedores, Funcionários, Produtos pages)
- Component structure: pages, components, services, hooks
- API client using fetch (or Axios)
- Environment configuration (.env.dev, .env.prod)
- Build target: Azure Static Web Apps

Features:
- Responsive UI (Tailwind CSS or similar)
- CRUD pages for each domain (list, detail, edit, delete)
- Error handling and loading states
- Dark mode support (optional)

Folder structure:
src/
├── App.tsx
├── main.tsx
├── pages/
│   ├── ClientesPage.tsx
│   ├── FornecedoresPage.tsx
│   ├── FuncionariosPage.tsx
│   └── ProdutosPage.tsx
├── components/
│   ├── ClienteForm.tsx
│   ├── ClienteList.tsx
│   └── ... (other components)
├── services/
│   ├── apiClient.ts
│   ├── clienteService.ts
│   └── ... (other services)
└── styles/
    └── index.css

Please generate the Vite + React project.
```

**Expected Output**:
```bash
npm create vite@latest my-app -- --template react-ts
cd my-app
npm install
npm install react-router-dom tailwindcss axios
npm run dev  # Starts dev server at http://localhost:5173
```

```typescript
// src/services/apiClient.ts
import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export default apiClient;
```

**Validation**:
- [ ] `npm install` completes without errors
- [ ] `npm run dev` starts local dev server
- [ ] Pages are accessible: /clientes, /fornecedores, /funcionarios, /produtos
- [ ] API calls work (mock or local backend)
- [ ] `npm run build` produces optimized dist/

---

### Prompt: Implement BFF (Backend for Frontend)

**Skill**: [bff-pattern-implementation.md](../phase-5-frontend-and-integration/bff-pattern-implementation.md)

```
I need to create a BFF (Backend for Frontend) Spring Boot service 
that aggregates calls to domain services.

Purpose:
- Single API endpoint for React frontend
- Aggregates data from cliente, fornecedor, funcionario, produto services
- Handles pagination, filtering, sorting centrally
- Adds business logic (compute totals, format dates, etc.)
- Manages authentication/authorization for frontend

Endpoints:
- GET /api/bff/dashboard - Summary of all domains (count of clientes, fornecedores, etc.)
- GET /api/bff/clientes?page=0&size=10&sort=nome
- GET /api/bff/clientes/{id}/with-produtos - Cliente with related produtos
- POST /api/bff/clientes - Create (calls cliente-service internally)

Service calls:
- Calls internal endpoints (cliente-service:8080/api/clientes, etc.)
- Uses RestTemplate or WebClient for inter-service communication
- Handles timeouts and circuit breakers

Please generate BFF service structure.
```

**Expected Output**:
```java
@RestController
@RequestMapping("/api/bff")
@RequiredArgsConstructor
@Slf4j
public class BFFController {
    private final BFFService bffService;
    
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDTO> getDashboard() {
        return ResponseEntity.ok(bffService.getDashboard());
    }
    
    @GetMapping("/clientes")
    public ResponseEntity<Page<ClienteDTO>> listClientes(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "nome") String sort) {
        return ResponseEntity.ok(bffService.listClientes(page, size, sort));
    }
    
    @GetMapping("/clientes/{id}/with-produtos")
    public ResponseEntity<ClienteWithProdutosDTO> getClienteWithProdutos(
        @PathVariable Long id) {
        return ResponseEntity.ok(bffService.getClienteWithProdutos(id));
    }
}
```

**Validation**:
- [ ] BFF service starts on port 8081 (or configured port)
- [ ] Calls to domain services succeed (with mock or real services)
- [ ] Dashboard endpoint returns aggregated data
- [ ] Pagination works (page, size parameters honored)
- [ ] React frontend can call BFF endpoints

---

### Prompt: Configure Entra ID Authentication

**Skill**: [entra-id-authentication.md](../phase-5-frontend-and-integration/entra-id-authentication.md)

```
I need to integrate Azure Entra ID (formerly Azure AD) authentication 
into a React + Spring Boot application.

Frontend (React):
- Use @azure/msal-react for login/logout
- Redirect unauthenticated users to Microsoft login
- Store token in local storage
- Include token in API calls (Authorization: Bearer [token])

Backend (Spring Boot BFF):
- Validate JWT tokens from Entra ID
- Extract user info from token claims
- Enforce authorization on protected endpoints
- Use spring-security with OAuth2 Resource Server

Configuration:
- Entra ID Application Registration (app-id, tenant-id)
- API scopes and permissions
- Redirect URIs (http://localhost:3000, https://app.azurestaticwebapps.net)

Environment variables:
- REACT_APP_MSAL_CLIENT_ID (frontend)
- REACT_APP_MSAL_TENANT_ID (frontend)
- SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI (backend)
- SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_JWK_SET_URI (backend)

Please configure Entra ID authentication for the SPA.
```

**Expected Output**:
```typescript
// src/authConfig.ts
import { Configuration } from '@azure/msal-browser';

const msalConfig: Configuration = {
  auth: {
    clientId: import.meta.env.VITE_MSAL_CLIENT_ID,
    authority: `https://login.microsoftonline.com/${import.meta.env.VITE_MSAL_TENANT_ID}`,
    redirectUri: window.location.origin,
  },
  cache: {
    cacheLocation: 'localStorage',
  },
};

const loginRequest = {
  scopes: ['openid', 'profile', 'email'],
};

export { msalConfig, loginRequest };
```

```java
// Backend Spring Security
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeRequests()
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/api/bff/**").authenticated()
            .and()
            .oauth2ResourceServer()
                .jwt();
        return http.build();
    }
}
```

**Validation**:
- [ ] Entra ID App Registration created in Azure Portal
- [ ] React login redirects to Microsoft login page
- [ ] After authentication, token stored in localStorage
- [ ] API calls include Authorization header with token
- [ ] Backend validates token and allows access

---

### Prompt: Deploy React SPA to Azure Static Web Apps

**Skill**: [azure-static-web-apps-hosting.md](../phase-5-frontend-and-integration/azure-static-web-apps-hosting.md)

```
I need to deploy a React + Vite SPA to Azure Static Web Apps 
with automatic deployments on git push.

Requirements:
- Create Azure Static Web Apps resource
- Configure GitHub Actions workflow for build + deploy
- Custom domain (optional)
- HTTPS certificate (auto-provisioned by Azure)
- Environment-specific configuration (dev vs prod)
- API routing to BFF service

Build configuration:
- Build command: npm run build
- Output folder: dist
- App location: /
- API location: ../bff-service (relative) or https://bff-api.azurestaticwebapps.net

GitHub integration:
- Link repository to Static Web Apps
- Auto-deploy on push to main

Please configure Azure Static Web Apps.
```

**Expected Output**:
```yaml
# .github/workflows/static-web-apps.yml (auto-generated)
name: Azure Static Web Apps CI/CD

on:
  push:
    branches: [ main ]
  pull_request:
    types: [ opened, synchronize, reopened ]

jobs:
  build_and_deploy_job:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Build SPA
        run: |
          npm install
          npm run build
      
      - name: Deploy to Static Web Apps
        uses: Azure/static-web-apps-deploy@v1
        with:
          azure_static_web_apps_api_token: ${{ secrets.AZURE_STATIC_WEB_APPS_API_TOKEN }}
          repo_token: ${{ secrets.GITHUB_TOKEN }}
          action: "upload"
          app_location: "/"
          output_location: "dist"
          api_location: "api"
```

**Validation**:
- [ ] Static Web Apps resource created in Azure Portal
- [ ] GitHub repository linked to Static Web Apps
- [ ] Push to main triggers GitHub Actions workflow
- [ ] Build completes within 3 minutes
- [ ] SPA deployed to https://[app-name].azurestaticwebapps.net
- [ ] API calls routed to BFF service

---

## Additional Resources

**Copilot Tips**:
1. **Copy-paste exactly** - Use the prompts verbatim for best results
2. **Update filenames/values** - Replace [PLACEHOLDER] with actual values
3. **Validate each output** - Follow the "Validation" section for each prompt
4. **Ask for clarification** - If Copilot's output differs, ask "Why?" to understand reasoning
5. **Iterate** - Good code takes 2-3 iterations; don't expect perfect first try

**When Copilot Hallucinates**:
- It might suggest non-existent libraries or outdated syntax
- Validate library names in Maven Central or npmjs.com
- Check Java version compatibility (target Java 21)
- Run `mvn clean package` or `npm run build` immediately to catch errors early

**Performance Tips**:
- Use "@latest" tags to get newest versions at prompt time
- Reference skill files for context (not all needed every prompt)
- Batch related tasks (e.g., all CRUD methods in one prompt, all tests in next)
- Build and test immediately after code generation

---

## Troubleshooting Copilot Issues

**"Copilot didn't generate complete code"**
- Add to prompt: "Please generate the entire file, including imports and package declaration"
- Or ask follow-up: "Continue from where you left off"

**"Code doesn't compile after Copilot generation"**
- Check pom.xml dependencies (Copilot might suggest missing libraries)
- Verify package names and class names (typos are common)
- Run `mvn clean compile` to see exact error

**"Copilot generated outdated code"**
- Ask: "Using Spring Boot 3.x, what's the recommended way to..."
- Or specify: "Using Java 21, Spring Boot 3.2, Spring Security 6..."

**"Multiple possible solutions; which should I use?"**
- Ask Copilot: "Which approach is better for microservices?" or "Which is more performant?"
- Reference the relevant skill document for guidance

---

## Next Steps

- Start with **Phase 1 skills** using **SQL injection and credential prompts** above
- As you complete each phase, new prompts become relevant
- Bookmark this page for quick reference during execution
- Update this file with new prompts discovered during development

Good luck with the migration! 🚀
