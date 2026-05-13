# Dependencies and Integrations Assessment

## Build and runtime dependencies

### Current state
- Build system: NetBeans Ant project.
- Java level: 1.8.
- Database driver dependency: PostgreSQL driver via IDE-managed classpath.

### Evidence
- build.xml (NetBeans generated Ant wrapper)
- nbproject/project.properties (javac.source and javac.target set to 1.8)
- nbproject/project.properties (libs.PostgreSQLDriver.classpath)

### Risks
- Dependency management tied to IDE setup.
- Harder reproducible builds outside NetBeans.
- Java 8 baseline limits modern libraries and security posture.

## Database integration

### Current state
- Direct JDBC use with Statement.
- No prepared statements.
- No explicit transaction model.
- No connection pool.

### Risks
- SQL injection.
- Connection exhaustion and unstable behavior.
- Weak concurrency behavior under load.

## File and environment integration

### Current state
- DB config loaded from files: ip.txt, usr.txt, pass.txt.
- UI includes machine-specific path assumptions.

### Risks
- Secret leakage.
- Environment drift between machines.
- Poor portability and cloud readiness.

## Operational integration

### Current state
- No structured logging framework.
- No tracing, metrics, or health endpoints.
- Error reporting mixed with Swing dialogs.

### Risks
- Low observability.
- Slow incident response.
- No production operations baseline.

## Target dependency strategy

1. Platform and framework
- Java 21 LTS
- Spring Boot 3.x
- Maven or Gradle with lockable dependency strategy

2. Data and resiliency
- Spring Data or explicit repository layer
- HikariCP connection pool
- Flyway for schema migrations
- Resilience4j for retries/timeouts/circuit breaker where needed

3. Security and config
- Azure Key Vault
- Managed Identity
- Externalized config per environment

4. Telemetry and operations
- OpenTelemetry instrumentation
- Application Insights + Azure Monitor
- Structured logging with correlation id

5. Delivery
- GitHub Actions for CI/CD
- Containerized services on Azure Container Apps
- Frontend on Azure Static Web Apps
