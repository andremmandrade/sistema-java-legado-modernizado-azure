# Skill: Spring Data Repository Pattern

**Purpose**: Replace legacy DAO classes with Spring Data JPA repositories.

---

## Steps
1. Create interfaces extending `JpaRepository<Entity, ID>`
2. Remove manual CRUD methods from DAOs
3. Use method naming conventions for queries (findBy, existsBy, etc.)
4. Inject repositories into services via constructor injection
5. Add custom queries with `@Query` if needed

---

## Validation
- All DAOs replaced by repositories
- No manual SQL in service layer
- Tests pass for all CRUD operations

---

## Copilot Prompt
```
Refactor this DAO to a Spring Data JPA repository:
- Create interface extending JpaRepository
- Remove manual CRUD methods
- Use method naming conventions
- Inject repository into service
```
