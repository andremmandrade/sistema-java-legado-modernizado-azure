# Troubleshooting Common Issues

**Purpose**: Fast diagnosis and resolution for issues during modernization. Use this guide before escalating.

---

## Phase 1: Legacy Refactor
- **SQL Injection**: False positives? Check for string concatenation, use PreparedStatement.
- **Connection Pooling**: Pool exhaustion? Tune HikariCP, check for unclosed connections.
- **Credentials**: Plaintext in code? Move to env vars or Key Vault.

---

## Phase 2: Spring Boot Migration
- **Classpath Issues**: Missing dependencies? Check pom.xml, use dependency management.
- **JPA Mapping**: Entity errors? Validate @Entity, @Id, and field types.
- **Profile Config**: Wrong config loaded? Use `@ActiveProfiles` in tests.

---

## Phase 3: Containerization
- **Docker Build Fails**: Check Dockerfile for missing dependencies, use multi-stage builds.
- **Image Size**: Too large? Remove build tools in final image, use `.dockerignore`.
- **Layer Caching**: Slow builds? Order COPY/RUN for cache efficiency.

---

## Phase 4: Deployment & IaC
- **Health Checks**: Failing? Validate endpoint, port, and readiness probe config.
- **Traffic Routing**: 404/502 errors? Check ingress, DNS, and service names.
- **Secrets**: Not loading? Validate env var names, Azure Key Vault integration.

---

## Phase 5: Frontend & Integration
- **CORS Errors**: Check allowed origins, headers, and credentials config.
- **Auth Token Issues**: Expired/invalid? Validate JWT handling in BFF/backend.
- **Trace Context**: Missing traces? Ensure OpenTelemetry is initialized in frontend and backend.

---

## Network & Database
- **DNS Issues**: Use `nslookup`/`dig` in container, check /etc/resolv.conf.
- **Certificate Errors**: Validate CA trust, update certs in container.
- **Schema Evolution**: Migration errors? Use Flyway/Liquibase, validate DB state before deploy.
- **Data Migration**: Data loss? Backup before migration, validate row counts after.

---

## Quick Fixes
- Clean/rebuild project (`mvn clean install`)
- Restart Docker containers/services
- Check logs in Azure Monitor/OpenTelemetry
- Use Playwright for E2E test debugging
- Validate all environment variables are set

---

## Copilot Prompt (Ready to Use)

```
I am migrating a Java monolith to microservices with Spring Boot and React SPA.
List common issues and troubleshooting steps for:
- SQL injection, connection pooling
- Spring Boot migration, JPA mapping
- Docker builds, image size
- IaC/deployment, health checks
- Frontend: CORS, auth, tracing
- Network, database, schema evolution
Include quick fixes and validation steps.
```
