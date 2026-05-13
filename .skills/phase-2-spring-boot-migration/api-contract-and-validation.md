# Skill: API Contract & Validation

**Purpose**: Define and enforce API contracts using OpenAPI and input validation.

---

## Steps
1. Annotate controllers with `@RestController`, `@RequestMapping`
2. Use DTOs for request/response bodies
3. Add validation annotations (`@Valid`, `@NotNull`, etc.)
4. Generate OpenAPI spec with springdoc-openapi
5. Validate API with Swagger UI and contract tests

---

## Validation
- All endpoints documented in OpenAPI
- Input validation enforced on all requests
- Contract tests pass for all endpoints

---

## Copilot Prompt
```
Add OpenAPI documentation and input validation to this Spring Boot controller:
- Use DTOs
- Add validation annotations
- Generate OpenAPI spec
- Validate with Swagger UI
```
