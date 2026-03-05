# Implementation Plan — SaaS Platform (`saas-platform` repo)

## Overview

Scaffold the `saas-platform` shared infrastructure monorepo with the foundational
Spring Boot starters, Gradle multi-project build, and enough working code to prove
the architecture. This is Phase 1 — later phases add billing, email, frontend
components, Terraform modules, and the product scaffolding tool.

## Versions

- Java 21 (installed; upgrade to 25 later)
- Spring Boot 4.0.3
- Gradle 9.3.1 (installed)
- Node 23 / npm 11 (for frontend, later phases)

---

## Phase 1: Foundation (this session)

### Step 1 — Repo & Gradle Setup

Create the `saas-platform` repo structure with a Gradle multi-project build.

Files to create:
- `settings.gradle` — root settings, includes all starter subprojects
- `build.gradle` — root build with shared config (Java version, Spring Boot BOM, common dependencies, publishing to GitHub Packages)
- `gradle.properties` — group ID, version
- `.gitignore`

Gradle subprojects to declare:
- `:starters:saas-starter-tenancy`
- `:starters:saas-starter-auth`
- `:starters:saas-starter-observability`
- `:starters:saas-starter-billing` (skeleton only)
- `:starters:saas-starter-email` (skeleton only)
- `:starters:saas-starter-admin` (skeleton only)

Each subproject gets its own `build.gradle` declaring its specific dependencies.

### Step 2 — `saas-starter-tenancy`

The most foundational starter. Everything else depends on tenant context.

Package: `com.saasplatform.starter.tenancy`

Classes to create:
- `TenantContext` — holds current tenant ID (ThreadLocal-based, cleared after each request)
- `TenantFilter` — servlet filter that extracts tenant ID from JWT claims or request header (`X-Tenant-ID`) and sets TenantContext
- `TenantAware` — interface with `getTenantId()` / `setTenantId()` for entities
- `BaseTenantEntity` — JPA `@MappedSuperclass` with `id`, `tenantId`, `createdAt`, `updatedAt` fields
- `TenantInterceptor` — Hibernate interceptor or JPA callback that auto-sets `tenantId` on insert and adds `tenant_id` filter on queries
- `TenancyProperties` — `@ConfigurationProperties` for `saas.tenancy.*` (header name, default tenant for dev, etc.)
- `TenancyAutoConfiguration` — `@AutoConfiguration` that registers the filter, interceptor, and properties

Resources:
- `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` — registers the auto-config class

Tests:
- `TenantContextTest` — verify set/get/clear lifecycle
- `TenantFilterTest` — verify tenant extraction from headers
- `BaseTenantEntityTest` — verify auto-population of tenantId

### Step 3 — `saas-starter-auth`

JWT-based authentication with Spring Security. Depends on `saas-starter-tenancy`.

Package: `com.saasplatform.starter.auth`

Classes to create:
- `SaasUser` — JPA entity: id, email, passwordHash, tenantId, roles, enabled, createdAt
- `SaasUserRepository` — Spring Data JPA repository (tenant-scoped)
- `JwtTokenProvider` — generate and validate JWT tokens (using `java.security` / jjwt library), tokens include tenantId + userId + roles in claims
- `JwtAuthenticationFilter` — `OncePerRequestFilter` that reads Bearer token, validates, sets SecurityContext and TenantContext
- `AuthController` — REST endpoints: `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/refresh`
- `AuthService` — business logic for registration, login, token refresh
- `SecurityConfig` — `@Configuration` for Spring Security filter chain (stateless, JWT, CORS, CSRF disabled for API)
- `AuthProperties` — `@ConfigurationProperties` for `saas.auth.*` (JWT secret, expiration, issuer, etc.)
- `AuthAutoConfiguration` — registers everything, conditional on `saas.auth.provider=local`

Resources:
- Auto-config imports file

Tests:
- `JwtTokenProviderTest` — token generation/validation/expiration
- `AuthControllerTest` — `@WebMvcTest` for register/login endpoints
- `SecurityConfigTest` — verify protected endpoints require auth, public endpoints don't

### Step 4 — `saas-starter-observability`

Structured logging with tenant context, health checks, metrics foundation.

Package: `com.saasplatform.starter.observability`

Classes/files to create:
- `RequestContextFilter` — filter that generates a unique `requestId` (UUID) and adds `requestId` + `tenantId` to MDC for every log line
- `ObservabilityProperties` — `@ConfigurationProperties` for `saas.observability.*` (Sentry DSN, log level overrides, etc.)
- `ObservabilityAutoConfiguration` — registers the filter, configures defaults
- `logback-spring.xml` — included in the starter, configures JSON structured logging with MDC fields (tenantId, requestId, userId)

Resources:
- Auto-config imports file

Tests:
- `RequestContextFilterTest` — verify MDC population and cleanup

### Step 5 — Skeleton Starters (billing, email, admin)

For each: just the module structure so Gradle builds cleanly and they're ready for implementation in Phase 2.

Each gets:
- `build.gradle` with appropriate dependencies declared
- `*AutoConfiguration.java` — empty auto-config class
- `*Properties.java` — config properties class with placeholder properties
- Auto-config imports file

### Step 6 — Verify the Build

- `gradle build` compiles all starters
- `gradle test` runs all tests
- `gradle publishToMavenLocal` publishes all starters to local Maven for testing

### Step 7 — Git Init & Initial Commit

- `git init`
- Initial commit with all Phase 1 code

---

## Future Phases (not this session)

### Phase 2: Feedback App Frontend
- Vite + React + TypeScript frontend for the feedback-app
- Auth flows (register, login, token refresh) against the existing API
- Feedback CRUD UI exercising tenant-scoped endpoints
- Validates end-to-end: CORS, JWT lifecycle, API response shapes, tenant isolation from a real client
- E2E tests (Playwright): register, login, CRUD, tenant isolation, token refresh, route guards
- Extract shared components into `saas-ui` afterward once the right abstractions are clear

### Phase 3: Shared Frontend Library (`saas-ui`)
- Extract proven components from feedback-app frontend into a shared library
- MUI theme system with per-product customization
- Shared components: auth forms, layout shell, data tables
- TanStack Query hooks for auth APIs
- Published as npm package to GitHub Packages

### Phase 4: Billing, Email, Admin Starters
- Full Stripe integration in `saas-starter-billing`
- SES/SendGrid integration in `saas-starter-email`
- Admin endpoints and audit logging in `saas-starter-admin`

### Phase 5: Infrastructure
- Terraform modules (networking, ECS, RDS, CDN)
- GitHub Actions CI/CD for saas-platform (test + publish starters)
- GitHub Actions CI/CD template for product repos

### Phase 6: Scaffolding Tool & Sample Product
- `tools/new-product` script that generates a new product repo
- Sample product repo demonstrating all starters + saas-ui working together
- docker-compose for local development
