# SDD for Migration

This directory defines the spec-driven process used to migrate and modernize the legacy Java system.

## Architecture directive
- Target architecture is microservices-first for business domains.
- Frontend web is part of scope, consuming APIs through BFF or API gateway.
- Keep migration incremental, with coexistence between legacy and modernized components.

## Process order
1. 01-vision
2. 02-requirements
3. 03-architecture
4. 04-api-contracts
5. 05-data-integration
6. 06-reliability-security
7. 07-delivery-operability
8. 08-testing-quality
9. 09-adr
10. 10-work-items
11. 11-frontend-experience

## Definition of ready for implementation
Implementation can start only when:
- Functional and non-functional requirements are approved.
- API contracts are versioned.
- Frontend contracts and BFF boundaries are defined.
- Architecture decisions are recorded as ADRs.
- Reliability and security controls are specified.
- Test strategy and quality gates are explicit.

## Traceability
Every work item must map to:
- One or more requirements.
- One architecture decision (ADR id).
- One or more test cases.
- One measurable reliability or scalability goal.
