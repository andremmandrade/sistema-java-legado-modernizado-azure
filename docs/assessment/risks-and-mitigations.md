# Risks and Mitigations

## R1. SQL injection and unsafe query execution
- Severity: Critical
- Likelihood: High
- Evidence: dynamic SQL in DAO modules
- Mitigation:
  1. Replace Statement with PreparedStatement.
  2. Add centralized input validation and allowlists.
  3. Add security tests for malicious payloads.

## R2. Secrets exposure and environment drift
- Severity: Critical
- Likelihood: High
- Evidence: ip.txt, usr.txt, pass.txt and mutable static connection fields
- Mitigation:
  1. Remove file-based secrets from runtime.
  2. Use Key Vault + Managed Identity.
  3. Add secret scanning in CI.

## R3. Runtime instability from connection lifecycle issues
- Severity: High
- Likelihood: Medium/High
- Evidence: executeQuery returns ResultSet without proper close discipline
- Mitigation:
  1. Introduce pooled datasource and try-with-resources patterns.
  2. Add load and soak testing.
  3. Add connection failure telemetry and alerting.

## R4. Migration complexity due to tight coupling and static state
- Severity: High
- Likelihood: High
- Evidence: static arrays/lists across control and model classes
- Mitigation:
  1. Define bounded contexts and service ownership.
  2. Extract domain services and remove global state.
  3. Roll out with strangler pattern by domain.

## R5. Regression risk due to no tests
- Severity: High
- Likelihood: High
- Evidence: no test files found
- Mitigation:
  1. Build baseline integration tests for legacy behavior.
  2. Introduce contract tests for new APIs.
  3. Add e2e tests for critical journeys.

## R6. Operational blind spots
- Severity: High
- Likelihood: Medium
- Evidence: no structured observability stack
- Mitigation:
  1. Add logs, metrics, traces with correlation id.
  2. Define SLOs and error budgets.
  3. Implement alerting and runbooks before go-live.
