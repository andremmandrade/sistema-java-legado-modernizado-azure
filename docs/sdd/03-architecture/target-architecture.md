# Target Architecture

## Style
- Microservices-first by domain bounded context.
- Frontend web separated from backend services, using BFF or API gateway.
- Hexagonal architecture (ports and adapters).

## Layers
- API layer: controllers, DTOs, validation.
- Application layer: use cases and orchestration.
- Domain layer: entities, value objects, domain services.
- Infrastructure layer: repositories, external adapters, messaging, observability.

## Service topology
- client-service
- supplier-service
- employee-service
- product-service
- optional bff-service for frontend orchestration
- frontend-web (SPA)

## Azure runtime
- Azure Container Apps for microservices and BFF hosting.
- Azure Static Web Apps for frontend hosting.
- Azure PostgreSQL as primary datastore.
- Azure Key Vault for secrets.
- Azure Monitor + Application Insights for telemetry.

## Design patterns guidance
- Factory for object creation where construction rules are complex.
- Strategy for business rule variants.
- Adapter for external integrations.
- Repository for persistence abstraction.
- Circuit breaker and retry for transient faults.

## Anti-patterns to avoid
- Business logic inside controllers.
- Static shared mutable state.
- Tight coupling to framework APIs in domain layer.
- God classes and duplicated validation logic.
- Shared database across services without explicit ownership boundaries.
