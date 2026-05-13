# Vision and Scope

## Problem statement
Legacy desktop architecture limits scalability, observability, secure operations, and delivery speed.

## Modernization objectives
- Move from desktop monolith patterns to microservices architecture with clear bounded contexts.
- Expose core capabilities through versioned REST APIs.
- Build a modern web frontend for operational users.
- Run compute on managed Azure services with operational guardrails.
- Keep migration incremental to reduce risk.

## Business outcomes
- Faster feature delivery with predictable lead time.
- Better reliability and incident response.
- Security posture uplift.
- Better capacity handling for demand peaks.

## In scope
- Microservices for core domains: clients, suppliers, employees, products.
- Frontend web application consuming BFF/public APIs.
- Application modernization and deployment model.
- CI/CD, observability, and reliability controls.

## Out of scope
- Database migration strategy details (handled by another workstream).
- Full redesign of institutional portal branding.

## Success metrics
- API availability target >= 99.9% per critical service.
- p95 latency under agreed threshold per endpoint class.
- Frontend Core Web Vitals and accessibility targets agreed before release.
- Change failure rate under 15%.
- Mean time to recovery under 60 minutes.
