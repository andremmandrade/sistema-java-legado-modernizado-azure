# Skill: Service Layer Pattern

**Purpose**: Implement a clean service layer to encapsulate business logic, separating it from controllers and repositories.

---

## Steps
1. Create service classes annotated with `@Service`
2. Move business logic from controllers to services
3. Inject repositories into services via constructor injection
4. Keep controllers thin (request/response mapping only)
5. Write unit tests for service methods

---

## Validation
- No business logic in controllers
- Service methods are unit tested
- Services use dependency injection

---

## Copilot Prompt
```
Refactor this controller to use a service layer:
- Move business logic to @Service class
- Inject repository into service
- Keep controller thin
- Add unit tests for service
```
