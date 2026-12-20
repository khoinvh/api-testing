# API test plan – <Client / Project>

## 1. Scope
- **In scope:** <list endpoints, e.g. 12 endpoints of the Orders and Users APIs>
- **Out of scope:** UI, load/performance, penetration testing (unless agreed)
- **Environment:** <base URL of test/staging>, test accounts provided by the client
- **Package:** Starter / Standard / Advanced – delivery in <n> days

## 2. Approach
For every endpoint:

| Area | Checks |
|---|---|
| Positive | status code, JSON schema, field values match request, headers, response time |
| Negative | missing required fields, wrong types, boundary values (empty, max length, 0, negative, huge), invalid formats, malformed JSON |
| Auth | no token, invalid/expired token, wrong role, access to another user's data |
| Behaviour | create → get round trip, delete → 404, PUT replaces vs PATCH merges, filters and pagination |

Tests create their own data and clean it up; they never depend on run order.

## 3. Endpoint checklist
| # | Method | Endpoint | Auth | Positive | Negative | Auth tests | Notes |
|---|---|---|---|---|---|---|---|
| 1 | | | | ☐ | ☐ | ☐ | |

## 4. Deliverables
- [ ] Test suite (Postman collection / REST Assured project) + how to run
- [ ] Test report (Newman HTML / Allure)
- [ ] Bug report (docs/bug-reports.md format)
- [ ] CI pipeline (Advanced package)

## 5. Risks / assumptions
- Test environment is stable and resettable
- Client provides API docs and test accounts before day 1
