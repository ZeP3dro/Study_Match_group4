# StudyMatch v1.0.0 — Release Notes

Text for the GitHub Release `v1.0.0` (Sprint 3 brief, section 15). The full history is in [CHANGELOG.md](../CHANGELOG.md).

## Build verification

On 6 December 2026, a fresh clone of `main` at `bec981805448629e27c2d067b2b7e44c0f3aca9d` with only the six proposed issue #86 files applied passed the following checks:

- JDK 21, `./mvnw clean test package`: 165 tests passed, with no failures or errors; `studymatch-backend-1.0.0.jar` was generated.
- Node.js 22, `npm ci` followed by `npm run build`: production frontend generated successfully.
- Backend and frontend versions are consistently `1.0.0`; all 20 relative links in the release documentation resolve.

The backend tests use H2. Startup of the packaged JAR against MySQL, browser verification and publication of the GitHub Release remain to be checked after integration.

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

- The entry grade is mandatory (100 to 200), so every student always has a score for group formation.
- Explicit JPA mapping in every entity.
- Group generation reads the enrolments of the whole class with one query instead of one per student.
- Continuous integration: every Pull Request is built, tested, measured (JaCoCo, SonarQube Cloud) and scanned (DrogonSec) by GitHub Actions, and the Postman collection runs against the packaged backend with MySQL.
- 165 automated JUnit tests (64 at the end of Sprint 2), a Postman collection and a JMeter test plan.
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

Requirements: JDK 21 with `JAVA_HOME` set, Node.js 20 or newer, Docker Desktop.

```powershell
git clone https://github.com/ZeP3dro/Study_Match_group4.git
cd Study_Match_group4
docker compose up -d

cd backend
if (!(Test-Path demo-local.properties)) { Copy-Item demo-local.properties.example demo-local.properties }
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
