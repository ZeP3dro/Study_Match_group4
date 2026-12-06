# StudyMatch

Adaptive student group formation — Software Quality Project.

StudyMatch is a full-stack application that supports the automatic formation of student groups based on their academic history and competencies.

## Team

| Name | Student number |
|---|---|
| Rodrigo Miguel | 51856 |
| José Pinto | 51989 |
| Pedro Nobre | 51656 |
| Hugo Pereira | 51721 |

## Tech Stack

- **Frontend:** React (Vite)
- **Backend:** Java, Spring Boot (REST API)
- **Database:** MySQL, Spring Data JPA / Hibernate
- **Build:** Maven, npm

See [docs/tech-stack.md](docs/tech-stack.md) for the justification.

## Project status

Sprint 2 integrated account access, student and teacher management, study-plan management, academic results, student profiles and cold start. Sprint 3 adds the assignment of teachers to course units, grouping contexts, automatic group formation with groups of 4 or 5, review and publication of groups, the student view of their group and the explanation of how the groups were formed.

## Documentation

- [Workflow](docs/workflow.md)
- [Technology stack](docs/tech-stack.md)
- [Use cases and implementation scope](docs/use-cases/README.md)
- [Domain model](docs/domain-model.md)
- [Architecture](docs/architecture.md)
- [Design decisions](docs/design-decisions.md)
- [Matching strategy](docs/matching-strategy.md)
- [Coding conventions](docs/coding-conventions.md)
- [Definition of Done](docs/definition-of-done.md)
- [API and performance tests](docs/tests/README.md) (Postman collection and JMeter plan)
- [Quality report](docs/quality-report.md), [performance report](docs/performance-report.md) and [security report](docs/security-report.md)
- [Changelog](CHANGELOG.md) and [release notes of v1.0.0](docs/release-notes-v1.0.0.md)
- [Sprint 3 review plan and presenter allocation](docs/sprint3-review.md).

## Requirements

Git, JDK 21, Node.js 22.12 or newer with npm, Docker Desktop with Compose, and network access for the initial dependency downloads. The frontend declares the Vite-compatible engine range in `frontend/package.json` (Node 20.19.x is also compatible). The Maven wrapper is included, so Maven does not have to be installed. On Windows, use npm.cmd if PowerShell blocks npm.ps1.

The Maven wrapper needs `JAVA_HOME` to point to the JDK 21 folder. Check it before the first build:

```powershell
java -version
echo $env:JAVA_HOME
```

If `JAVA_HOME` is empty, set it for the current terminal (use the folder where your JDK 21 is installed):

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
```

To obtain the project:

```powershell
git clone https://github.com/ZeP3dro/Study_Match_group4.git
cd Study_Match_group4
```

## Start the application

From the repository root, start MySQL:

```powershell
docker compose up -d
docker compose ps
```

Wait for mysqldb to become healthy. The included configuration uses port 3308, database studymatch_revisao_db and the mysql_revisao_data volume. Local development credentials are configured in docker-compose.yml. Do not remove an existing volume to perform an ordinary restart.

In a separate terminal, start the backend:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

In another terminal, start the frontend:

```powershell
cd frontend
npm.cmd ci
npm.cmd run dev
```

Open http://localhost:5173. The backend is available at http://localhost:8080/api. The study plan, three default accounts and a demo dataset are initialized. Existing account passwords are not reset on startup.

| Role | Number | Initial local password |
|---|---|---|
| Academic administrator | 12345 | admin |
| Teacher | 23456 | teacher |
| Student | 34567 | students |

The demo dataset (`DemoDataInitializer`) adds 23 second-year students, numbers 40001 to 40023, all with the password `students`. They are enrolled this year in the 2nd-year, 1st-semester course units, including "Engenharia de Software" (EI202), which is assigned to the default teacher together with "Bases de Dados" (EI204). The students mix the three score sources used by the group formation: 12 have grades in the whole 1st year (area average), 6 have 1st-year grades but none in the area of EI202 (university average) and 5 have no grades yet (entry grade). Set `DEMO_DATA=false` before starting the backend to skip it.

Sign in with the number or number@studymatch.com. Newly registered students and teachers share a persistent sequence starting at 1; their generated initial password is returned only at registration. Treat these default credentials as development data, not deployment credentials.

### Demo credentials

Demonstration stays enabled by default (`DEMO_DATA=true`). After cloning, the backend automatically loads the public `backend/demo-local.properties.example` when started from the repository root or the `backend` directory. No manual credentials-file setup is needed for the classroom demo. Passwords remain external to production Java code and are hashed before storage; existing account passwords are not reset.

For personal overrides, optionally copy the example to `backend/demo-local.properties` and edit the copy. Local files are ignored by Git and take precedence over the public example; a local file in the actual working directory takes precedence over the one in `backend`. Environment variables `DEMO_ADMIN_PASSWORD`, `DEMO_TEACHER_PASSWORD` and `DEMO_STUDENT_PASSWORD` override both. When running the packaged JAR outside the repository, supply external credentials if demo accounts must be created; the public example is not packaged into the JAR.

In IntelliJ, open the repository and let Maven import `backend/pom.xml`. With MySQL running (`docker compose up -d`), select the shared **StudyMatch Backend** run configuration and press Run. Its working directory is already `$PROJECT_DIR$/backend`. Automatically generated `StudyMatchApplication` configurations also work from the repository root. Java 21 is required. The frontend is started separately using the commands above.

`DEMO_DATA=false` now disables creation of **both** the three initial accounts and the 23-student dataset. It preserves all existing accounts/passwords/data: disabling demo is not a deletion or password-rotation operation. The internal `studymatch.demo-data` property controls only the larger dataset, allowing tests to explicitly enable the three account fixtures while leaving that dataset off. No public deployment should retain demonstration accounts or the example passwords; provision real accounts separately.

## Final verification

The integrated application at `7d0ed25` passed the main workflow with **170 JUnit tests**, **78.8% line / 73.2% branch coverage**, **65 Postman assertions** against MySQL and **6 frontend CSP tests**. SonarQube reports zero open issues and Quality Gate OK. See [final evidence and the preserved historical comparison](docs/quality-report.md#9-final-full-main-comparison--6-december-2026). UC22 peer reviews remain outside this release; UC20/UC21 provide the student group view and explanation.

## Tests and builds

Frontend CSP checks run after building the frontend: `npm.cmd run build` then `npm.cmd run test:csp` in `frontend/`. The same checks run in GitHub Actions.

The frontend's Content Security Policy is generated from `VITE_API_URL` (default `http://localhost:8080/api`). Set that variable before starting Vite or building; API requests and profile photos are restricted to that origin. Root-relative `/api` is also supported for deployments behind a same-origin API proxy. Google Fonts stylesheets/fonts remain allowed. Script execution is restricted to the site's own assets; development uses a fresh nonce per HTML response for Vite/React refresh and permits only that page's HMR WebSocket origin. Production has no inline-script permission or development nonce. React's existing dynamic style attributes remain permitted for avatar sizes and grade bars.

Both Vite dev and `vite preview` send the CSP as an HTTP header, including `frame-ancestors 'none'`. Preview reads the compiled policy, so it retains the API origin selected at build time even if its environment differs. The built HTML also contains a CSP meta tag. When hosting `frontend/dist` with another server, configure that server to send the built meta policy plus `frame-ancestors 'none'` as the HTTP `Content-Security-Policy` header: meta policies alone cannot prevent embedding. Do not copy development nonces or HMR permissions into production headers.

From backend:

```powershell
.\mvnw.cmd clean test package
```

This single command compiles the backend, runs all the JUnit tests and builds `target/studymatch-backend-1.0.0.jar`. To also write the JaCoCo coverage report in `target/site/jacoco/index.html`:

```powershell
.\mvnw.cmd clean verify
```

The JAR can be started without Maven, with MySQL running:

```powershell
java -jar target\studymatch-backend-1.0.0.jar
```

Spring integration tests activate the `test` profile and load `backend/src/test/resources/application-test.yml`, which uses an in-memory H2 database and does not require MySQL. The normal `spring-boot:run` command uses the default profile and MySQL settings from `backend/src/main/resources/application.yml`. A successful H2 test run does not substitute for checking the normal MySQL configuration.

From frontend, after installing dependencies:

```powershell
npm.cmd run build
```

The outputs are backend/target/ and frontend/dist/. On Linux/macOS use ./mvnw and npm; ensure backend/mvnw is executable if needed.

### API tests (Postman) and performance tests (JMeter)

Both need the application running with the demo dataset. The details are in [docs/tests/README.md](docs/tests/README.md).

- **Postman:** import `docs/tests/StudyMatch.postman_collection.json` and run the whole collection in order, or run `npx newman run docs/tests/StudyMatch.postman_collection.json`.
- **JMeter:** open `docs/tests/StudyMatch.jmx`, or run the baseline and the load test from the command line:

```powershell
jmeter -n -t docs/tests/StudyMatch.jmx -Jusers=1 -Jrampup=1 -Jloops=100 -l baseline.jtl
jmeter -n -t docs/tests/StudyMatch.jmx -Jusers=50 -Jrampup=5 -Jloops=200 -l load.jtl
```

### GitHub Actions

Pull requests into `main` and pushes to `main` run the Maven tests, generate JaCoCo coverage, build the frontend and scan the repository with DrogonSec. Download the JUnit, build, coverage and SARIF artifacts from the workflow run. For pull requests from forks, the scan report is available as an artifact.

The page of each "Build and tests" run shows a summary with the number of JUnit tests and the line and branch coverage. The built frontend (`frontend/dist`) is kept as an artifact.

The job "API tests (Postman collection)" starts MySQL and the packaged backend and runs `docs/tests/StudyMatch.postman_collection.json` with Newman. A failed assertion fails the job.

To enable the backend analysis in SonarQube Cloud, import the repository, select CI-based analysis, and add `SONAR_TOKEN` as a repository Actions secret. Add `SONAR_ORGANIZATION` and `SONAR_PROJECT_KEY` as repository Actions variables using the keys shown in SonarQube Cloud. The analysis uses the JaCoCo report from Maven and runs for same-repository pull requests, pushes to `main` and manual runs.

## Configuration

| Variable | Default / meaning |
|---|---|
| DB_PORT | 3308; changing this does not change the Compose port mapping |
| DB_URL | Full MySQL JDBC URL, overriding the default URL |
| DB_USERNAME / DB_PASSWORD | Local database account from docker-compose.yml |
| SERVER_PORT | 8080 |
| FRONTEND_ORIGIN | http://localhost:5173; must match the browser origin |
| SESSION_COOKIE_SECURE | false for local HTTP; session cookie secure attribute |
| DEMO_DATA | true; enables creation of initial demo accounts and the sample dataset |
| VITE_API_URL | http://localhost:8080/api; frontend build/dev setting |

Set backend variables in its terminal before starting Maven. Frontend variables may be set in frontend/.env.local; restart Vite after a change. Do not commit private environment files.

## Manual verification

1. Sign in as administrator and register a student and a teacher. Search by their generated number and edit their data. A student without entry grade, or with an entry grade outside 100–200, is refused.
2. Enrol the active student in course units, record results and open the student profile. Change a grade and reload the profile to observe recalculation.
3. Compare the profiles of the demo students 40001 (area averages), 40013 (university average in "Sistemas de Informação e Engenharia de Software") and 40019 (entry grade only).
4. Check the area detail, password change, account access state and ownership restrictions for photos.
5. In "Plano de estudos", check that "Engenharia de Software" has the default teacher and assign a teacher to another course unit.
6. Sign in as teacher (23456): open "Formar grupos", create a context for "Engenharia de Software" and generate the groups. With the 23 demo students the result is 5 + 5 + 5 + 4 + 4. Check the averages and the explanation, generate again (a confirmation is asked) and publish.
7. Sign in as the student 40001 (password `students`) and open "Os meus grupos": the group and the names of the members appear, without grades or averages.
8. Restart the backend with the same MySQL volume and confirm that the groups are still there.

The review must report the checks actually performed. These instructions do not claim that a clean-clone check, browser review or MySQL verification has already been completed by the team.

## Stop

Use Ctrl+C in the frontend/backend terminals and docker compose down at the root. The database volume is retained. If a port is occupied, identify the existing process/container before changing configuration or stopping it.
