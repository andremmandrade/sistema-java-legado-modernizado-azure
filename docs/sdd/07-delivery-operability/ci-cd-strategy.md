# CI/CD Strategy

## Pipeline stages
1. Build and unit tests.
2. Static analysis and security scans.
3. Package artifact and container image.
4. Integration tests.
5. Deploy to non-production.
6. Smoke tests.
7. Controlled production deployment.

## Pipeline model
- One pipeline per microservice and one pipeline for frontend.
- Shared templates for quality gates and security controls.
- Contract compatibility checks between frontend, BFF, and domain services.

## Quality gates
- Build must pass.
- Unit tests must pass.
- Security thresholds must pass.
- Contract tests must pass.

## Release strategy
- Trunk-based development with short-lived branches.
- Feature flags for risky changes.
- Progressive rollout and rollback plan mandatory.
- Independent service deploys with versioned contracts.
