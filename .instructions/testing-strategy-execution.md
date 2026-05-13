# Testing Strategy & Execution

**Purpose**: Unified, actionable testing framework for all 5 phases of modernization.

---

## Principles
- **Test early, test often**: Write tests before/with code (TDD encouraged)
- **Automate everything**: All tests must run in CI/CD (GitHub Actions)
- **Shift left**: Catch issues before deployment
- **Coverage targets**: 80%+ unit, 70%+ integration, 100% critical paths

---

## By Phase

### Phase 1: Legacy Refactor
- **Unit**: Refactor DAO logic, add JUnit 5 tests for all CRUD
- **Integration**: Use TestContainers for PostgreSQL
- **Security**: Test SQL injection fixes (malicious input)
- **Validation**: All DAOs pass CRUD + injection tests

### Phase 2: Spring Boot Migration
- **Unit**: Service, repository, controller tests (JUnit 5)
- **Integration**: Spring Boot Test + TestContainers
- **API**: OpenAPI contract tests (Swagger, RestAssured)
- **Validation**: All endpoints covered, contract matches OpenAPI

### Phase 3: Containerization
- **Smoke**: Docker image starts, health endpoint returns 200
- **Integration**: Service-to-service calls (TestContainers network)
- **Observability**: Validate logs/traces in Azure Monitor

### Phase 4: IaC & CI/CD
- **Pipeline**: All tests run in GitHub Actions
- **IaC**: Bicep/Terraform lint/test (what-if, validate)
- **Deployment**: Blue/green or canary tested with Playwright

### Phase 5: Frontend & Integration
- **Unit**: React components (Jest, React Testing Library)
- **E2E**: Playwright for user journeys (login, CRUD, error flows)
- **Integration**: BFF + backend API tests
- **Observability**: Validate frontend traces in Azure Monitor

---

## Patterns & Tools
- **JUnit 5**: All Java unit/integration tests
- **Mockito**: Mock dependencies in unit tests
- **TestContainers**: Real PostgreSQL, networked microservices
- **RestAssured**: API contract validation
- **Playwright**: E2E browser automation (frontend)
- **Coverage**: JaCoCo (Java), Istanbul (JS)

---

## Example: TestContainers for PostgreSQL

```java
@Container
static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

@BeforeAll
static void setup() {
    System.setProperty("DB_URL", postgres.getJdbcUrl());
    System.setProperty("DB_USER", postgres.getUsername());
    System.setProperty("DB_PASS", postgres.getPassword());
}
```

---

## Validation Checklist
- [ ] All new code has unit tests
- [ ] Integration tests run in CI/CD
- [ ] E2E tests cover critical user journeys
- [ ] Coverage reports generated and reviewed
- [ ] All tests pass before merge/deploy

---

## Copilot Prompt (Ready to Use)

```
I am modernizing a Java monolith to microservices with Spring Boot and React SPA.
Generate a complete test strategy for:
- Java: JUnit 5, Mockito, TestContainers
- API: OpenAPI contract tests
- Frontend: Jest, Playwright
- CI/CD: GitHub Actions
Include code examples for each layer and validation checklist.
```
