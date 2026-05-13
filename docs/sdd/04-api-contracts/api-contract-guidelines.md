# API Contract Guidelines

## Standards
- OpenAPI 3.0 as source of truth.
- Contract-first for new endpoints.
- Semantic versioning for API changes.
- Separate public contracts (frontend/BFF) from internal service contracts.

## Naming and resources
- Use plural resource names.
- Use nouns for routes and verbs for actions only when needed.
- Keep route depth minimal.

## Response and error model
- Standard response envelope optional by domain decision.
- Standardized error payload required with:
  - code
  - message
  - traceId
  - details

## Compatibility rules
- No breaking changes without a version bump.
- Deprecation window documented before removal.
- Frontend backward compatibility policy must be documented per release.

## Definition of done for APIs
- OpenAPI spec updated.
- Examples and error cases documented.
- Contract tests passing.
- Consumer-driven contract tests passing for frontend and BFF integrations.
