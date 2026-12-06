# StudyMatch v1.0.0 — Release Notes

Text for the GitHub Release `v1.0.0` (Sprint 3 brief, section 15). The full history is in [CHANGELOG.md](../CHANGELOG.md).

## Final build verification

The integrated application at `7d0ed25161dab0816cf958a1076691eeb4047298`, including the already merged PR #115, passed [main workflow 47714705756](https://github.com/ZeP3dro/Study_Match_group4/actions/runs/47714705756):

- Java 21, Maven clean verify: **170 JUnit tests**, no failures, errors or skipped tests; `studymatch-backend-1.0.0.jar` generated.
- Node.js 22 in CI (documented requirement: **22.12 or newer**): frontend production build and **6 CSP tests** passed.
- MySQL 8.0 with the packaged backend: startup using the public demo configuration without a manual local-file copy, followed by **65 passing Postman assertions**.
- **78.8% line / 73.2% branch coverage**; final full-main SonarQube analysis: **0 open issues**, Quality Gate **OK**; DrogonSec passed.
- Backend and frontend versions are **1.0.0**. Final metrics and original evidence are linked in [quality-report.md](quality-report.md), section 9.

The release tag includes the final documentation commit on top of this application revision. Its own PR/main checks must pass before publication. Browser rehearsal on the demonstration computer is a separate manual check and is not claimed by the automated results.

### Historical build verification (#86)

The earlier fresh-clone verification on 6 December at `bec981805448629e27c2d067b2b7e44c0f3aca9d` with the six #86 files applied had **165 tests**, a successful frontend build and 20 valid documentation links. Those were intermediate results, not the final 170-test totals. The original #83 snapshots and their 78.7%/73.0% coverage remain preserved.

## How to publish the release

After every Sprint 3 Pull Request is merged into `main` and the workflows "Build and tests" and "DrogonSec" are green:

1. GitHub → Releases → **Draft a new release**.
2. Tag: `v1.0.0`, target: `main`. Title: `StudyMatch v1.0.0`.
3. Paste the text below (from "What is StudyMatch" to the end).
4. Attach `studymatch-backend-1.0.0.jar`, downloaded from the artifact `backend-build-and-coverage` of the last "Build and tests" run on `main`.
5. Publish.

---

## What is StudyMatch

StudyMatch forms balanced student groups for the course units of the Computer Engineering degree, using the academic profile of each student.

## Implemented functionality

**Accounts and roles**
- Sign-in for students, teachers and the academic administrator, each with their own menu and permissions.
- Password change, profile photo, and activation or deactivation of accounts by the administrator.

**Academic data (administrator)**
- Students and teachers, with generated numbers and institutional emails.
- Study plan with course units, ECTS limits and option groups.
- Knowledge areas and the area of each course unit.
- Enrolments and grades, with the ECTS limits per semester and per academic year.
- Assignment of a teacher to each course unit.

**Student profile and cold start (student)**
- Academic record and profile with one score per knowledge area, weighted by ECTS.
- Cold start for areas without grades: university average, then entry grade ÷ 10.
- Contribution of each course unit to the average of its area.

**Group formation (teacher)**
- Grouping contexts for the course units the teacher teaches, with the list of eligible students.
- Automatic generation of balanced groups of 4 or 5 students.
- Stored groups, regeneration with confirmation, review of the averages and publication.
- Explanation of the groups: area used, class average, group averages and where each score comes from.

**Groups (student)**
- Each student sees their published group and the names of the other members, never grades or averages of colleagues.

## Relevant improvements in this version

- Automatic demo startup after cloning: the public `backend/demo-local.properties.example` is loaded from the repository root or backend directory, with optional local/environment overrides. No manual credentials-file copy is required; the shared IntelliJ backend configuration also works.
- Demo mode controls initial demo-account creation and the sample dataset. Existing passwords are preserved; the public example is not included in the packaged JAR, so running it outside the repository needs explicit credentials when creating demo accounts.
- Updated frontend dependencies and CSP verification for development and production. Java 21 and Node.js 22.12+ are required for the documented build.


- The entry grade is mandatory (100 to 200), so every student always has a score for group formation.
- Explicit JPA mapping in every entity.
- Group generation reads the enrolments of the whole class with one query instead of one per student.
- Continuous integration: every Pull Request is built, tested, measured (JaCoCo, SonarQube Cloud) and scanned (DrogonSec) by GitHub Actions, and the Postman collection runs against the packaged backend with MySQL.
- 170 automated JUnit tests (64 at the end of Sprint 2; 165 at the intermediate #83 stage), a Postman collection and a JMeter test plan.
- Quality, performance and security reports in `docs/`.

## Known limitations

- Transferred students with credited course units are not supported.
- Grades are recorded by the academic administrator, not by the teacher.
- Peer reviews between group members are not implemented.
- Groups cannot be adjusted by hand after the generation; they can only be generated again.
- Groups are balanced by one knowledge area only (the area of the course unit).
- The application supports a single degree (Computer Engineering).
- The default accounts and the demo dataset use known passwords and are meant for development and demonstration only.

## How to run

Requirements: JDK 21 with `JAVA_HOME` set, Node.js 22.12 or newer, Docker Desktop.

```powershell
git clone https://github.com/ZeP3dro/Study_Match_group4.git
cd Study_Match_group4
docker compose up -d

cd backend
.\mvnw.cmd clean test package
.\mvnw.cmd spring-boot:run
```

In another terminal:

```powershell
cd frontend
npm.cmd ci
npm.cmd run dev
```

Open http://localhost:5173.

| Role | Number | Password |
|---|---|---|
| Academic administrator | 12345 | admin |
| Teacher | 23456 | teacher |
| Student | 34567 | students |
| Demo students | 40001 to 40023 | students |

The complete instructions, the configuration variables and the way to run the Postman collection and the JMeter plan are in the [README](../README.md).
