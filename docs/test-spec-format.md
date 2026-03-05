# Test Spec Format

Test specifications use structured markdown tables — one file per test class. The format differs slightly between unit tests and integration tests.

## File location

```
<project>/src/test/resources/test-specs/
├── FeedbackIntegrationTest.md     # integration test spec
├── JwtTokenProviderTest.md        # unit test spec
└── ...
```

Each spec file is named after the corresponding test class and committed to the repo alongside the tests.

---

## Unit Test Specs

One file per test class, one H2 section per method under test.

### Header

```markdown
# <TestClassName> Spec

Source: `com.saasplatform.<package>.<ClassName>`
Test: `com.saasplatform.<package>.<TestClassName>`
```

### Methods not tested

An optional section documenting methods that are intentionally skipped, with rationale:

```markdown
## Methods not tested (and why)

| Method | Reason |
|---|---|
| `getById()` | Pass-through to repository. No branching logic. |
| `delete()` | One-liner: `existsById` check + `deleteById`. |
```

### Method sections

One H2 section per method under test:

```markdown
## methodName(args)

Source ref: `ClassName.java:50-75`

| ID | Scenario | Assertion | Risk if broken |
|----|----------|-----------|----------------|
| C1 | Normal create, no status | Saved entity has status='OPEN' | Default status missing, downstream filtering breaks |
| C2 | tenantId from context | Entity saved with correct tenantId | Data saved to wrong tenant |
```

### ID conventions

- Use a short prefix tied to the method: `V` for validation, `C` for create, `D` for toDto, `P` for password, `S` for search, etc.
- Number sequentially within each method section: `V1`, `V2`, `V3`, ...
- IDs are stable — if a test is removed, don't renumber. If a test is added, use the next available number.

---

## Integration Test Specs

One file per test class, one H2 section per scenario/flow (not per method).

### Header

```markdown
# <TestClassName> Spec

App: `<product-name>`
Test: `com.example.<package>.<TestClassName>`
```

### Scenario sections

One H2 section per logical flow being tested:

```markdown
## Authentication

| ID | Scenario | Assertion | Risk if broken |
|----|----------|-----------|----------------|
| AUTH-1 | POST /api/auth/register with email+password | 200 with token, refreshToken, userId, tenantId | Registration broken — no users can onboard |
| AUTH-2 | POST /api/auth/login with valid credentials | 200 with fresh token set | Users cannot log in after registration |
```

### ID conventions

ID prefixes use flow-oriented labels:

| Prefix | Domain |
|--------|--------|
| `AUTH` | Authentication (register, login, refresh) |
| `FB` | Feedback CRUD operations |
| `TI` | Tenant isolation enforcement |
| `SEC` | Security (unauthenticated access, authorization) |
| `OPS` | Operational endpoints (health, metrics, info) |

Extend with project-specific prefixes as needed.

---

## Column definitions

| Column | Purpose | Example |
|--------|---------|---------|
| **ID** | Stable identifier (prefix + number). Survives test restructuring. | `V1`, `AUTH-3`, `TI-1` |
| **Scenario** | The specific input, condition, or state being tested. Concrete enough to write a test from. | `POST /api/auth/register with email+password` |
| **Assertion** | What the test checks — the expected outcome. | `200 with token, refreshToken, userId, tenantId` |
| **Risk if broken** | Real-world consequence if this behavior is wrong. Must be a plausible business or technical impact, not a restatement of the assertion. | `Tenant data leaks — users see other tenants' feedback` |

The **Risk if broken** column is the key field. It forces articulation of why each test exists. If you can't fill it in with a plausible consequence, the test probably isn't worth writing.

## Mapping to test code

Each spec row maps to a `@Test` method. The spec ID should be traceable from the test's `@DisplayName`:

| Spec row | Test method |
|----------|-------------|
| `AUTH-1 \| POST /api/auth/register ...` | `@DisplayName("Register returns tokens") void shouldRegisterAndGetTokens()` |
| `TI-1 \| Register userA+userB ...` | `@DisplayName("Tenant isolation enforced") void shouldEnforceTenantIsolation()` |

The mapping doesn't need to be mechanical (no need to embed "AUTH-1" in the display name). The connection should be obvious from the scenario description.

## Verification checklist

When writing or modifying tests:

- [ ] Every spec row has a corresponding test method
- [ ] Every test method traces back to a spec row
- [ ] Every spec row has a non-trivial "Risk if broken" entry
- [ ] If a test file was rewritten, diff the spec IDs against the old and new test `@DisplayName` values
- [ ] No test is redundant with another test (same bug caught twice = one test is wasted)
