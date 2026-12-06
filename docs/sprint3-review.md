# Sprint 3 Review — Plan

Preparation of the final demonstration (Sprint 3 brief, sections 16 and 17). Deadline: 6 December 2026.

## 1. Before the review

- [ ] Every Sprint 3 Pull Request is merged and the workflows "Build and tests" and "DrogonSec" are green on `main`.
- [ ] The release `v1.0.0` is published ([release notes](release-notes-v1.0.0.md)).
- [x] Final full-main evidence is saved in [quality-report.md](quality-report.md), section 9: 170 tests, 78.8% lines, 73.2% branches and zero open SonarQube issues. Earlier quality/performance/security evidence is retained as history.
- [x] PR #115 is merged; the main API job verified packaged-backend demo startup without a manual credentials-file copy.
- [ ] Clean clone on the demonstration computer: `docker compose up -d`, `.\mvnw.cmd clean test package`, backend and frontend running.
- [ ] Use a separate, disposable demo database for rehearsal; do not delete an existing working volume. Demo credentials load automatically, but existing passwords/data are preserved.
- [ ] Postman with the collection imported; JMeter with the test plan open; SonarQube Cloud and the last GitHub Actions run open in the browser.
- [x] Review issues #16 and #46 are closed.
- [ ] Close the Sprint 1 and Sprint 2 milestones: both currently have zero open issues but remain open in GitHub.

## 2. Demonstration script

Presentation allocation for rehearsal: the presenters alternate and each member presents at least two points. This is the delivery plan, not a record that the presentation already took place.

| # | Point of the brief | What is shown | Where | Presenter | Time |
|---|---|---|---|---|---|
| 1 | Student profile | Sign in as student 40001. "O meu perfil" and the detail of an area: each course unit, its ECTS, grade and weight. | Frontend | Hugo Pereira | 2 min |
| 2 | Cold start | Compare 40001 (area average), 40013 (university average in "Sistemas de Informação e Engenharia de Software") and 40019 (entry grade ÷ 10). As administrator, record a grade for 40019 and reload the profile. | Frontend | Pedro Nobre | 2 min |
| 3 | Group formation | Sign in as teacher 23456. "Formar grupos" → context for "Engenharia de Software" → generate: 23 students give 5 + 5 + 5 + 4 + 4. Explain the strategy with [matching-strategy.md](matching-strategy.md). If the lecturer changes data (a grade, a suspended student, a new enrolment), generate again and show what changed. | Frontend | Rodrigo Miguel | 4 min |
| 4 | Team creativity | "Porque estes grupos?": area used, class average, difference of each group, score source of each student. Publish, sign in as 40001 and open "Os meus grupos": names only, plus "Porque estamos juntos?". | Frontend | José Pinto | 3 min |
| 5 | JUnit | `.\mvnw.cmd clean test`: 170 tests in the latest saved evidence. Open `GroupGeneratorTest` (sizes for 2 to 30 students, the 23 students case) and `ScoredStudentTest` (three sources, current semester ignored). Show a Sprint 2 test that was updated and why. | Terminal, IDE | Hugo Pereira | 3 min |
| 6 | Postman | Run the collection: folder 4 (complete workflow) and folder 5 (group generation). Show the variables passing from one request to the next and the CSRF pre-request script. | Postman | Pedro Nobre | 3 min |
| 7 | JMeter | Baseline and load test of "Get generated groups": average, median, p95, throughput, error rate, and what changed between the two. | JMeter, [performance-report.md](performance-report.md) | Rodrigo Miguel | 3 min |
| 8 | Quality metrics | JaCoCo report (line and branch coverage of the matching classes) and SonarQube Cloud (complexity, duplication, maintainability). The most relevant problem found. | Browser, [quality-report.md](quality-report.md) | José Pinto | 3 min |
| 9 | Improvement | Before → problem → improvement → after: one query per student (12 and 26 queries) became one query for the class (4 and 4), with the test that proves it. Also the explicit JPA mapping. | IDE, [quality-report.md](quality-report.md) | Pedro Nobre | 2 min |
| 10 | Security | The ZAP alert that was analysed, and the manual tests: a student changing the id in the URL, a request without session, a teacher opening the context of another teacher. | Postman, [security-report.md](security-report.md) | José Pinto | 3 min |
| 11 | Final release | GitHub Release `v1.0.0`, [CHANGELOG.md](../CHANGELOG.md), the green workflow run, and the README instructions used in the clean clone. | GitHub | Hugo Pereira | 2 min |

Total: 30 minutes. Requirements for the demonstration: Java 21 and Node.js 22.12 or newer. UC22 peer reviews remain a known limitation; demonstrate UC20/UC21 only.

### If the lecturer changes the input

| Change | How to do it | What to expect |
|---|---|---|
| A student gets a new grade | Administrator → student record → record a grade in a course unit of last year | The score and maybe the source of that student change in the next generation. Grades of the current semester do not count. |
| A student leaves | Administrator → student record → status "Suspenso" | 22 eligible students: 5 + 5 + 4 + 4 + 4. |
| A student joins | Administrator → register student → enrol in "Engenharia de Software" this year | 24 eligible students: 5 + 5 + 5 + 5 + 4. The new student uses the entry grade. |
| Another course unit | Administrator → "Plano de estudos" → assign the teacher; teacher → new context | Groups balanced by the area of that course unit. A course unit without area is refused with a message. |

In every case the teacher has to confirm that the previous groups are replaced.

## 3. Slides

Slide outline; the actual deck remains a rehearsal deliverable. One slide per line. The application and the tools are shown live; the slides only frame them.

1. StudyMatch v1.0.0: team, sprint goal.
2. What was built in Sprint 3 (one diagram: context → eligible students → scores → groups → publication).
3. Matching strategy in one slide: the score, the sizes, the distribution rule, the 8 students example.
4. Team feature: what the teacher sees and what the student sees.
5. Testing pyramid: 170 JUnit tests, Postman collection, JMeter plan.
6. Performance: the results table and the conclusion.
7. Quality: the summary table and the most relevant problem.
8. Improvement: before and after.
9. Security: ZAP, manual tests, conclusions.
10. Process: issues, branches, Pull Requests, reviews, CI, contribution of each member.
11. Known limitations and what we would do next.

## 4. Deliverables checklist (section 16 of the brief)

| Deliverable | Where it is | State |
|---|---|---|
| **Product** | | |
| Final full-stack application | `backend/`, `frontend/` | Done |
| Automatic group generation | `GroupGenerator`, `GroupService`, teacher pages | Done |
| Implemented and documented matching strategy | [matching-strategy.md](matching-strategy.md) | Done |
| Persisted and consultable groups | `StudentGroup`, `GroupMembership`, `GET /grouping-contexts/{id}/groups` | Done |
| Team-specific extension | Explanation of the groups (UC21) | Done |
| **Functional testing** | | |
| Updated JUnit 5 tests | `backend/src/test` (170 tests in the latest saved evidence) | Done |
| Regression tests from previous sprints | Sprint 2 tests kept; changes justified in [quality-report.md](quality-report.md), section 5 | Done |
| **Integration testing** | | |
| Exported Postman collection with assertions | [tests/StudyMatch.postman_collection.json](tests/StudyMatch.postman_collection.json) | Done; 65 assertions pass with Newman |
| Complete multi-request workflow | Folder "4 - Complete workflow" | Done |
| **Performance** | | |
| JMeter test plan | [tests/StudyMatch.jmx](tests/StudyMatch.jmx) | Done |
| Baseline and load-test results | [performance-report.md](performance-report.md) | Done (MySQL and H2) |
| Analysis of average, median, p95, throughput, error rate | [performance-report.md](performance-report.md) | Done |
| **Quality metrics** | | |
| JaCoCo coverage report | `./mvnw clean verify`; [tests/evidence/jacoco-final-main.csv](tests/evidence/jacoco-final-main.csv) | Done: 78.8 % lines, 73.2 % branches (final main; historical CSV retained) |
| SonarQube analysis | Step of the workflow "Build and tests" | Final full-main and historical baseline/PR evidence saved |
| Line and branch coverage, complexity, duplication, maintainability | [quality-report.md](quality-report.md) | Done; full-project before/final comparison in section 9 |
| Team-selected metric | Number of automated tests, [quality-report.md](quality-report.md) section 5 | Done |
| **Quality improvement** | | |
| Two improvements, one of maintainability/design | [quality-report.md](quality-report.md) section 6 | Done; query measurements, regression tests and final full-main analysis saved |
| **Security** | | |
| OWASP ZAP scan | [security-report.md](security-report.md) | Done |
| Manual security-oriented API test | [security-report.md](security-report.md) | Done |
| Analysis of relevant findings | [security-report.md](security-report.md) | Done (ZAP, manual tests and Drogonsec) |
| **Project management** | | |
| Issues, branches, Pull Requests, reviews | GitHub, milestone "Sprint 3" | In progress |
| Evidence of individual participation | Assignees of the issues, authors of the Pull Requests and reviews | In progress |
| **Final release** | | |
| Reproducible build | Maven wrapper, README, workflow "Build and tests" | Done |
| v1.0.0 release and release notes | [release-notes-v1.0.0.md](release-notes-v1.0.0.md) | Text ready; release TODO |
| CHANGELOG.md | [../CHANGELOG.md](../CHANGELOG.md) | Done |
