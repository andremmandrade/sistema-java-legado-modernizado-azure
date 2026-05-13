# Skill: Generate Spring Boot Project

**Purpose**: Scaffold a new Spring Boot 3.x project with OpenTelemetry, PostgreSQL, and modern best practices.

---

## Steps
1. Use Spring Initializr (https://start.spring.io/) or Copilot prompt to generate project
2. Add dependencies: Spring Web, Spring Data JPA, PostgreSQL Driver, OpenTelemetry, Lombok
3. Set Java version to 21 (LTS)
4. Configure application.yaml for DB, logging, and tracing
5. Add Dockerfile for containerization
6. Validate project builds and runs locally

---

## Validation
- Project builds with `./mvnw clean install`
- Health endpoint returns 200
- OpenTelemetry traces visible in logs

---

## Copilot Prompt
```
Generate a Spring Boot 3.2 project with:
- Java 21
- Spring Web, Spring Data JPA, PostgreSQL
- OpenTelemetry instrumentation
- Dockerfile for containerization
Include application.yaml and health endpoint.
```
