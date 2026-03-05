# FeedbackIntegrationTest Spec

App: `feedback-app`
Test: `com.example.feedback.FeedbackIntegrationTest`

## Authentication

| ID | Scenario | Assertion | Risk if broken |
|----|----------|-----------|----------------|
| AUTH-1 | POST /api/auth/register with email+password | 200 with token, refreshToken, userId, tenantId | Registration broken — no users can onboard |
| AUTH-2 | POST /api/auth/login with registered credentials | 200 with token, refreshToken, userId, tenantId | Users cannot log in after registration |
| AUTH-3 | POST /api/auth/login with wrong password | 4xx error | Invalid credentials accepted — unauthorized access to accounts |
| AUTH-4 | POST /api/auth/refresh with valid refreshToken | 200 with new token, refreshToken, userId, tenantId | Token refresh broken — users forced to re-login when access token expires |

## Security

| ID | Scenario | Assertion | Risk if broken |
|----|----------|-----------|----------------|
| SEC-1 | GET /api/feedback with no Authorization header | 403 Forbidden | Unauthenticated users can read all feedback |

## Feedback CRUD

| ID | Scenario | Assertion | Risk if broken |
|----|----------|-----------|----------------|
| FB-1 | Register, create two feedback items, list | 200 with 2 items matching submitted titles | Core CRUD broken — users cannot submit or view feedback |

## Tenant Isolation

| ID | Scenario | Assertion | Risk if broken |
|----|----------|-----------|----------------|
| TI-1 | Register userA+userB (separate tenants), create feedback with each, list with each | Each user sees only their own item; tenantIds differ | Tenant data leaks — users see other tenants' feedback |

## Operational

| ID | Scenario | Assertion | Risk if broken |
|----|----------|-----------|----------------|
| OPS-1 | GET /actuator/health | 200 OK | Health check fails — load balancer removes healthy instances |
