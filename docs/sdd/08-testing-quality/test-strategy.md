# Test Strategy

## Test pyramid
- Unit tests for domain and application logic.
- Integration tests for persistence and adapters.
- Contract tests for API compatibility.
- End-to-end tests for key user journeys.

## Reliability testing
- Load tests for peak usage scenarios.
- Resilience tests for downstream failures.

## Required coverage
- Critical paths require high unit and integration confidence.
- Mutation testing can be used in critical modules.

## Quality criteria
- No critical vulnerabilities open.
- No flaky critical tests.
- Regression suite green before release.
