# Quality Report — JaCoCo and SonarQube

Sprint 3, sections 9 to 11. Measurements collected on 5 December 2026 for #82.

The reference revision is `01c3590576dcbeafd2f43dee8463861e874544f8`, before the source improvement in #83. SonarQube analysed it at 20:40:03 UTC. JaCoCo was then run locally with the eight tests added by #82. The tables identify which stage each measurement represents.

## 1. Collection and evidence

| Tool | Execution | Evidence |
|---|---|---|
| JaCoCo 0.8.13 | `./mvnw clean verify` in `backend/` | `backend/target/site/jacoco/index.html`, `jacoco.xml`, `jacoco.csv` and the Actions artifact `backend-build-and-coverage` |
| SonarQube Cloud | The `Build and tests` workflow runs on same-repository PRs, pushes to `main` and manual dispatch. | [Dashboard](https://sonarcloud.io/dashboard?id=ZeP3dro_Study_Match_group4) and [saved reference results](tests/evidence/sonarqube-before-83.json) |
| JUnit | Maven Surefire during `verify` | `backend/target/surefire-reports/TEST-*.xml` and the `junit-reports` artifact |

The existing `.github/workflows/build.yml` supplies automatic and manual analysis. Its scanner uses the repository's `SONAR_TOKEN`, `SONAR_ORGANIZATION` and `SONAR_PROJECT_KEY`. Public organisation and project keys are also in `backend/pom.xml`. The token is an Actions secret.

JaCoCo sets `jacocoArgLine`. Surefire uses `@{jacocoArgLine}` together with the Mockito agent. Maven's `verify` phase writes the report.

The reference [Actions run 47566540023](https://github.com/ZeP3dro/Study_Match_group4/actions/runs/47566540023) supplies the pre-test reports. Coverage before the eight tests is retained in [jacoco-before-82.csv](tests/evidence/jacoco-before-82.csv). The local report after the tests is [jacoco.csv](tests/evidence/jacoco.csv).

## 2. Quality summary

| Metric | Result | Interpretation |
|---|---|---|
| Line coverage | **78.7%**, 1573 of 2000 lines, JaCoCo after the #82 tests | Increased from 77.8%. Added coverage exercises the option-group rules of the study plan. |
| Branch coverage | **72.8%**, 338 of 464 branches, JaCoCo after the #82 tests | Increased from 66.4%. Matching has 100% branch coverage. Older service classes still have coverage gaps. |
| Cyclomatic complexity | **940**, SonarQube reference. Highest file is `CourseUnit.java` at **34**. `GroupGenerator.java` is **21**. | Validation rules and the number of methods explain the class totals. Matching has small methods with distinct responsibilities. |
| Duplicated lines | **0.0%**, **0 duplicated blocks**, SonarQube reference | No duplicated blocks were detected under the active analysis configuration. Group scoring reuses the profile rules. |
| Maintainability issues | **0 code smells**, rating **A**, SonarQube reference | Reliability and security findings still need explicit decisions, recorded in section 6. |
| Team-selected metric | **161 tests in 20 classes**, 0 failures, 0 errors, 0 skipped | Sprint 2 had 64 tests in 8 classes. Interpret this count together with coverage of business rules. |
| Quality Gate | **Failed on the reference `main` revision** | Reliability and security ratings fail. The baseline has 1 open bug and 4 open vulnerabilities. |

Before the new tests, SonarQube reported line coverage 77.8%, branch coverage 66.4% and combined coverage 75.6%. Its combined metric includes lines and conditions. The first two summary rows use the newer local JaCoCo report.

## 3. Coverage and decisions

The table below is generated from the JaCoCo CSV after `StudyPlanOptionGroupTest` was added.

| Class | Business rule | Line coverage | Branch coverage |
|---|---|---|---|
| `StudentProfile` | Profile | 100.0% | 75.0% |
| `AreaScore` | Cold start | 91.7% | 83.3% |
| `AcademicRecord` | Grades and ECTS | 100.0% | 91.7% |
| `ScoredStudent` | Semester filtering and group score | 100.0% | No branches |
| `GroupGenerator` | Group sizes and assignment | 100.0% | 100.0% |
| `ProposedGroup` | Capacity and score totals | 100.0% | 100.0% |
| `GroupBalance` | Group explanation | 100.0% | 100.0% |
| `GroupingContext` | Context and publication rules | 95.5% | 86.4% |
| `GroupService` | Generation and persistence | 100.0% | 100.0% |
| `GroupingContextService` | Ownership and eligibility | 100.0% | 100.0% |
| `Student` | Entry grade and status | 90.3% | 70.0% |
| `CourseUnitEnrolment` | Enrolments and grades | 87.2% | 73.5% |
| `StudyPlan` | Option groups and ECTS limits | 90.5% | 94.4% |
| `CourseUnit` | Course-unit validation | 95.8% | 75.0% |

`StudyPlan` was the important weak point, with 59.5% line and 38.9% branch coverage. No existing test exercised an optional course unit. Eight new tests check that an option group counts once towards 60 ECTS, distinct groups both count, alternatives share ECTS and semester, and an option-group name is required. Coverage reached 90.5% of lines and 94.4% of branches. `CourseUnit` branch coverage rose from 50.0% to 75.0%.

The profile and cold-start classes have strong coverage. Remaining profile branches include the former missing-entry-grade path. All three group-score sources and current-semester exclusion are exercised. `GroupGenerator`, `ProposedGroup` and `GroupBalance` have 100% line and branch coverage. We accept their current test coverage. `GroupingContext` also has DTO validation for the activity-name length.

| Remaining weak code | Measured coverage | Decision |
|---|---|---|
| `CourseUnitService` | 17.8% lines, 0% branches | Add service/API scenarios in a later testing change. Its domain validation is exercised through `CourseUnit` and `StudyPlan`. |
| `KnowledgeAreaService` | 14.8% lines, 0% branches | Record as a remaining service-test gap. |
| `AccountService` | 19.2% lines, 0% branches | Record as a remaining account-operation test gap. |

## 4. Complexity

These are SonarQube reference measurements. File totals include all methods in a class.

| Class/file | Cyclomatic complexity | Cognitive complexity |
|---|---|---|
| `CourseUnit` | 34 | 14 |
| `CourseUnitEnrolment` | 27 | 15 |
| `GroupingContext` | 27 | 10 |
| `StudyPlan` | 27 | 21 |
| `GroupGenerator` | 21 | 16 |
| `ProposedGroup` | 9 | 1 |
| `ScoredStudent` | 6 | 0 |
| `GroupBalance` | 11 | 9 |
| `GroupService` | 14 | 3 |
| `GroupingContextService` | 8 | 2 |

`CourseUnit` has the highest file total. Its `update` method checks the name, ECTS, semester, optional-course type and option-group name, then asks `StudyPlan` to check the yearly limit. The class also has accessors and relationship helpers. Each validation has a specific error message. We accept its structure with the improved validation coverage.

`StudyPlan.checkCanAccommodate` deserves closer review. One loop handles edited-unit exclusion, curricular-year selection, option-group compatibility, deduplication and the 60 ECTS sum. Its file has cognitive complexity 21. The new tests protect those decisions. A future refactoring could separate option-group compatibility from the total calculation and keep the tests passing.

`GroupGenerator` calculates group sizes, sorts students and assigns each to a group with a free place. Its methods have bounded responsibilities and the matching branches are fully covered. We accept the algorithm's structure. Database access around generation is the performance-review target for #83.

## 5. Duplication

SonarQube reports **0.0% duplicated lines and 0 duplicated blocks** for the reference revision. The analysed scope is the Java backend under the active project configuration.

DTOs share a fields/constructor/getters pattern, and registered-student and registered-teacher responses have similar shapes. The scanner detected no duplicated blocks requiring action. Group scoring calls `StudentProfile.calculate`, keeping the cold-start cascade in one place. We retain that reuse and propose no duplication-driven change in #82.

## 6. Maintainability and relevant findings

SonarQube reports **0 open maintainability code smells and rating A**. The reference has one reliability issue and four security findings. Their classifications are recorded separately below.

| Finding and source | Why it matters | Decision | Action |
|---|---|---|---|
| Manual review of `StudyPlan.checkCanAccommodate`, supported by cognitive complexity 21 | Option-group compatibility and the yearly sum share a loop. A change could break ECTS limits. | Prioritise regression coverage before refactoring. | Added eight option-group tests in #82. Keep a later simplification under review. |
| SonarQube `javabugs:S2259`, `GroupingMapper.java` line 57, open bug | Subtracting averages can dereference a missing average. An empty group's domain representation returns a null average. | Review the need for a guard or an invariant with a regression test. | Recorded for the #83 quality review. Issue key `AaJGggfa0J236qz7DfyL`. |
| SonarQube `java:S2068` and `java:S6437`, four findings in `DemoDataInitializer` and `DefaultAccountService` | Fixed development passwords are visible in source code. | Review explicitly as demonstration-account risks. | Carry the findings into #84 and record the deployment decision there. |

The reference Quality Gate failed reliability and security conditions. Its maintainability, new-code coverage and duplication conditions passed. The baseline JSON preserves the conditions and all five issue records. Findings require review of execution paths and the intended deployment.

## 7. Team metric and regression tests

The selected metric is the number of automated tests, including parameterized invocations. It is reproducible from Surefire XML and the Maven summary. It shows growth in regression protection when read alongside coverage and the rules exercised.

| Stage | Classes | Tests | Failures/errors/skipped |
|---|---|---|---|
| Sprint 2 | 8 | 64 | 0 / 0 / 0 |
| Reference `main` before #82 | 19 | 153 | 0 / 0 / 0 |
| With the #82 tests | 20 | 161 | 0 / 0 / 0 |

The local `./mvnw clean verify` run finished on 5 December 2026 at 20:47:31 UTC with 161 passing tests. All eight additions are in `StudyPlanOptionGroupTest`.

| Sprint 2 test updated | Change | Reason |
|---|---|---|
| `StudentTest` | Accepted entry-grade boundaries became 100 and 200, rejected boundaries 99 and 201. | #69 made the entry grade required in that range. |
| `StudentProfileTest` | The missing-grade scenario was replaced by a profile with a required entry grade. | The current domain requires the entry grade. |
| Profile and API fixtures | Previously missing entry grades were replaced with valid values. | Fixtures must satisfy the current registration rule. |

## 8. Improvements evidenced so far

### Explicit JPA mapping, issue #70

| Step | Evidence |
|---|---|
| Problem | Fields and relationships relied on implicit Hibernate column names and nullability. |
| Evidence | The Sprint 2 model contained 11 persisted fields without `@Column` and five relationships without `@JoinColumn`. |
| Modification | Explicit `@Column`, `@JoinColumn`, `@PrimaryKeyJoinColumn` and table uniqueness declarations. |
| Verification | [PR #95](https://github.com/ZeP3dro/Study_Match_group4/pull/95) passed 80 tests. Its isolated MySQL 8.0 check created 12 tables, loaded 24 students and two teaching assignments, and confirmed `entry_grade` as `NOT NULL`. Later grouping entities have their own explicit mappings. |

### Coverage of option-group rules, issue #82

| Step | Evidence |
|---|---|
| Problem | Optional-course rules had weak regression coverage. |
| Evidence | `StudyPlan` had 59.5% line and 38.9% branch coverage. |
| Modification | Added eight tests in `StudyPlanOptionGroupTest`. |
| Verification | `StudyPlan` reached 90.5% line and 94.4% branch coverage. The project reached 161 passing tests. |

## 9. Baseline for #83

| Measure | Reference `main` before #82 | After #82 tests, local JaCoCo |
|---|---|---|
| Tests | 153 | 161 |
| Line coverage | 77.8% | 78.7% |
| Branch coverage | 66.4% | 72.8% |
| `StudyPlan` branch coverage | 38.9% | 94.4% |

The SonarQube reference is saved in `tests/evidence/sonarqube-before-83.json`. It records complexity 940, duplication 0.0%, maintainability code smells 0, reliability bugs 1, vulnerabilities 4 and a failed Quality Gate. After #83 changes source code, collect the same measures again, identify the analysed commit and add the comparison. The later comparison belongs to the source change's validation.
