# Skills Library - Modernization Execution

This folder contains **domain-specific skills** organized by modernization phase. Each skill is a step-by-step guide with Copilot prompts, code patterns, and validation checkpoints to execute the migration efficiently.

## How to Use Skills

**During Execution**:
1. Select the active phase (Phase 1-5)
2. Read the skill document for your current task
3. Use the included Copilot prompt to generate code/refactoring
4. Follow the **Validation** section to verify correctness
5. Check against **Common Pitfalls** before moving forward

**Before Each Sprint**:
- Read all skills in that phase to understand dependencies and sequencing
- Check **Prerequisites** in each skill (e.g., "Phase 1 security hardening must be complete before Phase 2")
- Coordinate with team on estimated effort and blockers

---

## Phase 1: Security Hardening (Weeks 1-2)

**Goal**: Fix critical vulnerabilities, externalize secrets, establish observability baseline.

### Skills in This Phase:

1. **[fix-sql-injection-patterns.md](phase-1-security-hardening/fix-sql-injection-patterns.md)**
   - Refactor 22 instances of dynamic SQL to parameterized queries
   - Evidence: ClienteDAO.java:34, ProdutoDAO.java:30-33, FornecedorDAO.java:33-36, etc.
   - Effort: ~5 days
   - Blocker: Highest priority (CRITICAL vulnerability)

2. **[externalize-credentials.md](phase-1-security-hardening/externalize-credentials.md)**
   - Remove plaintext credentials from Conexao.java:14-16, ReadFiles.java:10-12
   - Migrate to environment variables + Azure Key Vault
   - Effort: ~2 days
   - Blocker: Prerequisite for Phase 2 containerization

3. **[setup-connection-pooling.md](phase-1-security-hardening/setup-connection-pooling.md)**
   - Add HikariCP to Conexao.java, replace individual connection creates
   - Fix connection leak at Conexao.java:54 (commented-out con.close())
   - Effort: ~1 day
   - Validation: Connection pool metrics in logs

4. **[implement-structured-logging.md](phase-1-security-hardening/implement-structured-logging.md)**
   - Replace 81+ System.out.println with SLF4J + Logback
   - Structure logs for Application Insights ingestion
   - Effort: ~3 days
   - Validation: Logs appear in Azure Monitor within 2 minutes

**Phase 1 Deliverables**:
- [ ] All SQL statements parameterized (22 fixes verified)
- [ ] Credentials removed from code (ReadFiles.java and Conexao.java clean)
- [ ] Connection pooling active (HikariCP 5.0+)
- [ ] Structured logging in place (SLF4J + Logback config)
- [ ] All Phase 1 tests passing (unit coverage >70%)
- [ ] Running on Java 11 LTS minimum (goal: 21 LTS)

---

## Phase 2: Spring Boot Migration (Weeks 3-5)

**Goal**: Extract microservices from monolith, implement JPA, establish APIs.

### Skills in This Phase:

1. **[setup-spring-boot-project.md](phase-2-spring-boot-migration/setup-spring-boot-project.md)** ⭐ Add OpenTelemetry Dependency
   - Generate Spring Boot 3.x base project with Maven
   - Structure: separate modules per domain (client-service, supplier-service, etc.)
   - **Add OpenTelemetry dependency** (library only, no configuration yet):
     ```xml
     <dependency>
         <groupId>io.opentelemetry</groupId>
         <artifactId>opentelemetry-api</artifactId>
         <version>1.32.0</version>
     </dependency>
     ```
   - Effort: ~1 day
   - Prerequisite: Phase 1 security hardening complete
   - **See**: copilot-prompts-library.md "Generate Spring Boot with OpenTelemetry" section

2. **[jpa-entity-mapping.md](phase-2-spring-boot-migration/jpa-entity-mapping.md)**
   - Map legacy domain objects to JPA entities
   - Use existing database schema (no migration needed)
   - Handle relationships (foreign keys, one-to-many, many-to-one)
   - Effort: ~4 days
   - Evidence: Models Cliente, Fornecedor, Funcionário, Produto from legacy

3. **[implement-repositories.md](phase-2-spring-boot-migration/implement-repositories.md)**
   - Create Spring Data JPA repositories for each domain
   - Replace legacy DAO classes entirely
   - Implement custom queries where needed
   - Effort: ~3 days
   - Validation: All CRUD operations tested with integration tests

4. **[create-rest-controllers.md](phase-2-spring-boot-migration/create-rest-controllers.md)**
   - Expose REST APIs for each domain (OpenAPI 3.0)
   - Map legacy View layer logic to controller endpoints
   - Effort: ~3 days
   - Validation: Swagger UI shows all endpoints

5. **[validation-and-error-handling.md](phase-2-spring-boot-migration/validation-and-error-handling.md)**
   - Implement input validation at API boundary (replace UI-level checks)
   - Global error handler for consistent error responses
   - Effort: ~2 days
   - Validation: Invalid requests return 400 with structured error messages

**Phase 2 Deliverables**:
- [ ] Spring Boot project generated and building successfully
- [ ] All 4 domain services created (client, supplier, employee, product)
- [ ] JPA entities mapped to legacy schema
- [ ] Repositories implemented (no legacy DAO code remains)
- [ ] REST APIs exposed and documented (OpenAPI)
- [ ] Integration tests passing (>80% coverage)
- [ ] Can start all services locally (docker-compose up)

---

## Phase 3: Containerization (Weeks 6-8)

**Goal**: Package services as containers, integrate with observability.

### Skills in This Phase:

⭐ **Key Milestone**: Enable OpenTelemetry auto-instrumentation for distributed tracing across all microservices.

1. **[dockerfile-best-practices.md](phase-3-containerization/dockerfile-best-practices.md)**
   - Create Dockerfile per domain service
   - Multi-stage builds for optimized image size
   - Non-root user for security
   - Effort: ~2 days
   - Validation: Image size <300MB per service

2. **[multi-stage-builds.md](phase-3-containerization/multi-stage-builds.md)**
   - Builder stage: Maven build with dependency caching
   - Runtime stage: JRE only, minimal image
   - Effort: ~1 day
   - Validation: Build cache hits on unchanged dependencies

3. **[health-checks-and-liveness.md](phase-3-containerization/health-checks-and-liveness.md)**
   - Implement /actuator/health endpoints
   - Readiness probe: database connectivity
   - Liveness probe: HTTP endpoint response
   - Effort: ~1 day
   - Validation: Health checks return 200 immediately after startup

4. **[enable-opentelemetry-azure-monitor.md](phase-3-containerization/enable-opentelemetry-azure-monitor.md)** ⭐ Core Phase 3 Skill
   - Enable OpenTelemetry SDK + Azure Monitor exporter
   - Auto-instrument HTTP, JDBC, Spring Framework
   - Send traces to Azure Monitor (distributed tracing)
   - Add trace correlation to SLF4J logs
   - Effort: ~2 days
   - **Replaces**: Old "logging-to-application-insights.md" (now obsolete)
   - **See**: ADR-0003 for strategy, copilot-prompts-library.md for prompts

**Phase 3 Deliverables**:
- [ ] Dockerfile per service with multi-stage builds
- [ ] Docker Compose for local testing (all services + PostgreSQL)
- [ ] Images pushed to Azure Container Registry
- [ ] Health checks responding correctly
- [ ] Application Insights integration working
- [ ] Logs and traces visible in Azure Monitor

---

## Phase 4: IaC and CI/CD (Weeks 9-10)

**Goal**: Automate deployment, establish progressive rollout.

### Skills in This Phase:

1. **[bicep-for-container-apps.md](phase-4-iac-and-cicd/bicep-for-container-apps.md)**
   - Define Container Apps environment, scale settings, secrets
   - Reference Key Vault for credentials
   - Set up autoscaling rules (CPU >70%)
   - Effort: ~2 days
   - Validation: Infrastructure deploys successfully, no manual steps

2. **[github-actions-pipeline.md](phase-4-iac-and-cicd/github-actions-pipeline.md)**
   - Build → Test → Security Scan → Push → Deploy pipeline
   - Per-service workflows with dependency management
   - Effort: ~3 days
   - Validation: CI/CD pipeline executes end-to-end in <10 minutes

3. **[progressive-deployment.md](phase-4-iac-and-cicd/progressive-deployment.md)**
   - Blue/green deployment for zero-downtime releases
   - Canary rollout with traffic splitting (10% → 50% → 100%)
   - Automated rollback on health check failure
   - Effort: ~2 days
   - Validation: Deploy during business hours with monitoring

4. **[opentelemetry-metrics-and-autoscaling.md](phase-4-iac-and-cicd/opentelemetry-metrics-and-autoscaling.md)** ⭐ Observability + Automation
   - Add metrics collection to OpenTelemetry (Prometheus exporter)
   - Configure Azure Monitor alerts on metrics
   - Enable Container Apps autoscaling based on CPU/memory/custom metrics
   - Set thresholds for error rates and latency
   - Effort: ~2 days
   - **Note**: Builds on Phase 3 OpenTelemetry foundation
   - **See**: copilot-prompts-library.md "Configure OpenTelemetry metrics" section

**Phase 4 Deliverables**:
- [ ] Bicep templates for all infrastructure (Container Apps, Key Vault, App Insights)
- [ ] GitHub Actions workflows per service (build, test, deploy)
- [ ] Progressive deployment working (canary 10% first)
- [ ] Monitoring and alerting in place
- [ ] Runbooks for incident response


**Goal**: Build React SPA, implement BFF, integrate Entra ID.

### Skills in This Phase:

1. **[react-vite-spa-scaffold.md](phase-5-frontend-and-integration/react-vite-spa-scaffold.md)**
2. **[bff-pattern-implementation.md](phase-5-frontend-and-integration/bff-pattern-implementation.md)**
   - BFF (Backend for Frontend) Spring Boot service
3. **[entra-id-authentication.md](phase-5-frontend-and-integration/entra-id-authentication.md)**
   - Implement OAuth 2.0 code flow (PKCE)
   - Token refresh and session management
   - Effort: ~2 days
   - Validation: Login/logout flow works, tokens visible in browser dev tools

4. **[opentelemetry-frontend-tracing.md](phase-5-frontend-and-integration/opentelemetry-frontend-tracing.md)** ⭐ End-to-End Observability
   - Add OpenTelemetry instrumentation to React SPA
   - Propagate trace IDs from frontend → BFF → domain services
   - Correlate user actions with backend requests in Azure Monitor
   - Effort: ~2 days
   - **Enables**: Complete distributed tracing across entire stack
   - **See**: copilot-prompts-library.md "Frontend OpenTelemetry" section

5. **[azure-static-web-apps-hosting.md](phase-5-frontend-and-integration/azure-static-web-apps-hosting.md)**
   - Deploy React SPA to Azure Static Web Apps
   - Enable CDN and caching
   - Effort: ~1 day
   - Validation: SPA accessible at custom HTTPS URL

**Phase 5 Deliverables**:
- [ ] React SPA (Vite) built and tested locally
- [ ] BFF service running and aggregating API calls
- [ ] Entra ID integration working (login redirects to Microsoft)
- [ ] SPA hosted on Azure Static Web Apps
- [ ] E2E tests passing (Playwright)
- [ ] Performance metrics: LCP <2.5s, FCP <1.8s

---

## Skills Cross-Reference

**By Task Type**:
- **Database**: [fix-sql-injection-patterns.md](phase-1-security-hardening/fix-sql-injection-patterns.md), [jpa-entity-mapping.md](phase-2-spring-boot-migration/jpa-entity-mapping.md), [implement-repositories.md](phase-2-spring-boot-migration/implement-repositories.md)
- **API Design**: [create-rest-controllers.md](phase-2-spring-boot-migration/create-rest-controllers.md), [bff-pattern-implementation.md](phase-5-frontend-and-integration/bff-pattern-implementation.md)
- **Security**: [externalize-credentials.md](phase-1-security-hardening/externalize-credentials.md), [entra-id-authentication.md](phase-5-frontend-and-integration/entra-id-authentication.md)
- **Observability**: [implement-structured-logging.md](phase-1-security-hardening/implement-structured-logging.md), [enable-opentelemetry-azure-monitor.md](phase-3-containerization/enable-opentelemetry-azure-monitor.md), [opentelemetry-metrics-and-autoscaling.md](phase-4-iac-and-cicd/opentelemetry-metrics-and-autoscaling.md)
- **Deployment**: [dockerfile-best-practices.md](phase-3-containerization/dockerfile-best-practices.md), [bicep-for-container-apps.md](phase-4-iac-and-cicd/bicep-for-container-apps.md), [github-actions-pipeline.md](phase-4-iac-and-cicd/github-actions-pipeline.md)
   4. **[implement-structured-logging.md](phase-1-security-hardening/implement-structured-logging.md)** ⭐ Critical for Phase 3 OpenTelemetry

**By Tool/Technology**:
- **Copilot**: See [../.instructions/copilot-prompts-library.md](../.instructions/copilot-prompts-library.md) for pre-tested prompts
- **Testing**: See [../.instructions/testing-strategy-execution.md](../.instructions/testing-strategy-execution.md) for test patterns
- **Security Review**: See [../.instructions/security-checklist.md](../.instructions/security-checklist.md) before each commit

---

## Prerequisites Matrix

```
Phase 1 (Security Hardening)
  └─ Phase 2 (Spring Boot Migration)
      ├─ Phase 3 (Containerization)
      │   └─ Phase 4 (IaC & CI/CD)
      └─ Phase 5 (Frontend) [parallel with Phase 4]
```

**Cannot start Phase 2** until:
- Phase 1 SQL injection fixes verified
- Phase 1 credential externalization complete

**Cannot start Phase 3** until:
- Phase 2 Spring Boot microservices all passing tests
- Phase 2 REST APIs documented

**Cannot start Phase 4** until:
- Phase 3 Docker images building and running locally
- Phase 3 Application Insights integration verified

**Can start Phase 5** once:
- Phase 2 Spring Boot services API-complete (even if Phase 3 containerization not done)
- Entra ID app registration created by platform team

---

## Quick Reference: Copilot Workflow

For **every skill**, the pattern is:
1. **Diagnostic** - Show Copilot the problem (e.g., SQL injection code)
2. **Specification** - Ask Copilot for the fixed pattern
3. **Generation** - Let Copilot generate code for all instances
4. **Validation** - Run tests to confirm correctness
5. **Review** - Security + code review checklist before merge

See [../.instructions/copilot-prompts-library.md](../.instructions/copilot-prompts-library.md) for example prompts pre-tested on SISTEMA-JAVA codebase.

---

## Notes

- Each skill includes Copilot prompt(s) pre-tested against SISTEMA-JAVA examples
- Effort estimates assume 2 developers per phase
- Dependencies noted in each skill (e.g., "requires Phase 1 complete")
- All skills reference specific line numbers in legacy codebase for concrete guidance
