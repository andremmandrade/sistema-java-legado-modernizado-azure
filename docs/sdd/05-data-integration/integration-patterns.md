# Data and Integration Patterns

## Data access
- Use repository interfaces in domain/application boundaries.
- Keep SQL and ORM mappings in infrastructure layer.
- Enforce transaction boundaries in application services.

## Integration patterns
- Sync request/response for CRUD.
- Async events for non-critical side effects when needed.
- Idempotency required for retried commands.
- Prefer event-driven integration for cross-service business workflows.
- Use outbox pattern for reliable event publication.

## Resilience patterns
- Retry with backoff for transient failures.
- Timeout per downstream dependency.
- Circuit breaker for unstable dependencies.

## Data quality and consistency
- Validation in API boundary and domain rules in core.
- Explicit handling of unique constraints and conflict responses.
- Define ownership per aggregate and avoid distributed transactions when possible.
