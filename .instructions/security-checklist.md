# Security Checklist

**Purpose**: Security review before every commit, PR, and deployment. Use this as a gate for all phases.

---

## General
- [ ] No plaintext credentials in code or config
- [ ] All secrets externalized (env vars, Key Vault)
- [ ] Dependencies scanned for vulnerabilities (OWASP, Dependabot)
- [ ] No hardcoded URLs, IPs, or tokens
- [ ] No public static fields for sensitive data

---

## Phase 1: Security Hardening
- [ ] All SQL queries parameterized (no string concatenation)
- [ ] All DAOs refactored to use PreparedStatement
- [ ] Connection pooling enabled (HikariCP)
- [ ] SLF4J logging replaces System.out/JOptionPane
- [ ] Empty catch blocks eliminated (log or rethrow)

---

## Phase 2: Spring Boot Migration
- [ ] Spring Security enabled (minimum: basic auth)
- [ ] Input validation on all API endpoints
- [ ] No business logic in controllers
- [ ] Error handling returns structured messages (no stack traces)
- [ ] JPA entities use field-level access (no public fields)

---

## Phase 3: Containerization
- [ ] No secrets in Dockerfiles or images
- [ ] Health/readiness endpoints secured (no sensitive info)
- [ ] OpenTelemetry trace context not leaking secrets
- [ ] Container images scanned for vulnerabilities

---

## Phase 4: IaC & CI/CD
- [ ] Bicep/Terraform templates have no secrets in code
- [ ] GitHub Actions secrets used for all credentials
- [ ] RBAC least privilege for pipelines
- [ ] All infra changes reviewed before apply

---

## Phase 5: Frontend & Integration
- [ ] No secrets in frontend code or .env
- [ ] CORS configured securely (origins, headers)
- [ ] JWT tokens validated in BFF/backend
- [ ] No sensitive data in logs or error messages
- [ ] OpenTelemetry trace IDs do not expose user data

---

## Copilot Prompt (Ready to Use)

```
I am reviewing a PR for a Java/React modernization project.
Generate a security checklist for:
- Java: SQL injection, secrets, logging
- Spring Boot: input validation, error handling
- Docker: secrets, image scanning
- IaC: Bicep/Terraform, GitHub Actions
- Frontend: CORS, JWT, trace context
Include validation steps for each phase.
```
