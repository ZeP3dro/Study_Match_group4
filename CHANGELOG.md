# Changelog

Main evolution of StudyMatch over the three sprints. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Added
- UC09: the teacher of a course unit lists its students and records or corrects grades. A lower grade needs an explicit correction.
- UC22: peer reviews between the members of a published group, with a review period defined by the teacher, anonymous results in the group page and in the profile, and the rule of at least 3 reviews.
- JUnit: `TeacherGradeApiTest` and `PeerReviewApiTest`. The suite has 223 tests (0 failures).
- Postman: folders 6 (UC09) and 7 (UC22). The collection has 121 assertions (0 failures with Newman).

### Known limitations
- Credited course units (UC10) and the teacher view of the student profile (UC14) are not implemented.
- The results of v1.0.0 in the reports (test counts, coverage, performance, security) were not changed and do not include this code.

## [1.0.0] — 2026-12-06 — Sprint 3: group formation, quality and final release

### Added
- **Teachers and course units (UC07).** The administrator assigns one teacher to each course unit per academic year, in the study plan page. Teachers have the page "As minhas UC".
- **Grouping context (UC17).** A teacher creates a context (activity name) for a course unit they teach and sees the eligible students: active students enrolled in the course unit that academic year.
- **Automatic group generation (UC18).** Groups of 4 or 5 students whenever possible (23 → 5 + 5 + 5 + 4 + 4), balanced so that each group's average is close to the class average. The strategy is described in [docs/matching-strategy.md](docs/matching-strategy.md).
- **Group score with cold start.** Area average → university average → entry grade ÷ 10, using only course units taken before the current semester. The score and its source are stored with each group member.
- **Stored groups.** Generated groups are saved and can be consulted later. Generating again needs confirmation.
- **Review and publish (UC19).** The teacher sees each group's average and its difference to the class average, and publishes the groups.
- **My group (UC20).** A student sees their published group and the names of the other members, never grades, scores or averages.
- **Explanation of the groups (UC21, team feature).** The teacher sees the knowledge area used, the class average, where each score comes from and whether the groups are balanced. The student sees the area and whether the groups are balanced.
- **Demo dataset.** 23 students with the three score sources, created at start-up for the demonstration, Postman and JMeter.
- **Quality and delivery.** GitHub Actions workflow (build and tests on every Pull Request), JaCoCo coverage report, SonarQube Cloud configuration, Postman collection, JMeter test plan, and the quality, performance and security reports in `docs/`.

### Final verification
- Java 21 and Node.js 22.12 or newer are the documented classroom build requirements.
- Final integrated main: 170 JUnit tests (earlier #83 verification: 165), 78.8% line coverage, 73.2% branch coverage, 65 Postman assertions and 6 frontend CSP tests; SonarQube Quality Gate OK with zero open issues. Historical snapshots remain in `docs/tests/evidence/`.

### Fixed
- Automatic loading of public demo credentials after cloning, from the repository root or `backend`, including the shared IntelliJ run configuration (#114, #115). No manual properties-file copy is required.
- Demo accounts are controlled by demo mode; external/local credentials and environment overrides take precedence. Existing passwords are not reset, and the public demo properties are not bundled in the JAR.
- Frontend dependency security updates and a CSP with isolated development nonces and a stricter production policy (#113).
- Null-average handling for empty generated groups (#83).

### Changed
- **The entry grade is mandatory and goes from 100 to 200** (it was optional, 0 to 200). Every student now always has a score, so nobody is left out of the groups.
- Every JPA entity has an explicit mapping (`@Column`, `@JoinColumn`, unique constraints in `@Table`). The database schema did not change.
- Group generation reads the enrolments of the whole class with one query instead of one query per student.
- The teacher's home page is "As minhas UC" instead of "A minha conta".
- The backend version is 1.0.0.

### Known limitations
- Transferred students with credited course units are not supported (UC10).
- Grades are recorded by the academic administrator, not by the teacher (UC09 as in Sprint 2).
- Peer reviews (UC22) are not implemented, so the student group page does not show them.
- Groups cannot be adjusted by hand after the generation; the teacher can only generate them again.
- Only one knowledge area (the area of the course unit) is used to balance the groups.
- Students stored before 1.0.0 without an entry grade must be edited by the administrator before they can be saved again.

## Sprint 2 — 2026-10-20 — student profile and cold start (no version tag)

### Added
- Sign-in with a server session, roles (student, teacher, academic administrator) and CSRF protection.
- Student and teacher management by the administrator, with generated numbers, institutional emails and initial passwords.
- Study plan management: course units, ECTS limits per curricular year and option groups.
- Knowledge areas and assignment of course units to areas.
- Enrolments and grades, with the limits of 42 ECTS per semester and 75 per academic year.
- Academic record and student profile: one score per knowledge area and the university average, weighted by ECTS.
- Cold start: area average, then university average, then entry grade ÷ 10.
- Team feature: contribution of each course unit to the area average.
- Profile photo, password change and account activation.
- JUnit 5 tests of the domain rules and of the API.

## Sprint 1 — 2026-10-11 — foundation (no version tag)

### Added
- Team workflow, coding conventions and Definition of Done.
- Technology stack: Spring Boot, React with Vite, MySQL.
- Use-case model (UC01 to UC22), domain model and architecture.
- Backend and frontend skeletons, database configuration and a first end-to-end interaction.
- README with setup instructions.
