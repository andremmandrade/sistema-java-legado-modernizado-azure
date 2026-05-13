# Reliability Model

## SLOs
- Availability SLO: 99.9% monthly.
- Latency SLO: p95 threshold defined per endpoint class.
- Error budget policy documented per quarter.

## Failure mode strategy
- Define top failure scenarios and fallback behavior.
- Prefer fail fast on invalid requests.
- Use graceful degradation for non-critical dependencies.

## Runtime controls
- Liveness, readiness, startup probes.
- Autoscaling thresholds and cooldown settings.
- Safe rollout strategy: blue/green or canary.

## Incident readiness
- On-call roles and escalation path.
- Runbooks for top incident categories.
- Post-incident review template mandatory.
