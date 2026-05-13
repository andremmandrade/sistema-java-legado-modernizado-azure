# Modernization Opportunities and Improvement Plan

## Candidate service boundaries (microservices)
1. customer-service
2. supplier-service
3. employee-service
4. product-service
5. bff-service (optional but recommended for frontend aggregation)

## Frontend opportunity
- Build SPA frontend for operational workflows.
- Use BFF/gateway to compose data and reduce frontend coupling to internal APIs.
- Prioritize functional parity for top user journeys before expanding scope.

## Improvement backlog by horizon

### Quick wins (0-2 weeks)
1. Security containment:
   - Remove plaintext secret files from active runtime path.
   - Implement secure config loading strategy.
2. Stability baseline:
   - Add pooled datasource and connection management.
   - Standardize exception handling.
3. Operability bootstrap:
   - Introduce structured logging with trace id.
4. Delivery bootstrap:
   - Move build to Maven and pin Java LTS baseline.

### Mid-term (30-60 days)
1. Service extraction by domain with contract-first APIs.
2. Repository and service layers aligned to SOLID and clean architecture.
3. Test strategy implementation (unit, integration, contract).
4. Security and identity baseline (OIDC, RBAC, least privilege).

### 90-day objective
1. Core microservices deployed in Azure Container Apps.
2. Frontend deployed in Azure Static Web Apps.
3. BFF in place for orchestration where needed.
4. Full CI/CD with quality gates, SAST, dependency scan, and staged rollout.
5. SLO-driven operations with dashboards and runbooks.

## Suggested KPIs for modernization progress
- Lead time for change.
- Change failure rate.
- MTTR.
- API p95 latency and error rate.
- Critical flow success rate in frontend e2e tests.

## Suggested next implementation step
- Start with customer-service and one frontend journey end-to-end as reference architecture.
