# Instructions & Guidance Documents

This folder contains **global instructions** that apply across all phases (not phase-specific). Use these guides during execution to ensure consistency, quality, and safety.

---

## 🔍 Observability (All Phases)

**SISTEMA-JAVA-MODERNIZADO uses OpenTelemetry + Azure Monitor for comprehensive observability.**

See [ADR-0003: Observability Strategy](../docs/sdd/09-adr/ADR-0003-observability-strategy.md) for detailed decision rationale.

**Quick Reference**:
- **Phase 1-2**: SLF4J structured logging + OpenTelemetry library (no config)
- **Phase 3**: Enable OpenTelemetry SDK + Azure Monitor exporter (auto-instrumentation starts)
- **Phase 4**: Add metrics and alerting (autoscaling)
- **Phase 5**: Frontend tracing (end-to-end visibility)

**When writing code**, reference prompts in [copilot-prompts-library.md](copilot-prompts-library.md#opentelemetry-section) for OpenTelemetry patterns.

---

## 📋 [copilot-prompts-library.md](copilot-prompts-library.md) ⭐ USE DAILY!

**Purpose**: Pre-tested Copilot prompts for common modernization tasks.

**When to Use**:
- Before writing code, copy a prompt from this library
- Use for refactoring patterns, code generation, and debugging
- Prompts are validated against SISTEMA-JAVA codebase examples
- Includes expected output and validation steps

**Contents**:
- Phase 1: SQL injection fix prompts (all DAO patterns)
- Phase 1: Credentials externalization prompts
- Phase 2: Spring Boot project generation (includes OpenTelemetry dependency)
- Phase 2: JPA entity mapping prompts
- Phase 3: **⭐ Enable OpenTelemetry with Azure Monitor** (key section)
- Phase 3: Dockerfile best practices
- Phase 4: **⭐ OpenTelemetry metrics & autoscaling** (key section)
- Phase 5: React SPA scaffolding
- Phase 5: **⭐ Frontend OpenTelemetry instrumentation** (key section)
- Phase 5: BFF pattern implementation

**Framework Decision**: See "Spring Boot vs Quarkus" section for comparison and recommendation.

---

## 🧪 [testing-strategy-execution.md](testing-strategy-execution.md)

**Purpose**: Unified testing framework across all 5 phases.

**When to Use**:
- Before writing any code, understand the test strategy for that phase
- When creating tests, follow the patterns documented here
- For integration/E2E tests, use the TestContainers patterns
- For performance testing, use JMeter/load test scenarios

**Contents**:
- Unit testing patterns (JUnit 5, @Test, assertions)
- Integration testing with TestContainers (PostgreSQL, mockservers)
- E2E testing with Playwright (user workflows)
- Test coverage targets by phase
- Mocking and stubbing patterns
- Performance/load testing baseline

---

## 🔒 [security-checklist.md](security-checklist.md)

**Purpose**: Security review checklist before every commit/PR.

**When to Use**:
- Before code review, run through the checklist
- Before deployment, verify all boxes checked
- Especially critical for Phase 1 (security hardening)

**Contents**:
- Input validation checklist (no SQL injection, XSS, etc.)
- Authentication/authorization review (Entra ID integration)
- Secrets management (no plaintext credentials)
- Dependency scanning (outdated/vulnerable packages)
- Code review standards
- Security gates per phase

---

## 👀 [code-review-standards.md](code-review-standards.md)

**Purpose**: Code quality and architecture standards for reviews.

**When to Use**:
- Before submitting PR for review
- When reviewing teammate's code
- To maintain consistent quality across phases

**Contents**:
- SOLID principles checklist
- Clean code standards (naming, functions, comments)
- Architecture review (layering, dependencies)
- Performance considerations
- Logging best practices
- Testing coverage requirements
- Common anti-patterns to avoid

---

## 🔧 [troubleshooting-common-issues.md](troubleshooting-common-issues.md)

**Purpose**: Diagnosis and resolution for common issues during migration.

**When to Use**:
- When you encounter a build error, test failure, or deployment issue
- To learn lessons from previous problems (don't repeat mistakes)
- For quick diagnosis before asking for help

**Contents**:
- Phase 1: SQL injection fixes (false positives, parameterization issues)
- Phase 1: Connection pooling (timeout errors, pool exhaustion)
- Phase 2: Spring Boot migration (classpath issues, JPA mapping)
- Phase 3: Docker builds (image size, layer caching)
- Phase 4: Deployment (health checks, traffic routing)
- Phase 5: Frontend (CORS, auth token handling)
- Network issues (DNS, certificate validation)
- Database issues (schema evolution, data migration)

---

## Quick Navigation

**By Task Type**:

| I need to... | Read this |
|---|---|
| Generate code with Copilot | [copilot-prompts-library.md](copilot-prompts-library.md) |
| Write tests | [testing-strategy-execution.md](testing-strategy-execution.md) |
| Review code for security | [security-checklist.md](security-checklist.md) |
| Review code for quality | [code-review-standards.md](code-review-standards.md) |
| Fix a build/runtime error | [troubleshooting-common-issues.md](troubleshooting-common-issues.md) |

**By Phase**:

| Phase | Skills | Instructions |
|---|---|---|
| **Phase 1** | [4 security hardening skills](../phase-1-security-hardening/) | All instructions apply |
| **Phase 2** | [5 Spring Boot migration skills](../phase-2-spring-boot-migration/) | Focus on testing-strategy, code-review |
| **Phase 3** | [4 containerization skills](../phase-3-containerization/) | Focus on copilot-prompts (Docker/Kubernetes) |
| **Phase 4** | [4 IaC & CI/CD skills](../phase-4-iac-and-cicd/) | Focus on security-checklist (secrets in Bicep) |
| **Phase 5** | [4 frontend & integration skills](../phase-5-frontend-and-integration/) | Focus on testing-strategy (E2E), security-checklist (auth) |

---

## Integration with Skills

**Skills** (in `.skills/`) are **how** to execute modernization (step-by-step guides per task).

**Instructions** (in `.instructions/`) are **what to do** at every stage (general practices).

```
Execution Flow:
1. Read relevant Phase in .skills/README.md
2. Start first skill for that phase
3. Use copilot-prompts-library.md to generate code
4. Follow testing-strategy-execution.md to write tests
5. Use code-review-standards.md for peer review
6. Run through security-checklist.md before commit
7. If issues arise, check troubleshooting-common-issues.md
8. Move to next skill
```

---

## Frequency of Use

**Read Once (Setup)**:
- [copilot-prompts-library.md](copilot-prompts-library.md) - Bookmark this, refer often

**Read at Start of Each Phase**:
- Relevant Phase in [../skills/README.md](../skills/README.md)

**Read Before Every Code Review**:
- [security-checklist.md](security-checklist.md)
- [code-review-standards.md](code-review-standards.md)

**Read When Debugging**:
- [troubleshooting-common-issues.md](troubleshooting-common-issues.md)

---

## Next: Create the Other Instructions Files

This README is a placeholder. The actual instructions will be created in separate files:

1. ✅ This README
2. 🔲 copilot-prompts-library.md (next)
3. 🔲 testing-strategy-execution.md (next)
4. 🔲 security-checklist.md (next)
5. 🔲 code-review-standards.md (next)
6. 🔲 troubleshooting-common-issues.md (next)

These will be created in the next agent turn or by team members as they execute the migration.
