# 1. Store user role as an enum column

- Date: 2026-11-28
- Status: Accepted
- Related: #39

## Context

- The system has 2 roles in Phase 1: USER and ADMIN.
- Each user has 1 role.
- There is no requirement for permission (e.g. a role that can do A but not B).
- A seller role is not in scope for Phase 1.

## Options considered

1. **Enum column on `users`** (`role VARCHAR(10)`, mapped with `@Enumerated(EnumType.STRING)`): no joins and simple queries, but a user can only hold one role.
2. **`roles` + `user_roles` join tables (RBAC)**: supports multiple roles per user and fine-grained permissions, but adds two tables, a join on every role lookup, and more mapping code.

## Decision

We will use an enum column for roles right now.
This follows YAGNI: Phase 1 has two fixed roles and no multi-role users, so join tables would add complexity we do not need yet.
The column is mapped with `@Enumerated(EnumType.STRING)`. ORDINAL would store indexes, so reordering the enum would silently map existing rows to the wrong role.

## Consequences

### Positive

- Simple to implement
- Roles are a Java enum, so a typo fails at compile time instead of at runtime.

### Negative

- A user cannot have multiple roles.
- Adding a new role requires code change.
- The current column is `VARCHAR(10)`, so a longer role such as `SUPER_ADMIN` (11 chars) needs a migration to widen it
- The database has no CHECK constraint, so a raw SQL insert such as `'HACKER'` succeeds, and Hibernate fails when it reads a value with no matching enum.

Follow-up: #58

### Migration path if requirements change

1. **Expand**: Add `roles` and `user_roles` tables, use migration to copy current `users.role` data and keep old column
2. **Migrate**: Change the code and read from new tables
3. **Contract**: Confirm no code references the old column then it is safe to drop by using another migration file
