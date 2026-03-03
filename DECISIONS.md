# SaaS Platform — Architecture Decisions & Brainstorm

## Vision

Build a reusable SaaS platform/monorepo such that ~80% of the infrastructure is shared across multiple SaaS products, and the ~20% that's product-specific can be easily customized. The goal is a "SaaS factory" — scaffold a new product quickly and focus effort on domain-specific business logic and UI.

---

## Team & Scale

- **Team**: Primarily one developer (Samir), with a sales person who assists with QA. May add one more developer if revenue supports it.
- **Initial products**: 2–5 SaaS products.
- **All products are B2B SaaS** with multi-tenant architecture.

---

## Tech Stack

| Layer | Choice | Notes |
|---|---|---|
| **Backend** | Java 25 (LTS) + Spring Boot | Spring Boot provides a rich ecosystem; custom starters for shared functionality |
| **Frontend** | React + Vite (SPA) | No Next.js for now — unnecessary complexity. May revisit for marketing/landing pages later |
| **UI Library** | MUI (Material UI) | Looks professional out of the box, good theming for per-product differentiation, MUI X for advanced components |
| **Data Fetching** | TanStack Query (React Query) | De facto standard for server state management in React |
| **Database** | PostgreSQL | Reliable, mature, excellent multi-tenancy support |
| **Billing** | Stripe | Billing model (seat-based, usage-based, flat-rate) can vary per product |
| **Build Tool** | Gradle | Multi-project build for the monorepo |
| **IaC** | Terraform | Reusable modules per product; more ecosystem support and transparency than CDK |
| **Hosting** | AWS | ECS Fargate (backend), RDS Postgres (database), S3 + CloudFront (frontend SPA) |

---

## Architecture Approach: Shared Libraries + Project Template

We evaluated four approaches:

1. **Template/scaffold** — generates a new project, no upstream sync
2. **Monorepo with shared packages** — shared libs, each SaaS is a separate app
3. **Plugin/module architecture** — core runtime with plugins
4. **Hybrid** — shared packages published to a registry, consumed by independent repos

**Decision**: **Hybrid** (option 4) — One monorepo for all shared infrastructure (starters, component library, Terraform modules, tooling). Each SaaS product gets its own separate repo and consumes the shared libraries as versioned dependencies.

### Why hybrid over everything-in-one-monorepo?
- Products are independent businesses — they should have independent repos, git histories, and deployment lifecycles.
- Avoids coupling between unrelated products (a bad merge in Product A shouldn't affect Product B).
- Cleaner for CI/CD — each product repo has its own pipeline.
- If a second developer joins, they can be given access to specific product repos without seeing everything.

### Why not template/scaffold (fork and forget)?
- No upstream sync — when you improve auth, existing projects don't benefit unless you manually backport.
- With the hybrid approach, upgrading a shared starter in a product is just bumping a dependency version.

### Package Registry
Shared starters need to be published somewhere that product repos can consume them:
- **Backend (Maven)**: GitHub Packages, AWS CodeArtifact, or a self-hosted Nexus/Artifactory
- **Frontend (npm)**: GitHub Packages (npm registry), or a private npm registry
- **Terraform modules**: Referenced via Git source URLs (e.g., `source = "git::https://github.com/...?ref=v1.0.0"`)

**Recommendation**: GitHub Packages — free for private packages, works for both Maven and npm, no extra infrastructure to manage.

### Maintenance Philosophy
- Each product **pins dependency versions** of shared starters (e.g., `saas-starter-auth:1.3.2`).
- Upgrades are opt-in, per product, when the developer chooses.
- Semver discipline: breaking changes = major version bump.
- This mirrors how the Spring ecosystem itself works.

---

## Multi-Tenancy

### Decision: Shared database, shared schema with tenant_id column

**Options evaluated:**

| Approach | Isolation | Migrations | Complexity | Cost |
|---|---|---|---|---|
| Shared schema + tenant_id | Application-enforced | Run once | Low | Low |
| Schema-per-tenant | Schema boundary | Run N times | Medium | Medium |
| Database-per-tenant | Full DB isolation | Per-DB | High | High |

**Rationale**: For 2–5 SaaS products in early stages, shared schema is the simplest and cheapest. Operational overhead of schema-per-tenant or DB-per-tenant isn't justified yet.

### Tenant Isolation Strategy (Defense in Depth)

We acknowledged concerns about row-level security (RLS) being fragile if tenant context is forgotten. The strategy is layered:

1. **Primary defense: Application-level filtering** — A Spring `TenantContext` (request-scoped) set by a servlet filter on every request. Base repository classes automatically add `WHERE tenant_id = ?` to all queries.
2. **Safety net: Postgres RLS** — Enabled as a backstop. If application code has a bug, the database still won't serve wrong-tenant data. RLS is the seatbelt, not the steering wheel.
3. **Testing: Tenant isolation tests** — Shared test utilities that specifically verify you cannot read Tenant B's data while authenticated as Tenant A.

### Future Option
If a specific product later needs stronger isolation (e.g., a healthcare customer requiring schema-per-tenant), the starter's abstraction should allow upgrading that one product without affecting others.

---

## Shared Backend Starters (Spring Boot Auto-Configuration)

Each starter auto-configures with sensible defaults and is overridable via `application.yml`.

| Starter | Responsibility |
|---|---|
| `saas-starter-auth` | Spring Security, JWT, OAuth2, magic links, multi-provider support (local or managed like Cognito/Auth0) |
| `saas-starter-billing` | Stripe integration, subscription lifecycle, webhook handling |
| `saas-starter-tenancy` | TenantContext, request-scoped tenant resolution, scoped repositories, RLS setup |
| `saas-starter-email` | Transactional email via SES/SendGrid, templating |
| `saas-starter-admin` | Admin endpoints, user management, audit logging |
| `saas-starter-observability` | Structured JSON logging (SLF4J + Logback + MDC with tenant_id/request_id), Micrometer metrics, OpenTelemetry tracing, Spring Boot Actuator health checks, Sentry error tracking, CloudWatch Alarms |

### Auth Provider — Deferred Per-Product Decision

The auth starter supports multiple providers via configuration:

```yaml
# Option A: Self-hosted (JWT, users in your DB)
saas:
  auth:
    provider: local

# Option B: Managed service
saas:
  auth:
    provider: cognito
    cognito:
      user-pool-id: us-east-1_xxx
```

Spring Security abstracts the authentication mechanism — application code works with `SecurityContext` and doesn't care how the principal was authenticated. Build the local/JWT path first, add managed provider adapters later.

---

## Shared Frontend Library (`saas-ui`)

- **Base**: MUI (Material UI) components + MUI X for advanced components (data grids, date pickers, charts)
- **Theming**: Each product defines its own MUI theme (colors, typography, spacing) for visual differentiation while sharing the same component library
- **Shared components**: Auth forms (login, signup, forgot password), billing/subscription management pages, layout shells (sidebar, top nav, content area), data tables, settings pages, admin panels
- **Data fetching**: TanStack Query wrappers for common API patterns

---

## Observability & Monitoring

Included as `saas-starter-observability` (see table above). Key design principles:

- **Tenant-aware by default**: Every log line, metric, and trace includes `tenant_id` and `request_id` via MDC
- **Auto-configured**: Adding the starter dependency is enough for sensible defaults
- **Business metrics**: Not just system metrics — track signups, API usage per tenant, billing events
- **Alerting**: CloudWatch Alarms for error rate spikes, RDS CPU, 5xx rates, etc.

---

## Infrastructure (Terraform)

### Reusable Terraform Modules

| Module | Resources |
|---|---|
| `ecs-service` | ECS Fargate cluster, task definition, service, ALB, security groups |
| `rds-postgres` | RDS PostgreSQL instance, subnet group, parameter group, security groups |
| `cdn-spa` | S3 bucket, CloudFront distribution, Origin Access Identity |
| `networking` | VPC, subnets (public/private), NAT gateway, route tables |

Each product's `infra/` directory uses these modules and passes product-specific variables (domain name, instance sizes, environment variables, etc.).

---

## Repo Structure

### Repo 1: `saas-platform` (shared infrastructure monorepo)

```
saas-platform/
├── starters/
│   ├── saas-starter-auth/
│   ├── saas-starter-billing/
│   ├── saas-starter-tenancy/
│   ├── saas-starter-email/
│   ├── saas-starter-admin/
│   └── saas-starter-observability/
├── saas-ui/                            # Shared MUI-based React component library (npm package)
├── terraform-modules/
│   ├── ecs-service/
│   ├── rds-postgres/
│   ├── cdn-spa/
│   └── networking/
├── tools/
│   └── new-product/                    # Scaffolding script that generates a new product repo
├── docs/
├── build.gradle                        # Root Gradle build (publishes starters)
└── settings.gradle                     # Multi-project Gradle configuration
```

### Repo N: Each product (separate repo per SaaS product)

```
product-a/                              # e.g., github.com/yourorg/product-a
├── backend/                            # Spring Boot app, depends on saas-starter-* via Maven
│   ├── src/
│   ├── build.gradle
│   └── Dockerfile
├── frontend/                           # Vite + React app, depends on @saas/ui via npm
│   ├── src/
│   ├── package.json
│   └── vite.config.ts
├── infra/                              # Terraform config referencing shared modules via Git
│   ├── main.tf
│   ├── variables.tf
│   └── terraform.tfvars
├── docker-compose.yml                  # Local dev environment (Postgres, etc.)
└── README.md
```

Each product repo is generated by the `tools/new-product` scaffolding script from `saas-platform`.

---

## Deployment Model

- Each SaaS product is deployed **independently** on AWS from its own repo.
- Backend: Docker container on ECS Fargate.
- Database: RDS PostgreSQL (one instance per product, or shared with separate logical databases — TBD per product).
- Frontend: Static SPA on S3, served via CloudFront.
- Each product has its own Terraform state and can be deployed/scaled independently.
- Shared starters are published to GitHub Packages; products consume them as versioned dependencies.

---

## Open / Deferred Decisions

| Topic | Status | Notes |
|---|---|---|
| Marketing / landing pages | Deferred | May use Next.js or a static site generator later. Not needed for MVP. |
| Auth provider per product | Deferred | Build local/JWT first. Add Cognito/Auth0 adapters when needed. |
| Billing model per product | Deferred | Stripe integration is shared; seat-based vs usage-based vs flat-rate is per-product config. |
| Schema-per-tenant option | Deferred | Start with shared schema + tenant_id. Upgrade path exists if a product needs stronger isolation. |
| CI/CD pipeline | Not yet discussed | GitHub Actions? AWS CodePipeline? Should be part of shared tooling. |
| API style | Not yet discussed | REST? GraphQL? tRPC isn't applicable with Java backend. Likely REST with OpenAPI. |
| Database migrations | Not yet discussed | Flyway (more common with Spring Boot) or Liquibase? |
