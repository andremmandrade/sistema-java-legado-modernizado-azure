# Observability Model

## Telemetry pillars
- Logs: structured logs with correlation id.
- Metrics: golden signals and business metrics.
- Traces: distributed tracing across service boundaries.

## Minimum dashboards
- API availability and error rate.
- Latency p50/p95/p99 by endpoint.
- Throughput and saturation metrics.

## Alerts
- SLO burn rate alerts.
- High error rate alert.
- Dependency failure alert.

## Operability checks
- Every endpoint mapped to logs, metrics, traces.
- Runbook link attached to each critical alert.
