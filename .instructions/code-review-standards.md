# Code Review Standards

**Purpose**: Ensure code quality, maintainability, and architectural alignment across all phases.

---

## General Principles
- SOLID principles enforced
- Clean code: meaningful names, small functions, clear comments
- Layered architecture: no cross-layer dependencies
- No dead code, commented-out blocks, or unused imports
- All code peer-reviewed before merge

---

## Checklist
- [ ] Follows SOLID (Single Responsibility, Open/Closed, etc.)
- [ ] Clear, descriptive naming (classes, methods, variables)
- [ ] Functions < 40 lines, single purpose
- [ ] No business logic in controllers (service layer only)
- [ ] Proper exception handling (no silent failures)
- [ ] Logging uses SLF4J/OpenTelemetry, not System.out
- [ ] Test coverage meets targets (see testing-strategy)
- [ ] No code duplication (DRY)
- [ ] All dependencies justified and up-to-date
- [ ] No static mutable state (thread safety)
- [ ] All public APIs documented (JavaDoc, OpenAPI)
- [ ] No secrets or credentials in code

---

## Architecture Review
- [ ] Hexagonal/clean architecture boundaries respected
- [ ] DTOs used for API boundaries
- [ ] No direct DB access outside repository layer
- [ ] Dependency injection used everywhere
- [ ] OpenTelemetry instrumentation present (tracing, metrics)
- [ ] Performance: no N+1 queries, no blocking calls in async code

---

## Anti-Patterns to Avoid
- God classes (too many responsibilities)
- Utility classes with only static methods
- Circular dependencies
- Leaky abstractions
- Copy-paste code
- Magic numbers/strings
- Overuse of inheritance (prefer composition)

---

## Copilot Prompt (Ready to Use)

```
I am reviewing a PR for a Java microservices modernization project.
Generate a code review checklist for:
- SOLID, clean code, layering
- Exception handling, logging
- Test coverage, documentation
- OpenTelemetry instrumentation
- Common anti-patterns
Include validation steps and code examples.
```
