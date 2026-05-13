# Skill: JPA Entity Mapping

**Purpose**: Migrate legacy model classes to JPA entities for Spring Data.

---

## Steps
1. Annotate model classes with `@Entity`, `@Table`, `@Id`, etc.
2. Use field-level access (private fields, getters/setters)
3. Map relationships (`@OneToMany`, `@ManyToOne`, etc.)
4. Add validation annotations (`@NotNull`, `@Size`, etc.)
5. Remove legacy JDBC code from models
6. Write repository interfaces extending `JpaRepository`

---

## Validation
- All entities have primary keys
- Relationships mapped and tested
- No business logic in entities

---

## Copilot Prompt
```
Refactor this legacy model to a JPA entity:
- Add @Entity, @Id, @Table
- Map relationships
- Add validation annotations
- Remove JDBC code
- Create JpaRepository interface
```
