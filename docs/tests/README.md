# API integration tests

| File | What it is |
|---|---|
| [StudyMatch.postman_collection.json](StudyMatch.postman_collection.json) | Postman collection with the integration tests of the API (Sprint 3 brief, section 7). |

The collection needs the application running with the demo dataset, which is created automatically on the first start (see the main [README](../../README.md)).

## Postman collection

The collection tests the whole path: HTTP request → controller → service → repository → database → HTTP response. Every request has automated assertions in its **Tests** tab.

| Folder | Brief | What it checks |
|---|---|---|
| 0 - Setup | — | Signs in as administrator and reads the identifiers used later (academic years, course units, teacher). |
| 1 - Successful operation | Test 1 | Study plan and a demo student: status 200 and the data returned. |
| 2 - Invalid operation | Test 2 | Entry grade 99, missing fields, unknown student and malformed JSON: status 400/404 and the error message. |
| 3 - Persistence | Test 3 | Creates a student and reads it again: the stored data is the data that was sent. |
| 4 - Complete workflow | Test 4 | Student → enrolment → grade → profile → teacher assignment → grouping context → generation → groups. Identifiers go from one request to the next in collection variables. |
| 5 - Group generation | Test 5 | Regeneration with and without confirmation, sizes of 4 or 5, balance, publication, later retrieval, and what the student can and cannot see. |

### Sign-in and CSRF

The API uses a session cookie and a CSRF token, like the browser.

- **Session:** the requests "Sign in as …" call `POST /auth/login`. Postman keeps the session cookie and sends it in the next requests.
- **CSRF:** the collection has a **pre-request script** (collection → Scripts → Pre-request). Before every request that changes data (POST, PUT, DELETE) it calls `GET /auth/csrf` and adds the token header. Nothing has to be copied by hand.

### How to run it

1. Start the database, the backend and wait until it is ready (main README).
2. In Postman: **Import** → choose `StudyMatch.postman_collection.json`.
3. Open the collection → **Run** → keep the order of the requests → **Run StudyMatch API - Sprint 3**.
4. All assertions should be green.

From the command line, with [Newman](https://www.npmjs.com/package/newman):

```powershell
npx newman run docs/tests/StudyMatch.postman_collection.json
```

The collection variables (collection → Variables) have the address of the API and the default development accounts. Change `baseUrl` if the backend is not at `http://localhost:8080/api`.

### Last run

Run with Newman on 5 December 2026 against the current backend with the demo dataset and an isolated H2 database in MySQL mode: 32 collection requests (49 HTTP requests including CSRF setup), **65 assertions, 0 failed**, in 4.1 seconds. All 153 backend JUnit tests also passed. The GitHub Actions job runs the collection against MySQL 8.0; that execution remains to be verified on GitHub.

### Notes

- The requests depend on each other, so run the whole collection in order, not single requests.
- The collection can be run several times: each run creates a new student and a new grouping context for "Redes de Computadores" (EI205). It does not change the demo course unit "Engenharia de Software" (EI202) used in the demonstration.
- Detailed checks of the matching rules (sizes for 2 to 30 students, score sources, balance) are in the JUnit tests, as the brief asks: `GroupGeneratorTest`, `ScoredStudentTest` and `GroupBalanceTest`.
