# SISTEMA-JAVA-MODERNIZADO

This folder is the modernization workspace for the legacy project.

## Rules
- Keep legacy baseline untouched in SISTEMA-JAVA.
- Implement all modernization work only in this folder.
- Follow spec-driven development (SDD) before coding.

## SDD entrypoint
Start in docs/sdd/README.md and execute phases in order.

## Engineering principles
- SOLID and clean code first.
- Ports and adapters style for low coupling.
- Reliability and scalability as default, not optional.
- Microservices-first for business domains with clear ownership boundaries.
- Azure Well-Architected priorities: reliability, security, performance efficiency, operational excellence, cost optimization.

## Proposed target stack
- Java 21
- Spring Boot 3.x
- Domain microservices + optional BFF
- Frontend SPA (React or Angular)
- PostgreSQL (Azure)
- Azure Container Apps
- Azure Static Web Apps
- Azure Key Vault
- Azure Monitor + Application Insights
- GitHub Actions
