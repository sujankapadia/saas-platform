# SaaS Platform

Multi-tenant SaaS platform: shared starters published to mavenLocal, consumed by product apps.

## Tech Stack

Java 25 (Temurin), Gradle 9.3.1, Spring Boot 4.0.3, PostgreSQL 17, JJWT 0.12.6.

## Build Commands

```bash
# Platform starters
cd /Users/skapadia/dev/personal/saas
./gradlew build
./gradlew publishToMavenLocal

# Feedback app (requires Postgres via docker-compose)
cd products/feedback-app
docker-compose up -d
./gradlew build
```

## Project Structure

```
starters/
  saas-starter-tenancy/     # TenantContext, TenantFilter, BaseTenantEntity
  saas-starter-auth/        # JWT auth, SecurityConfig, AuthController
  saas-starter-observability/ # Request logging, structured JSON logging
  saas-starter-billing/     # Skeleton
  saas-starter-email/       # Skeleton
  saas-starter-admin/       # Skeleton
products/
  feedback-app/             # Exemplar product (separate Gradle project)
```

## Writing Tests

**CRITICAL: Spec-first testing is mandatory.** Do NOT write or modify any `@Test` method until the corresponding spec file has been updated first. Before touching any test code, STOP and follow this sequence:

1. **Open (or create) the spec file** — `<project>/src/test/resources/test-specs/<TestClassName>.md`. If it doesn't exist, create it using the format in `docs/test-spec-format.md`.
2. **Add or update spec rows** for the behavior you're about to test. Each row has: ID, Scenario, Assertion, and "Risk if broken" (the real-world consequence). If you can't articulate a plausible risk, the test isn't worth writing.
3. **Only then write the test code** — each spec row maps to a `@Test` method. The spec ID should be traceable from the test's `@DisplayName`.
4. **On test changes** — check the spec first. If rewriting a test file, diff spec IDs against old and new tests to verify nothing was dropped.
5. **On source changes** — update the spec for new/changed behavior, then update tests to match.

This order is non-negotiable: spec first, then tests. Writing tests and backfilling the spec afterward defeats the purpose — the spec exists to *guide* what tests to write, not to document tests already written.

**Focus on high-risk logic, not trivial code.** Prioritize: entity mapping, default values, security checks, business calculations, null-safety in DTO conversions. Avoid: testing framework behavior, testing Java stdlib, redundant tests that catch the same bug as another test.

See `docs/test-spec-format.md` for the spec format definition.
