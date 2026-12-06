# Security Report

Latest follow-ups: section 7 records the dependency update (22 to 5 DrogonSec findings), and section 8 records the CSP correction (5 to 4), on 6 December 2026. The earlier assessment and credential follow-up below retain their original scope and measurements.

Sprint 3, section 12 of the brief. This is a basic assessment, not a complete penetration test.

> **Status.** Sections 1–5 preserve the original assessment collected on 30 November and 1 December 2026. Tool reports are in `docs/tests/evidence/`. Section 6 records the subsequent demo-credential improvement on 6 December 2026; those historical scans were not rerun or rewritten.

## What protects the application

| Protection | Where |
|---|---|
| Sign-in with a server session; the cookie is `HttpOnly` and `SameSite=Lax` | `SecurityConfig`, `application.yml` |
| Passwords stored as BCrypt hashes (strength 12) | `SecurityConfig.passwordEncoder` |
| CSRF token required in every request that changes data | `SecurityConfig` (`csrf`), `AuthController.csrf` |
| Every endpoint needs a valid session, except sign-in, sign-out and the CSRF token | `SecurityConfig.securityFilterChain` |
| Roles checked in the backend, whatever the frontend shows | `@PreAuthorize` with `AccessRules` |
| Ownership checked in the backend (own profile, own context, own photo) | `CurrentUserService`, `GroupingContextService.findOwned` |
| A session stops working when the password changes or the account is deactivated | `CurrentUserService.isSessionValid` |
| Input validated in the DTOs and in the domain; errors never show a stack trace | Bean Validation, `ApiErrorHandler` |
| Database access only through JPA with parameters | Spring Data repositories |
| Only the configured frontend origin can call the API from a browser | `SecurityConfig.corsConfigurationSource` |

## 1. Automated scan — OWASP ZAP

| Item | Value |
|---|---|
| ZAP version | 2.17.1 (cross-platform package, command line) |
| Date of the scan | 1 December 2026 |
| Type of scan | Automated scan ("quick scan"): spider, passive scan and active scan, without sign-in |
| Targets | API: `http://localhost:8080/api/auth/csrf` · Frontend: `http://localhost:5173` (Vite development server) |
| Reports | [tests/evidence/zap-api.json](tests/evidence/zap-api.json), [tests/evidence/zap-frontend.json](tests/evidence/zap-frontend.json) |

Commands used (ZAP on port 8090, because 8080 is the backend):

```powershell
java -jar zap-2.17.1.jar -cmd -port 8090 -quickurl http://localhost:8080/api/auth/csrf -quickout zap-api.json -quickprogress
java -jar zap-2.17.1.jar -cmd -port 8090 -quickurl http://localhost:5173 -quickout zap-frontend.json -quickprogress
```

Alerts by risk:

| Target | High | Medium | Low | Informational |
|---|---|---|---|---|
| API (`localhost:8080`) | 0 | 1 | 0 | 2 |
| Frontend (`localhost:5173`) | 0 | 3 | 1 | 1 |

All the alerts:

| Target | Risk | Alert | Where |
|---|---|---|---|
| API | Medium | Content Security Policy (CSP) Header Not Set | `/robots.txt`, `/sitemap.xml` |
| API | Informational | Session Management Response Identified | `/api/auth/csrf` |
| API | Informational | User Agent Fuzzer | `/api/auth/csrf` |
| Frontend | Medium | Content Security Policy (CSP) Header Not Set | `/`, `/robots.txt`, `/sitemap.xml` |
| Frontend | Medium | Missing Anti-clickjacking Header | `/robots.txt` |
| Frontend | Medium | Sub Resource Integrity Attribute Missing | `<link>` to `fonts.googleapis.com` in `index.html` |
| Frontend | Low | X-Content-Type-Options Header Missing | `/` and static files |
| Frontend | Informational | Modern Web Application | `/` |

### Alerts analysed

| Alert | What it means | Component affected | Real problem or false positive | Action |
|---|---|---|---|---|
| **CSP header not set (API)** | The response has no `Content-Security-Policy` header, which tells the browser which scripts and resources a page may load. Without it, an injected script would not be blocked by the browser. | Not the API itself. The two addresses are `/robots.txt` and `/sitemap.xml`, which are **outside** the `/api` context path. They are answered by the default 404 page of the embedded Tomcat, in HTML, and do not pass through Spring Security, so they also miss the other security headers. | Real but low risk: the page is a static 404 with no user data and no script. Every address under `/api` returns JSON with `X-Content-Type-Options: nosniff` and `X-Frame-Options: DENY`. | Accepted for this version. It shows that requests outside `/api` are not covered by our security configuration; a deployment should put the application behind a server that adds the headers to every response. |
| **CSP header not set, anti-clickjacking header missing, X-Content-Type-Options missing (frontend)** | The HTML page and the static files are served without the headers that stop the page from being put inside a frame of another site or from loading unexpected content. | The Vite **development** server, which serves the React application on port 5173. It is not the server that would be used in production. | Real for a deployment, not for the code: these headers are added by the web server that serves the built files (`frontend/dist`), and none is configured yet because the project is only run locally. | No change in the code. Known limitation: the production web server must send `Content-Security-Policy`, `X-Frame-Options` and `X-Content-Type-Options`. |
| **Sub Resource Integrity attribute missing** | `index.html` loads the font stylesheet from `fonts.googleapis.com` without an `integrity` attribute, so the browser cannot check that the file was not changed. | `frontend/index.html`. | Partly a false positive: Google Fonts returns a different stylesheet for each browser, so a fixed integrity value cannot be used. The real point is that the page depends on an external site. | Accepted. The alternative is to copy the font files into the project, which removes the external dependency; not done in this version. |
| **Session Management Response Identified** | ZAP noticed that `/api/auth/csrf` returns a token and a session cookie. | `AuthController.csrf`. | Informational, expected: this endpoint exists to give the CSRF token. The cookie is `HttpOnly` and `SameSite=Lax`. | None. |
| **User Agent Fuzzer** | ZAP repeated the request with different `User-Agent` values to see if the answer changes. | `/api/auth/csrf`. | Informational, false positive: the answers differ only because each one has a new CSRF token. | None. |

What ZAP did **not** find is also relevant: no High alert, no injection and no information disclosure in the endpoints it could reach. The limit of this scan is that it ran without sign-in, so it only reached the public endpoints; the protected ones are covered by the manual tests of section 2.

## 2. Manual security-oriented API tests

Requests sent to the running API (backend 1.0.0 with the demo dataset) on 30 November 2026. They can be repeated in Postman: sign in with the account of the first column (requests "Sign in as …" of the collection) and send the request.

| # | Test | Expected behaviour | Observed behaviour | Conclusion |
|---|---|---|---|---|
| 1a | **Changing identifiers.** Student 40001 signs in and calls `GET /students/{id}/profile` with the id of student 40002. | 403; no data of the other student. | `403` — "Não tens permissão para ver ou alterar estes dados." The same request with their own id gives `200`. | Pass. A student cannot read another profile by changing the id in the URL. |
| 1b | Student 40001 calls `GET /students/{id}/enrolments` with the id of student 40002. | 403. | `403`, same message. | Pass. Grades of other students are protected. |
| 2 | **No session.** `GET /students` and `GET /my-groups` without signing in. | 401. | `401` in both. | Pass. The API is closed without a session. |
| 3a | **Inappropriate resource.** A second teacher calls `GET /grouping-contexts/{id}/groups` for a context created by teacher 23456. | 403; no scores returned. | `403`. | Pass. Only the teacher of the context sees its groups and scores. |
| 3b | The second teacher calls `POST /grouping-contexts/{id}/publish` for that context. | 403; groups stay unpublished. | `403`. | Pass. |
| 3c | Teacher 23456 calls `POST /grouping-contexts` for "Tecnologias Web" (EI201), a course unit not assigned to them. | 403; no context created. | `403`. | Pass. Only the assigned teacher can create contexts. |
| 4a | **Protected endpoint without permission.** Student 40001, member of a group, calls the teacher view `GET /grouping-contexts/{id}/groups`. | 403; scores and averages are never sent to a student. | `403`. | Pass. |
| 4b | Student calls `POST /grouping-contexts/{id}/publish`. | 403. | `403`. | Pass. |
| 4c | Student calls `GET /my-groups/{id}` while the groups are only proposed. | 404, the same answer as for a context that does not exist. | `404` — "Ainda não tens um grupo publicado nesta atividade." | Pass. Proposed groups stay hidden and nothing is revealed about the context. |
| 4d | Student calls `PUT /teaching-assignments/course-units/{id}`. | 403. | `403`. | Pass. |
| 5 | **Potentially malicious text.** Teacher creates a context with the activity name `<script>alert(1)</script>`. | The text is accepted as text and never executed. | `201`; the API returns the same text inside a JSON string. In the frontend React shows it as text; the script does not run. | Pass. No stored XSS: the API returns JSON and React escapes text. The team never uses `dangerouslySetInnerHTML`. |
| 6 | **CSRF.** The administrator, signed in, sends `POST /students` without the CSRF token header. | 403; student not created. | `403`. | Pass. A page of another site cannot make the browser of a signed-in user change data. |
| 7 | **SQL injection.** `GET /students?number=' OR '1'='1` as administrator. | The text is treated as a value; empty list. | `200` with 0 results. | Pass. Queries use parameters. |
| 8 | Sign in as 12345 with the password `' OR '1'='1`. | 401. | `401` — "Email ou palavra-passe incorretos." | Pass. |
| 9 | **Unexpected input.** `GET /students/abc`. | 400 with a clear message, no stack trace. | `400` — "Os dados enviados não são válidos." | Pass. |

Observation from test 6: the answer to a request without CSRF token is the default Spring error body (`timestamp`, `status`, `error`, `path`) instead of the `message` format of the other errors. It does not reveal anything sensitive, but it is inconsistent. Decision: accepted for this version; a custom `AccessDeniedHandler` would fix it.

The same rules are also checked automatically by the JUnit tests on every Pull Request, so they cannot be broken without notice: `MyGroupApiTest`, `GroupingContextApiTest`, `GroupGenerationApiTest`, `PublishGroupsApiTest`, `TeachingAssignmentApiTest`, `AuthControllerTest` and `FullStackApiTest`.

## 3. Source code scan — Drogonsec

Drogonsec analyses the source code without running the application: SAST rules, dependencies with known CVEs (SCA) and secrets in the files. It was run with Docker on `backend/` and on `frontend/`, **without the AI feature** (the option `--enable-ai` was not used, so nothing was sent to a cloud service).

| Item | Backend | Frontend |
|---|---|---|
| Date and version | 1 December 2026, image `ghcr.io/filipi86/drogonsec` (build of 28 September 2026) | same |
| Command used | `docker run --rm -v <repo>/backend:/scan:ro -v <out>:/out ghcr.io/filipi86/drogonsec scan /scan --format json --output /out/drogonsec-backend.json` | same, with `frontend` |
| Report | [tests/evidence/drogonsec-backend.json](tests/evidence/drogonsec-backend.json) | [tests/evidence/drogonsec-frontend.json](tests/evidence/drogonsec-frontend.json) |
| SAST findings | 2 (2 high) | 4 (4 low) |
| Dependencies with known CVEs | 0 reported (see the note below) | 15 (1 critical, 14 high) |
| Secrets found | 0 | 0 |

Note on the backend dependencies: Drogonsec resolves `pom.xml` against a local Maven repository and does not download anything. The scan was repeated with the Maven repository of the machine mounted in the container and still reported 0. We cannot tell from the report how many dependencies it really checked, so "0" is not proof that every backend library is free of known CVEs. The dependency versions are managed by Spring Boot 3.5.16.

Relevant findings and decisions:

| Finding | Why it matters | Decision | Action |
|---|---|---|---|
| **Backend, high: "Insecure password storage (not using BCrypt/Argon2)"**, `AccountService.java` line 40 | If passwords were stored without a slow hash, a copy of the database would reveal them. | **False positive.** Line 40 is the error message "A palavra-passe atual não está correta." The rule reacted to the word. Passwords are hashed with BCrypt, strength 12 (`SecurityConfig.passwordEncoder`), and compared with `encoder.matches`. | None. |
| **Backend, high: "Hardcoded password or secret"**, `DemoDataInitializer.java` line 44 | A password written in the code is known to everyone who reads the repository. | **Real, and intended:** it is the password `students` of the 23 demonstration students. Drogonsec did not report the default accounts of `DefaultAccountService` (`admin`, `teacher`, `students`), which are the same kind of problem. | Accepted for a demonstration product and written in the known limitations of the release notes. Before any real deployment: `DEMO_DATA=false` and no default accounts with fixed passwords. |
| **Frontend, critical and high: `react-router` 6.28.0 and `@remix-run/router` 1.21.0** (6 advisories, among them CVE-2026-53666, critical, and CVE-2025-68470) | They come with `react-router-dom`, which the application uses for every page. | **Real: the library is out of date.** Most advisories are fixed in 6.30.4, which is a compatible update; the critical one is only fixed in version 7. Several of them concern server-side features of React Router that this application does not use, but that has to be checked advisory by advisory. | Proposed correction in its own issue: update `react-router-dom` to the latest 6.x now, and plan the move to version 7. |
| **Frontend, high: `vite` 5.4.21 (8 advisories) and `esbuild` 0.21.5 (1 advisory)** | Vite is the development server and the build tool. | **Real, lower risk:** these tools run on the developer's computer and are not part of the files delivered to the users. They matter when the development server is reachable from the network. | Proposed correction in the same issue: update Vite to version 6. Until then, the development server must only listen on `localhost` (the default). |
| **Frontend, low: "Unhandled promise rejection"** (3 places: `AuthContext.jsx` lines 14 and 44, `useLoader.js` line 18) | An error of a request that nobody handles can leave the page in a wrong state without a message. | **Two false positives, one to look at.** `AuthContext.jsx` line 14 and `useLoader.js` line 18 have `.catch(...)` in the same chain. Line 44 (`refreshUser`) has no `.catch`: it returns the promise, so handling the error is left to the caller. Low risk. | Check the callers of `refreshUser` when the frontend dependencies are updated. |
| **Frontend, low: "Missing Content Security Policy"**, `index.html` | Same as the CSP alert of ZAP. | Real for a deployment. | Same decision as in section 1. |

## 4. ZAP and Drogonsec compared

To fill in after both scans. The comparison the issue asks for:

| | OWASP ZAP | Drogonsec |
|---|---|---|
| What it analyses | The running application, from outside, through HTTP (DAST). | The source code and the dependency files, without running anything (SAST, SCA, secrets). |
| What it can find | Missing security headers, cookie flags, information in responses, behaviour of the server to unexpected requests. | Risky code patterns, libraries with known CVEs, passwords and keys written in files. |
| What it cannot see | Code that no request reaches; pages behind the sign-in, unless the scan is configured with a session; vulnerable libraries that do not show in the responses. | How the application is configured when it runs (headers, cookies, HTTPS); whether a risky pattern can really be reached by an attacker. |
| What it found here | 0 High, 4 Medium, 1 Low: missing security headers in the pages outside `/api` and in the Vite development server, and an external stylesheet without integrity check. | 21 findings: 15 out-of-date frontend libraries with known CVEs (1 critical), 1 password written in the code, 1 missing CSP in `index.html`, and 4 false positives. |

Why they differ: they look at different things. ZAP only sees what the running servers answer, so it reported missing response headers, which are not written in any source file, and it could not see the versions of the libraries or the password in `DemoDataInitializer`. Drogonsec only reads files, so it found the 15 vulnerable library versions in `package-lock.json` and the password in the code, but it cannot know which headers the server sends, and it reported as "insecure password storage" a line that is only an error message.

Only one finding appears in both: the missing Content Security Policy, which ZAP saw in the response and Drogonsec saw in `index.html`. Neither tool found the things the manual tests of section 2 checked (who can see what), because that needs knowing the rules of the application. The three are complementary.

## 5. Corrections

Corrections decided from this assessment go in their own issue and Pull Request.

| Finding | Issue / Pull Request |
|---|---|
| `react-router-dom` 6.28.0 and `vite` 5.4.21 with known CVEs (Drogonsec) | To open: "Update frontend dependencies with known vulnerabilities" |
| Security headers (CSP, anti-clickjacking) for the pages served outside `/api` and for the frontend (ZAP, Drogonsec) | To decide with the deployment; known limitation of v1.0.0 |
| Error body of a request without CSRF token is not in the format of the other errors (manual test 6) | Accepted for v1.0.0 |

## 6. Follow-up: demo credentials (6 December 2026)

**Problem → Evidence → Modification → Verification**

- **Problem:** passwords were embedded in production Java and the three initial accounts were created even with `DEMO_DATA=false`.
- **Evidence:** the reviewed SonarQube main analysis reported four findings: S2068/S6437 in `DemoDataInitializer` and S6437 in `DefaultAccountService`. S6437 identifies hard-coded credentials; its wording alone does not demonstrate a real account breach or a password appearing in a known leaked-password database.
- **Modification:** keep demo enabled by default, load passwords from external configuration/environment variables, remove Java password literals, and gate all demo-account creation with `DEMO_DATA`. A public example file provides intentionally public local-demo values. The actual `demo-local.properties` file is Git-ignored. Empty credentials cannot create new demo accounts; existing accounts and hashes are preserved.
- **Verification:** regression scenarios cover configured credentials, missing credentials, demo disabled (including an enabled dataset flag), preservation of existing accounts, and loading the public external example using the production configuration. The full JUnit suite and the MySQL/Postman workflow must pass for the submitted change. The workflow explicitly copies the demo example for its disposable database.

This limits the demonstration behavior; it does not turn the public example values into secrets. Real deployments must disable demo, supply appropriate credentials/account provisioning, and remove or rotate any previously created example accounts. Setting `DEMO_DATA=false` alone does not delete existing accounts. Historical ZAP/DrogonSec counts above remain historical; the final global SonarQube issue count must be taken from its analysis of the merged change.

Local verification on 6 December 2026: Java 21 `./mvnw clean verify` passed **170 tests in 25 classes**, with 0 failures, errors or skipped tests. JaCoCo measured **78.8% line coverage** and **73.2% branch coverage**. These measurements belong to this follow-up; they do not overwrite the historical #83 evidence above.

## 7. Dependency updates (6 December 2026)

The baseline is [DrogonSec run 47680584094](https://github.com/ZeP3dro/Study_Match_group4/actions/runs/47680584094), revision `17d0a96064d95d98cd0fb3a4e7276337681cefa2`. It reported 22 findings, including 17 dependency advisories. This follow-up updates only affected dependencies and the compatible React build plugin; the five source/configuration findings remain for a later review.

| Package | Before, resolved lockfile | After |
|---|---|---|
| `react-router-dom` / `react-router` | 6.28.0 | 7.18.7 |
| `vite` | 5.4.21 | 8.4.1 |
| `@vitejs/plugin-react` | 4.7.0 | 6.3.1 |
| `@remix-run/router` | 1.21.0 | Removed from the resolved graph by the router upgrade |
| `esbuild` | 0.21.5 | Removed from the resolved graph by the Vite upgrade |

The lockfile is regenerated by npm. React and React DOM remain at 18.3.1. The frontend declares the new Vite engine range, `^20.19.0 || >=22.12.0`; README recommends Node 22.12 or newer. The local verification used Node 24.15.0, and Actions uses Node 22.

### Measured outcome

| Check | Result | Interpretation |
|---|---|---|
| DrogonSec, same pinned image and AI disabled | **22 → 5 findings**, **17 dependency findings removed** | A fresh local scan reports no vulnerable dependency. All five remaining rule/file/line locations match the original non-dependency findings. |
| Fresh `npm ci --ignore-scripts` and `npm run build` | Passed | Installation is reproducible with the tracked lockfile and the production bundle compiles. |
| `npm audit` | **0 vulnerabilities** | This is an independent dependency audit; it does not mean the five source/configuration findings are resolved. |
| Browser validation, isolated backend/database | Passed the exercised paths | Teacher/student/administrator sign-in, context creation, 23-student generation (5+5+5+4+4), regeneration cancellation, publication, student group view, profile/area routes, registration, enrolment and grade persistence were exercised. Browser back and direct-route reload worked. |
| Production bundle through `vite preview` | Passed the exercised paths | Direct student-record route with the saved grade, teacher sign-in, published-group retrieval and confirmed regeneration also worked from compiled assets. |

A duplicate React child-key warning in `StudentRecordPage` was reproduced with both the original Vite 5/Router 6 and the updated versions. It is pre-existing; the registration/enrolment/grade paths still worked. That application source was not modified in this dependency-only change. The exercised paths showed no new functional regression; this is not exhaustive proof of every possible UI interaction.

Evidence: [baseline SARIF](tests/evidence/drogonsec-dependencies-before.sarif), [after SARIF](tests/evidence/drogonsec-dependencies-after.sarif), [npm audit](tests/evidence/npm-audit-dependencies-after.json), and [versions, removed advisories and browser checklist](tests/evidence/dependency-upgrade-summary.json). The before scan is from GitHub Actions and the after scan is local, with the exact same scanner digest/options; the submitted PR repeats the scan in Actions.

Remaining findings are one `JAVA-009` in `AccountService`, three `JS-014` findings in `AuthContext`/`useLoader`, and one `HTML-002` in `frontend/index.html`. They were not changed or suppressed here.

## 8. Content Security Policy (6 December 2026)

**Problem:** the frontend had no CSP, reported as `HTML-002` at `frontend/index.html`. Without this additional browser policy, there was no configured allow-list for executable scripts and other resource origins.

**Modification:** build/dev tooling generates the policy from the actual API URL. Production scripts are restricted to same-origin assets, with no inline-script or eval permission. API fetches and profile photos use the configured API origin; Google Fonts stylesheets/fonts and Vite's small data images/fonts are explicitly allowed. Existing React style attributes remain allowed separately (`style-src-attr`) for avatar sizes and grade bars. Objects and child frames are disabled, base/form destinations are same-origin, and the HTTP policy adds `frame-ancestors 'none'`.

Development supports React refresh and injected styles through fresh, cryptographically generated nonces for each HTML response, isolated across concurrent requests. Vite reads the nonce from the HTML meta when it injects styles. Only the current request's HMR WebSocket origin is added. Development HTML is not reused from cache. These nonce/WebSocket permissions are absent from production. Preview reads the already compiled meta policy instead of reconstructing it from a possibly different runtime environment.

**Verification:** six automated policy/HTTP tests pass, including concurrent nonce isolation, conditional reload, same-origin API deployment, invalid origin rejection and real preview responses. A custom build-time API at localhost:18084 was retained by preview after removing VITE_API_URL from its startup environment. Browser tests against a fresh isolated H2 backend completed all three role logins, student registration, 23-student generation/publication/consultation, profile/style rendering, and photo upload/reload. The API image decoded to 64 pixels in both dev and the production bundle. The Vite HMR WebSocket connected. An isolated page with the compiled policy executed its same-origin script while its unnonced inline script stayed blocked.

The local scan using the same pinned DrogonSec image and AI disabled reports **4 findings**, down from 5. `HTML-002` is absent; the remaining one `JAVA-009` and three `JS-014` findings match the previous rule/file/line locations. No alert was suppressed. Evidence: [CSP after SARIF](tests/evidence/drogonsec-csp-after.sarif) and [validation summary](tests/evidence/csp-validation-summary.json). The submitted PR repeats the scan and the security tests in Actions.

**Hosting limit:** the generated meta policy enforces resource restrictions in a static build. Other production web servers must also supply the HTTP policy, especially `frame-ancestors`, which is not supported in a meta tag. The original ZAP results remain historical; no new ZAP scan is claimed here.

References: [MDN CSP](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Headers/Content-Security-Policy), [Vite CSP guidance](https://vite.dev/guide/features.html).
