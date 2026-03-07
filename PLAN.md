# Implementation Plan — SaaS Platform

## Vision

Multi-tenant SaaS platform providing shared Spring Boot starters and a frontend
component library. Product teams consume these as dependencies to get tenancy,
auth, billing, email, observability, and admin capabilities out of the box —
letting them focus on product-specific logic.

## Phase Sequence

Phases are ordered by dependency — each builds on the one before it.
See [GitHub milestones](https://github.com/sujankapadia/saas-platform/milestones) for issue tracking.

| Phase | Name | Rationale |
|-------|------|-----------|
| 1 | Foundation | Core starters (tenancy, auth, observability) + exemplar product. **Complete.** |
| 2 | Feedback App Frontend | React frontend proving the starters work end-to-end (CORS, JWT, tenant isolation). **Complete.** |
| 3 | Shared Frontend Library (saas-ui) | Extract proven components from feedback-app before building more products. Must come before new product repos so they can consume it. |
| 4 | Billing, Email, Admin Starters | Flesh out the skeleton starters. Email is a prerequisite for verification and password reset flows. Billing enables paid tiers. |
| 5 | Infrastructure | Terraform + CI/CD. Deferred until starters are stable — no point automating deployment of something still changing. |
| 6 | Scaffolding Tool | `tools/new-product` generator. Last because it needs all starters and saas-ui to be ready so the template is complete. |

Backlog items (not yet assigned to a phase) are tracked as [GitHub issues labeled `backlog`](https://github.com/sujankapadia/saas-platform/issues?q=is%3Aissue+label%3Abacklog).
