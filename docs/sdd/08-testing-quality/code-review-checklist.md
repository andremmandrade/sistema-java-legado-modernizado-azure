# Code Review Checklist

## SOLID and clean code
- Single responsibility respected.
- Dependencies inverted via interfaces/ports.
- Low coupling and high cohesion.
- Naming is explicit and intention revealing.

## Reliability and scalability
- Failure handling is explicit.
- Timeouts, retries, and idempotency are justified.
- Expensive operations and N+1 risks are addressed.

## Security
- No secrets in code.
- Inputs validated and sanitized.
- Database access uses parameterized queries.

## Operability
- Logs, metrics, and traces included.
- Feature flags and rollout impact reviewed.

## Testing
- Tests cover happy path and failure path.
- Edge cases and contract behavior are validated.
