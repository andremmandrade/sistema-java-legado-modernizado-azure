# Migration Backlog

## Epic 1: Foundation and migration safety
- WI-001 Replace dynamic SQL with parameterized queries.
- WI-002 Remove file-based credentials and use Key Vault.
- WI-003 Add connection pooling and timeout settings.

## Epic 2: Build domain microservices
- WI-101 Define service boundaries and ownership per domain.
- WI-102 Define OpenAPI contracts for each domain service.
- WI-103 Implement client-service with clean architecture.
- WI-104 Implement supplier-service with clean architecture.
- WI-105 Implement employee-service with clean architecture.
- WI-106 Implement product-service with clean architecture.

## Epic 3: Frontend and BFF
- WI-201 Define frontend architecture and component boundaries.
- WI-202 Implement frontend core flows for prioritized journeys.
- WI-203 Implement BFF or gateway composition layer.
- WI-204 Implement auth flow and role-based navigation.

## Epic 4: Reliability and scalability baseline
- WI-301 Add health probes, telemetry, and SLO dashboards.
- WI-302 Define autoscaling rules and load test scenarios.
- WI-303 Implement resilience patterns for dependencies.

## Epic 5: Delivery and operations
- WI-401 Build CI/CD pipelines with quality gates for services and frontend.
- WI-402 Implement staged rollout and rollback playbook.
- WI-403 Finalize runbooks and incident process.

## Work item template
- Goal
- Requirements linked
- ADR linked
- Design notes
- Test cases
- Acceptance criteria
- Operational impact
