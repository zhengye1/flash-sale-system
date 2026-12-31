# 2. Store the access token in memory

- Date: 2026-12-31
- Status: Accepted
- Related: #99, #101

## Context

- The React SPA receives a JWT access token from `POST /api/auth/login` and must keep it in the browser to call protected APIs.
- The backend has no refresh token yet. The access token expires after 1 hour (`flashsale.jwt.expiry`).
- The backend reads the token from the Authorization header, so `SecurityConfig` disables CSRF protection.
- Phase 1 is Auth. The flash sale itself starts in P4.

## Options considered

1. **`localStorage`**: survives a page refresh, but any script on the page, including injected XSS, can read the token and send it away. The token also stays after the browser closes.
2. **`sessionStorage`**: cleared when the tab is closed, but any script on the page can still read it.
3. **httpOnly cookie only**: JavaScript cannot read it, but the browser sends it automatically with every request, including requests triggered by other sites, so we would need CSRF protection again.
4. **JavaScript memory**: token not written into storage, but the token is lost on page reload.
5. **Memory access token + httpOnly refresh token cookie**: keeps the user logged in after a page refresh, but needs a refresh endpoint, token storage, rotation and revocation on the backend.

## Decision

We will store the access token in memory in Phase 1.
Phase 1 only covers Auth and has no flash sale traffic yet, so following YAGNI, we accept re-login after a refresh. Refresh tokens need more backend work and are tracked in #101.

Storage only limits the damage of XSS; it does not prevent it. XSS is prevented at the source: React escapes values in JSX `{}` by default, and we do not use `dangerouslySetInnerHTML`.

## Consequences

### Positive

- Simple to implement
- Not exposed to CSRF, because the browser does not send the Authorization header automatically.

### Negative

- When the user refreshes the page, they need to log in again.
- The user must log in again when the token expires, 1 hour after login.

## Revisit trigger

Refresh token must land before P4, because users refresh the page repeatedly during a sale.

Follow-up: #101
