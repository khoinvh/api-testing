# New client in 30 minutes

Checklist for turning this starter kit into a client's test suite.

## 1. Copy the kit (2 min)
```bash
cp -R api-test-starter <client>-api-tests && cd <client>-api-tests
rm -rf .git target .allure && git init
```

## 2. Point it at the client's API (5 min)
- Copy `src/test/resources/config/staging.properties.example` → `staging.properties`, set `base.url`.
- Credentials: never in files. Export them:
  ```bash
  export API_USER='...' API_PASS='...'
  ```
- Run: `./mvnw test -Denv=staging -Dtest=HealthCheckTest` after changing `HealthClient` to a cheap endpoint of theirs.

## 3. Auth (5 min)
Edit `client/AuthClient.token()` for their scheme:
- Bearer token → in `Specs`/`BookingClient` use `.header("Authorization", "Bearer " + token)` instead of the cookie.
- API key → `.header("x-api-key", Config.get("api.key"))` (env var `API_KEY`).
- OAuth2 client credentials → POST to their token URL in `AuthClient`, cache like now.

## 4. Model the first resource (10 min)
- `model/` – one POJO per request/response body (copy from their Swagger).
- `client/<Resource>Client.java` – one method per endpoint (copy `BookingClient`).
- `schemas/<resource>.json` – from Swagger, or generate from a real response and tighten it.
- `data/TestDataFactory` – a `valid<Resource>()` method.

## 5. Tests (rest of the job)
- Copy `BookingCrudTest` → `<Resource>CrudTest`, then validation and security tests using the checklist in `docs/test-plan-template.md`.
- Every bug: write it up in `docs/bug-reports.md` and add a `@Tag("known-bug")` test.
- Delete the Restful-Booker classes, schemas, configs and Postman files.

## 6. Postman version (Starter / Standard packages)
- Edit `tools/build_postman.py` (or build in Postman and export v2.1), environment from `client-template.postman_environment.json`.
- Save the filled-in environment as `*.secret.postman_environment.json` (git-ignored) if it contains credentials.
- Run: `npx -p newman -p newman-reporter-htmlextra newman run postman/<collection>.json -e postman/<env>.json -r cli,htmlextra`

## 7. Hand over
- `README.md` updated for the client (how to run, what is covered)
- Report: `tools/allure-report.sh`, then send `target/allure-report/index.html` (a single file, opens without a server), or the Newman HTML file
- `docs/bug-reports.md`
- CI: GitHub Actions file, or `ci-templates/Jenkinsfile` / `.gitlab-ci.yml`
