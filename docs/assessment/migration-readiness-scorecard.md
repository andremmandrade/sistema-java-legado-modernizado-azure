# Migration Readiness Scorecard

Scale:
- 0 = not present
- 1 = very weak
- 2 = partial
- 3 = acceptable baseline
- 4 = strong
- 5 = mature

| Dimension | Score | Notes |
|---|---:|---|
| Architecture modularity | 1 | Tight coupling between UI, state, and persistence |
| Security posture | 0 | Dynamic SQL and plaintext file-based secrets |
| Reliability controls | 1 | No pooling, weak error handling, connection lifecycle issues |
| Scalability readiness | 1 | Desktop-centric flow and static mutable state |
| Observability | 1 | No structured logs, metrics, traces, or health probes |
| Testability and quality | 1 | No automated tests and high coupling |
| Delivery automation | 1 | Ant/IDE-centric build, no CI/CD |
| Operability | 1 | No runbooks, alerts, SLO practice, or incident tooling |
| Cloud readiness | 1 | No containerization, no environment abstraction |
| Data integration maturity | 1 | JDBC direct calls without robust abstraction |

## Overall readiness
- Composite score: 0.9 / 5
- Interpretation: high modernization potential, but direct production migration without refactor would be high risk.

## Readiness target before first production cutover
- Minimum target: 3.0 / 5 across all core dimensions.
- Mandatory gates:
  - Security >= 3
  - Reliability >= 3
  - Delivery automation >= 3
  - Testability >= 3
