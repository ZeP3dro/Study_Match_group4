# Quality Report — JaCoCo and SonarQube

Sprint 3, sections 9–11. **Final full-main results are in section 9.** Sections 1–8 preserve the measurements and interpretation collected on 5 December 2026 for #82/#83, including limitations that applied at that time. Their pending-main statements are historical; section 9 closes that comparison without overwriting the original snapshots.

## 1. Collection and evidence

| Stage | Revision and scope | Evidence |
|---|---|---|
| Earlier #82 reference, before the option-group tests | `01c3590576dcbeafd2f43dee8463861e874544f8`, full `main` | [Original SonarQube snapshot](tests/evidence/sonarqube-before-83.json), [JaCoCo before #82](tests/evidence/jacoco-before-82.csv) |
| Immediately before #83, including #70, #82 and #84 | `3d37b0686a3f148a8e95d0459d64f2a148f486c0`, full `main` | [SonarQube before #83](tests/evidence/sonarqube-main-before-83.json), [JaCoCo before #83](tests/evidence/jacoco-before-83.csv) |
| After the #83 source changes | `5203a546a85ce81ebc80d0192720bf83f8466e52`, local JUnit/JaCoCo and PR #109 analysis at 2026-12-05T22:37:42+0000 | [JUnit totals](tests/evidence/junit-summary-83.json), [JaCoCo after](tests/evidence/jacoco.csv), [SonarQube PR snapshot](tests/evidence/sonarqube-pr-109.json) |

The existing **Build and tests** workflow performs Maven/JUnit, JaCoCo and SonarScanner for Maven 5.5.0.6356, plus frontend and Postman jobs. The before run is [47573660382](https://github.com/ZeP3dro/Study_Match_group4/actions/runs/47573660382). After the source changes, [47577220532](https://github.com/ZeP3dro/Study_Match_group4/actions/runs/47577220532) passed backend/coverage, frontend and all 65 Postman assertions against MySQL 8.0. [PR #109](https://github.com/ZeP3dro/Study_Match_group4/pull/109) repeats the same checks. A later documentation commit does not change the analysed application/test sources.

**Scope limitation:** the feature-branch scanner accepted the report, but the organisation's SonarQube plan returns HTTP 403, "Organization is not allowed to access data from non main branches", for its measures/issues API. The PR analysis is accessible, but issue counts and its gate concern newly introduced findings. It cannot prove that all existing main-branch findings disappeared. The full-project after comparison must be collected from the automatic `main` analysis after this PR is merged; it has not been merged as part of this delivery.

| Tool | How to run | Output |
|---|---|---|
| JUnit 5 / JaCoCo 0.8.13 | `./mvnw clean verify` in `backend/`, Java 21; local H2 test profile | `target/surefire-reports/TEST-*.xml`; `target/site/jacoco/index.html`, `jacoco.xml`, `jacoco.csv` |
| SonarQube Cloud | Existing workflow on PRs, pushes to `main`, or manual dispatch | [Project](https://sonarcloud.io/dashboard?id=ZeP3dro_Study_Match_group4), saved API snapshots above |
| API regression | Existing Actions job starts MySQL 8.0 and runs Newman | Postman job and backend log in Actions |

JaCoCo sets `jacocoArgLine`; Surefire combines it with the Mockito agent and Maven's `verify` phase writes the report. The workflow supplies `SONAR_TOKEN` as a secret and the public organisation/project variables. JaCoCo CSV counts bytecode lines; SonarQube combined coverage includes lines and conditions, so those results are labelled separately.

## 2. Quality summary

| Metric | Result | Interpretation |
|---|---|---|
| Line coverage after #83, JaCoCo | **78.7%**, 1583/2011 lines | Previously 78.7%. New implementation lines and regression tests were added together, leaving the rounded percentage almost unchanged. |
| Branch coverage after #83, JaCoCo | **73.0%**, 346/474 branches | Previously 72.8%. Matching remains fully covered; empty-group paths are now tested. |
| Cyclomatic complexity, latest accessible full SonarQube analysis | **940**, highest file `CourseUnit.java`: **34**, `GroupGenerator.java`: **21** | This is the before-#83 reference. PR complexity **41** covers only changed files; their matched baseline total is **34**. The project and PR totals have different scopes. |
| Duplicated lines | Full baseline **0.0%**, 0 blocks; PR reports **0.0%** | No detected duplication in the baseline or newly introduced PR code. |
| Maintainability issues | Full baseline **0 code smells**, rating **A**; PR **0 new smells** | No warning was suppressed. Review still identified a useful design/database-access improvement. |
| Team-selected metric | **165 tests in 22 classes**, 0 failures/errors/skipped | Four tests added to the 161-test baseline, including query-growth and empty-group regressions. |
| Reliability / security / Quality Gate | Full baseline: **1 bug, 4 vulnerabilities, 0 hotspots, ERROR**. PR: **0 new bugs, 0 new vulnerabilities, 0 hotspots, OK** | The scopes differ. The null-average correction is reproduced and verified by tests; the full-project bug count/gate must be rechecked after merge. Existing demonstration-password findings remain unresolved. |

## 3. Coverage and decisions

| Class | Line coverage after #83 | Branch coverage after #83 |
|---|---|---|
| `StudentProfile` | 100.0% | 75.0% |
| `AreaScore` | 91.7% | 83.3% |
| `AcademicRecord` | 100.0% | 91.7% |
| `ScoredStudent` | 100.0% | No branches |
| `GroupGenerator` | 100.0% | 100.0% |
| `ProposedGroup` | 100.0% | 100.0% |
| `GroupBalance` | 96.2% | 93.8% |
| `GroupingContext` | 95.5% | 86.4% |
| `GroupingMapper` | 100.0% | 75.0% |
| `GroupService` | 100.0% | 100.0% |
| `GroupingContextService` | 100.0% | 100.0% |
| `Student` | 90.3% | 70.0% |
| `CourseUnitEnrolment` | 87.2% | 73.5% |
| `StudyPlan` | 90.5% | 94.4% |
| `CourseUnit` | 95.8% | 75.0% |

Profile/cold-start tests exercise weighted averages, repeated units and fallback sources. `ScoredStudentTest` and the API tests exercise all three score sources, semester exclusion and persisted score/source values. `GroupGenerator` and `ProposedGroup` retain 100% line and branch coverage, including size boundaries, duplicate students and assignment. We accept their current regression protection.

The #82 analysis identified `StudyPlan` at 59.5% line and 38.9% branch coverage. Eight `StudyPlanOptionGroupTest` cases raised these to 90.5% and 94.4%; `CourseUnit` branch coverage rose from 50.0% to 75.0%. The tests check the 60 ECTS limit, counting an option group once, distinct groups, compatible ECTS/semester and required group names.

| Remaining weak code | Measured coverage | Decision |
|---|---|---|
| `CourseUnitService` | 17.8% lines, 0% branches | Add service/API scenarios later; the domain validation is tested separately. |
| `KnowledgeAreaService` | 14.8% lines, 0% branches | Record a remaining service-test gap. |
| `AccountService` | 19.2% lines, 0% branches | Record a remaining account-operation gap. |

The new average guards include a missing class average alongside a populated group. The normal domain calculation cannot construct that combination. We retain the defensive guard and record the uncovered branch instead of adding an artificial state just to increase coverage.

## 4. Complexity, duplication and maintainability

These are full SonarQube **before-#83** measurements. File totals include all methods/accessors, not just one matching method.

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

`CourseUnit` has the highest file total. Its `update` method checks names, ECTS, semester, optional-course type and group names, then delegates the yearly limit to `StudyPlan`. Specific validation messages and the improved regression coverage make the current structure acceptable.

`StudyPlan.checkCanAccommodate` mixes edited-unit exclusion, curricular-year selection, option-group compatibility, deduplication and the 60 ECTS sum in one loop. Its cognitive complexity 21 deserves attention. We selected coverage before refactoring; extracting compatibility and ECTS counting remains a future option. `GroupGenerator` has separate size, ordering and assignment responsibilities, which we accept. The database reads surrounding generation were the #83 review target. The helper/null guards add structure and decisions; a lower SonarQube complexity total is not an objective or a measured outcome of this change.

The PR exposes per-file measures for the changed production files, allowing this comparison of the **same files**:

| Changed file | Cyclomatic before | Cyclomatic after | Cognitive before → after |
|---|---|---|---|
| `CourseUnitEnrolmentRepository` | 0 | 0 | 0 → 0 |
| `GroupBalance` | 11 | 13 | 9 → 12 |
| `GroupingMapper` | 9 | 11 | 0 → 2 |
| `GroupService` | 14 | 17 | 3 → 4 |
| **Same-file total** | **34** | **41** | **12 → 18** |

We accept the additional complexity: the batching helper makes database access explicit and the guards define the empty-group boundary. Existing matching calculations remain unchanged. The PR's new-code coverage is **87.5%**, passing its coverage condition; it does not replace the global line/branch results above.

SonarQube detected 0.0% duplicated lines and 0 duplicated blocks in the baseline. Group scoring reuses `StudentProfile.calculate`, preserving a single cold-start cascade. We found no detected business-logic block that requires duplication-driven refactoring.

### Findings reviewed: finding → why it matters → decision → action

| Finding | Why it matters | Decision | Action |
|---|---|---|---|
| Manual review: one enrolment query per student in `GroupService.scoresOf` | Class size increased explicit database query executions; full matching coverage did not detect the access pattern. | Correct as #83's design/performance improvement. This was found by review, not by a SonarQube N+1 rule. | Batch-read enrolments and group them in memory; add a growth regression test. |
| SonarQube `javabugs:S2259`, `GroupingMapper`, baseline key `AaJGggfa0J236qz7DfyL` | An empty group has no average. Subtracting it can throw; the balance calculation had the same assumption. | Correct the boundary case. Normal generation makes nonempty groups, but the mapper/domain also accept directly constructed empty groups. | Keep null DTO averages/differences, ignore undefined averages in the balance maximum, and add three mapper tests. Recheck the existing finding in the full scan after merge. |
| `java:S2068`, `DemoDataInitializer`, key `AaJA66il-BFoC0PoodE-` | A fixed demonstration password is public in source. | Real deployment risk; known development fixture, not a production credential strategy. | Retained for the local demonstration and documented in the security assessment. Production needs controlled credentials and demo-account provisioning changes. |
| `java:S6437`, `DemoDataInitializer` and `DefaultAccountService`, three baseline findings | Known/compromised default passwords could permit access if demonstration accounts are exposed. | Keep the findings visible; #83 does not resolve them. | See [security assessment](security-report.md). No password finding was suppressed or marked false positive in this PR. |

The latest full analysis reports 0 maintainability code smells. The selected maintainability action comes from review of database-access responsibilities, supported by measured query growth and the quality results. The reliability correction addresses a separately reported finding.

## 5. Team-selected metric and regression suite

The metric is the number of automated tests, counting parameterized invocations. It is reproducible from Surefire XML and shows growth of regression protection when read alongside rule coverage.

| Stage | Classes | Tests | Failures / errors / skipped |
|---|---|---|---|
| Sprint 2 | 8 | 64 | 0 / 0 / 0 |
| Before #82 | 19 | 153 | 0 / 0 / 0 |
| After #82, before #83 | 20 | 161 | 0 / 0 / 0 |
| After #83 | 22 | 165 | 0 / 0 / 0 |

The local Java 21 `./mvnw clean verify` finished at **2026-12-05T22:29:32Z**. All existing tests remain enabled. Four new tests cover query growth, an empty group, a mixed empty/populated list and a context with no generated groups. Actions repeats JUnit/JaCoCo and the Postman workflow against MySQL.

Earlier test changes have requirement-based reasons: #69 changed `StudentTest` to accept entry-grade boundaries 100/200 and reject 99/201; the former missing-grade profile scenario and API fixtures were updated because entry grade became mandatory. Tests were not removed to hide failures.

## 6. Improvements: problem → evidence → modification → verification

### Improvement 1: explicit persistence mapping, #70

| Step | Evidence |
|---|---|
| Problem | Fields and relationships relied on implicit Hibernate names/nullability. |
| Evidence | The reviewed Sprint 2 model contained 11 persisted fields without `@Column` and five relationships without `@JoinColumn`. |
| Modification | Explicit `@Column`, `@JoinColumn`, `@PrimaryKeyJoinColumn` and table uniqueness declarations. |
| Verification | [PR #95](https://github.com/ZeP3dro/Study_Match_group4/pull/95): 80 tests; isolated MySQL 8.0 created 12 tables, loaded 24 students/two teaching assignments and confirmed `entry_grade` as `NOT NULL`. Later grouping entities follow the same mapping rule. The #83 SonarQube baseline already includes #70; this comparison does not isolate a SonarQube effect for #70. |

### Improvement 2: one enrolment read for the class, #83

| Step | Evidence |
|---|---|
| Problem | `enrolments.findAllOf(student)` ran once per eligible student during scoring. |
| Evidence | The new test against unchanged `main` sources failed: 12 query executions for 9 students, 26 for 23. |
| Modification | `findByStudentIn(students)` reads enrolments once; a map separates them by student before the existing scoring calculation. |
| Verification | The same regression passes with 4 query executions for both class sizes. The full 165-test suite passes, including cold-start/score-source and persistence API tests. Actions also passed all 65 Postman assertions against MySQL. |

| Students | Before #83 | After #83 | Reduction |
|---|---|---|---|
| 9 | 12 | 4 | 66.7% |
| 23 | 26 | 4 | 84.6% |

These are Hibernate `Statistics.getQueryExecutionCount()` measurements during `GroupService.generate`, after fixture setup and a cleared persistence context, using H2 in MySQL mode. They count explicit ORM query executions, not every SQL statement: inserts, updates and implicit entity fetches are excluded. [Saved failure/pass measurements](tests/evidence/group-generation-queries-83.json). This demonstrates removal of the per-student enrolment query; it does not claim that total SQL, latency or memory use is constant. JMeter was not rerun as a response-time before/after experiment for this PR.

### Additional correction: empty averages, #83

| Step | Evidence |
|---|---|
| Problem | `GroupingMapper` subtracted a nullable group average; `GroupBalance` made the same assumption. |
| Evidence | SonarQube S2259 and the new mapper test: two NullPointerException errors before the fix. |
| Modification | Keep undefined DTO averages/differences null and skip undefined averages when calculating the maximum balance difference. With no scored groups, the established maximum remains zero. |
| Verification | All three mapper cases pass: empty group, empty plus populated group, and no generated groups. Existing normal-group results remain covered. The PR analysis reports no newly introduced bug; the full-main issue status is checked after merge. |

### Additional improvement: option-group tests, #82

Eight tests protect optional-course validation and ECTS counting. `StudyPlan` branch coverage increased from 38.9% to 94.4%, with no production-code change. [The earlier JUnit summary](tests/evidence/junit-summary-82.json) and the before/after CSVs preserve this separate improvement.

## 7. SonarQube worksheet: measured before/after and scope

| Quality indicator | Before #83 | After #83, available now | Interpretation / evidence |
|---|---|---|---|
| Code-quality issues | Full main: 5 open | PR: 0 newly introduced | Different scopes; this does not demonstrate a reduction from 5 to 0 global issues. |
| Reliability / potential bugs | Full main: 1, rating C | PR: 0 new bugs; null-boundary tests pass | Existing S2259 global resolution awaits the main scan. |
| Security findings / hotspots | Full main: 4 / 0 | PR: 0 new / 0 | The four existing password findings have not been corrected. |
| Maintainability | Full main: 0 smells, A | PR: 0 new smells | No suppression or new detected smell. |
| Duplicated lines | Full main: 0.0% | PR: 0.0% | No detected new duplication. |
| SonarQube combined coverage | 77.6% | 77.6% | Both are imported coverage measures, including lines and conditions. |
| SonarQube line / branch coverage | 78.7% / 72.8% | 78.7% / 73.0% | Matches the independently saved JaCoCo result to one decimal place. |
| Cyclomatic complexity | Full main: 940; changed files: 34 | PR changed files: 41 | Matched-file comparison is available in section 4. A new full-project total still requires the main scan. |
| Quality Gate | Full main: ERROR | PR: OK | A green PR gate evaluates new changes, not all existing project findings. |

**Closing the global comparison after merge:** wait for the automatic `main` analysis, confirm that its analysed revision contains #109, save `measures/component`, `issues/search`, `qualitygates/project_status` and `project_analyses/search` from the same project, and replace the scoped PR entries above with full-main after results. Include the new source revision and interpretation; verify S2259 rather than assuming it closed. This is the remaining full-project evidence step for the worksheet. The source improvement, regression tests and four reflection answers are delivered in this PR.

## 8. SonarQube worksheet: reflection questions

Questions from section E of the supplied worksheet, *SonarQube Cloud with an Existing Java/Maven Project*.

1. **Which issue was most important for maintainability? What specific change did you make?**

   For this change, the per-student enrolment query was the most useful maintainability finding from review. We separated loading the class's enrolments from calculating each student's score. One repository query and a small grouping helper replace database access inside the scoring stream. The measured query-growth regression protects that design. S2259 was separately important for reliability and received null guards and boundary tests. SonarQube reported no maintainability code smell, so we do not present N+1 as a detected SonarQube rule.

2. **Why does high test coverage not necessarily mean that the project is free of defects?**

   Coverage shows executed lines/decisions, not whether assertions test every relevant property. `GroupService` already had 100% line/branch coverage while still reading enrolments once per student. Existing normal-group tests also did not exercise an empty group's nullable average. Query-count assertions and boundary cases found problems that the previous percentage concealed.

3. **What is the difference between SonarQube static analysis and the performance tests you performed with JMeter?**

   SonarQube inspects source and imports coverage without generating concurrent API traffic. It identifies patterns such as nullable dereferences, password risks, complexity and duplication. JMeter sends requests to a running API under baseline/load conditions and measures average, median, p95, throughput and error rate. The query regression measures a third property at service/database level; fewer query executions alone do not prove a specific latency improvement.

4. **What additional benefit does the GitHub Actions method provide compared with executing the scanner locally?**

   It automatically repeats the same Java build, tests, coverage import and scanner settings on PRs and main pushes. Reviewers receive results tied to a revision, retained reports and visible checks, while the token stays in Actions secrets. Local analysis is useful for quick investigation, but by itself does not ensure every submitted change receives the same shared checks. A green PR gate must be read alongside the full project's remaining findings.

## Follow-up on 6 December 2026: demonstration credentials

The four password findings discussed above are the historical #83 baseline. A subsequent change removes the production Java password literals, reads demonstration credentials from external configuration and limits creation of all demo accounts to demo mode. Demo remains enabled by default; the public example credentials are expressly local demonstration data. See security-report.md, section 6, for the change and regression scenarios. Existing passwords are not rotated automatically. Recheck the full main SonarQube analysis after merging this follow-up; the earlier metrics and scan evidence above have not been replaced by assumed results.

Local verification on 6 December 2026: Java 21 `./mvnw clean verify` passed **170 tests in 25 classes**, with 0 failures, errors or skipped tests. JaCoCo measured **78.8% line coverage** and **73.2% branch coverage**. These measurements belong to this follow-up; they do not overwrite the historical #83 evidence above.

## 9. Final full-main comparison — 6 December 2026

This closes the historical follow-up in section 7. The final SonarQube analysis ran at **2026-12-06T23:14:12+0000**, version **1.0.0**, revision **`7d0ed25161dab0816cf958a1076691eeb4047298`**, after #83 and #112–#115 were integrated. Both comparison columns below concern the **whole main project**; the PR-only results in earlier sections remain a separate historical stage.

Evidence: [final measures](tests/evidence/sonarqube-final-main-measures.json), [open issues](tests/evidence/sonarqube-final-main-issues.json), [Quality Gate](tests/evidence/sonarqube-final-main-gate.json), [analysis revision and time](tests/evidence/sonarqube-final-main-analyses.json), [final JaCoCo CSV](tests/evidence/jacoco-final-main.csv), [170-test JUnit summary](tests/evidence/junit-summary-final-main.json). The [final application workflow](https://github.com/ZeP3dro/Study_Match_group4/actions/runs/47714705756) and [DrogonSec run](https://github.com/ZeP3dro/Study_Match_group4/actions/runs/47714705942) passed. This change only updates documentation and saves evidence; its release tag will also include that documentation commit.

| Whole-project metric | Before #83 (`3d37b06`, 5 Dec) | Final main (`7d0ed25`, 6 Dec) | Interpretation |
|---|---|---|---|
| Automated JUnit tests | 161 | **170**, 0 failures/errors/skipped | Nine additional invocations since the before baseline; the intermediate #83 stage had 165. |
| Line coverage | 78.7% | **78.8%** | +0.1 percentage points while configuration and security-related paths were added. |
| Branch coverage | 72.8% | **73.2%** | +0.4 percentage points; the intermediate #83 stage had 73.0%. |
| SonarQube combined coverage | 77.6% | **77.7%** | Includes conditions; do not confuse this with line-only coverage. |
| Cyclomatic complexity | 940 | **954** | +14 across the whole project. Later guards and demo-configuration handling add decisions; reduced query growth does not imply reduced static complexity. |
| Duplicated lines / blocks | 0.0% / 0 | **0.0% / 0** | No detected duplication introduced. |
| Maintainability issues / rating | 0 / A | **0 / A** | Maintainability remains clean; the batching improvement is supported by query-count evidence, not a reduction in smells. |
| Bugs / reliability rating | 1 / C | **0 / A** | The null-average defect is no longer an open finding in the final full-main scan. |
| Vulnerabilities / hotspots | 4 / 0 | **0 / 0** | Later demo-credential changes remove the previously reported source findings; public demo passwords still require deployment precautions. |
| Open issues | 5 | **0** | Final issue search is project-wide, not a PR-only count. |
| Quality Gate | ERROR | **OK** | The saved gate uses the previous-version new-code period. Read its passing conditions alongside the full-project counts above. |

The final cognitive complexity is **238**. The principal improvement remains the measured query reduction from 12/26 to 4/4 for 9/23 students; these historical measurements have not been replaced by invented new latency measurements. The original JMeter experiments remain in the performance report and were not rerun for this documentation update. A passing static gate does not certify deployment security: classroom credentials are intentionally public, demo mode must be disabled for deployment and existing accounts/passwords must be managed separately.
