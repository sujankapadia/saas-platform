# Test Plan

## Strategy

- **Integration tests**: `@SpringBootTest(RANDOM_PORT)` + Testcontainers (PostgreSQL 17). Full request lifecycle through real HTTP calls. One test class per product app.
- **Unit tests**: Mockito-based for starter business logic (services, token providers, filters). One test class per source class.
- **Spec-first discipline**: Every test file has a corresponding spec at `<project>/src/test/resources/test-specs/<TestClassName>.md`. Claude Code hooks enforce spec-before-code ordering. See `docs/test-spec-format.md` for the format.

## Test Matrix

### products/feedback-app

| Test Class | Type | Tests | Spec | Notes |
|------------|------|-------|------|-------|
| `FeedbackIntegrationTest` | Integration | 8 | [spec](products/feedback-app/src/test/resources/test-specs/FeedbackIntegrationTest.md) | Auth, CRUD, tenant isolation, security, health |

### starters/saas-starter-auth

| Test Class | Type | Tests | Spec | Notes |
|------------|------|-------|------|-------|
| — | — | — | — | No unit tests yet. Priority: `JwtTokenProvider`, `AuthService` |

### starters/saas-starter-tenancy

| Test Class | Type | Tests | Spec | Notes |
|------------|------|-------|------|-------|
| — | — | — | — | No unit tests yet. Priority: `TenantFilter`, `TenantEntityListener` |

### starters/saas-starter-observability

| Test Class | Type | Tests | Spec | Notes |
|------------|------|-------|------|-------|
| — | — | — | — | No unit tests yet. Priority: `RequestContextFilter` |

### starters/saas-starter-billing, email, admin

Skeleton starters — no testable logic yet.

## Known Issues / Bugs

| # | Summary | Repro | Status | Resolution |
|---|---------|-------|--------|------------|
| — | No known issues | — | — | — |

## Conventions

- **Unique emails**: Each test method uses a distinct email to avoid cross-test collisions (e.g., `register@test.com`, `login@test.com`).
- **Profile**: All tests use `@ActiveProfiles("test")` and `application-test.yml`.
- **Testcontainers**: `@Container @ServiceConnection` for auto-wired datasource.
- **Naming**: Test classes end in `Test` (not `Tests` or `IT`). Methods use `should...` prefix.
- **No `@DirtiesContext`**: Each test manages its own state via unique emails/tenants. Shared context is the default for speed.
