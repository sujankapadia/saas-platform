# Backlog

Future improvements and enhancements, roughly prioritized.

## Multi-tenancy

- [ ] Org-based tenants: Tenant entity, first-user-creates-org, invite/join flow
- [ ] Role management within a tenant (admin, member)

## Auth

- [ ] Email verification on registration
- [ ] Password reset flow
- [ ] Managed auth provider support (Cognito/Auth0) via config

## Frontend

- [ ] E2E tests (Playwright): register, login, CRUD, tenant isolation, token refresh, route guards
- [ ] Extract shared UI into `saas-ui` package (Phase 3)
- [ ] Feedback item detail/edit page
- [ ] Production build config (env-based API URL, etc.)

## Platform

- [ ] Row-level security in Postgres as safety net behind app-level tenant filtering
