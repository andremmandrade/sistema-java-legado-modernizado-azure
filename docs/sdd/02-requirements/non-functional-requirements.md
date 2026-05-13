# Non-Functional Requirements

## Reliability
- NFR-REL-001: API availability >= 99.9% monthly.
- NFR-REL-002: Graceful degradation on downstream failures.
- NFR-REL-003: Health probes and startup/readiness checks mandatory.
- NFR-REL-004: Service-level SLOs and error budgets must be defined for each microservice.

## Scalability and performance
- NFR-SCAL-001: Horizontal scaling policy defined by CPU and request load.
- NFR-SCAL-002: Endpoint p95 latency targets per endpoint type.
- NFR-SCAL-003: Load tests required before production release.
- NFR-SCAL-004: Frontend page load and interaction targets must be defined for critical journeys.

## Security
- NFR-SEC-001: No secrets in source code or local files.
- NFR-SEC-002: Use managed identity and Key Vault for secret access.
- NFR-SEC-003: Input validation, output encoding, and least privilege by default.
- NFR-SEC-004: Enforce OAuth2/OIDC and token propagation for frontend and APIs.

## Maintainability
- NFR-MNT-001: SOLID and clean code rules enforced by code review checklist.
- NFR-MNT-002: Static analysis and style checks in CI.
- NFR-MNT-003: Test coverage minimum threshold defined and enforced.

## Operability
- NFR-OPS-001: Structured logs with correlation id.
- NFR-OPS-002: Distributed tracing enabled.
- NFR-OPS-003: SLOs, alerts, and runbooks documented.
- NFR-OPS-004: End-to-end traceability from frontend request to downstream service required.

## Frontend quality
- NFR-FE-001: Accessibility baseline must follow WCAG 2.1 AA for critical screens.
- NFR-FE-002: Frontend test suite must include unit, integration, and e2e coverage for key journeys.
