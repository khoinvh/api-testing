# Bug report template

```
ID:           API-001
Title:        <endpoint> <what goes wrong> (one line, specific)
Severity:     Blocker | Critical | Major | Minor | Trivial
Priority:     High | Medium | Low
Environment:  staging, build/version x.y, date
Endpoint:     METHOD /path

Preconditions:
  - e.g. valid token, booking 123 exists

Steps to reproduce:
  1. POST /auth with valid credentials -> token
  2. PUT /booking/123 with body: {...}

Expected result:
  400 Bad Request with a validation message

Actual result:
  200 OK, invalid data saved

Evidence:
  - curl command (secrets removed)
  - request/response from the Allure report
  - automated test: KnownBugsTest#method_name

Impact:
  Who is affected and how (data corruption, wrong billing, security, UX)
```

**Severity guide**
- **Blocker** – core flow impossible, no workaround (cannot log in, cannot create orders).
- **Critical** – data loss, security hole, wrong money amounts.
- **Major** – feature works incorrectly, invalid data accepted, wrong status codes that break clients.
- **Minor** – wrong but harmless response details, misleading messages.
- **Trivial** – naming, convention, cosmetic.
