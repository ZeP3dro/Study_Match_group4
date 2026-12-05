# Matching Strategy

How StudyMatch forms groups automatically (Sprint 3, UC17 to UC21). The code is in `backend/src/main/java/pt/studymatch/domain`: `ScoredStudent` (score), `GroupGenerator` and `ProposedGroup` (distribution) and `GroupBalance` (explanation).

## Goal

Groups should be **balanced**: every group should have about the same level of knowledge in the area of the course unit, so no group gets all the strongest students and no group gets all the weakest. In practice, the average score of each group should be as close as possible to the average score of the class.

We chose this goal because a balanced group lets students learn from each other, and it is fair for an assessed assignment: no group starts with an advantage.

## 1. Which student characteristics are used

Only one value per student is used: the **score in the knowledge area of the course unit** of the grouping context. For example, groups for "Engenharia de Software" use the area "Sistemas de Informação e Engenharia de Software".

The score is taken from the first source that exists (the cold-start strategy of Sprint 2):

| Order | Source | When it is used |
|---|---|---|
| 1 | Area average | The student has grades in course units of that area. |
| 2 | University average | No grades in the area, but grades in other course units. |
| 3 | Entry grade ÷ 10 | No university grades yet. The entry grade is mandatory (100 to 200), so every student has a score. |

Rules reused from the student profile:

- For each course unit only the best grade counts, and it counts once, even when the course unit was repeated.
- Averages are weighted by ECTS.
- Failed grades (below 10) count, because they also say something about the student's level.

One rule is specific to group formation: **only course units taken before the current semester count**. The 1st semester runs from September to January and the 2nd from February to July. Grades of the current semester are ignored because, when groups are formed, they are not known for every student, and using them only for some students would be unfair.

The score and its source are stored in each group membership when the groups are generated. If a grade changes later, the explanation still shows the values that were really used.

## 2. Who takes part

Eligible students are the students **enrolled in the course unit in the academic year of the context** who have an **active account** and the status **Active**. Suspended students, students who dropped out and students enrolled only in other years are left out. At least 2 eligible students are needed.

## 3. How many groups and of which size

The teacher does not choose the group size. The system calculates it:

1. Number of groups = number of students ÷ 5, rounded up. This is the smallest number of groups that keeps every group with at most 5 students.
2. The students are divided evenly by those groups, so the sizes never differ by more than one.

| Students | Groups |
|---|---|
| 23 | 5 + 5 + 5 + 4 + 4 |
| 21 | 5 + 4 + 4 + 4 + 4 |
| 12 | 4 + 4 + 4 |
| 9 | 5 + 4 |
| 8 | 4 + 4 |

With 4, 5, 8 or more students (except 11) every group has 4 or 5 students. With 2, 3, 6, 7 or 11 students that is mathematically impossible, so the same rule gives smaller groups: 2, 3, 3 + 3, 4 + 3 and 4 + 4 + 3. With fewer than 2 students the generation is refused with a clear message.

## 4. How the students are distributed

1. Calculate the class average (average of all scores).
2. Order the students from the highest score to the lowest. Students with the same score are ordered by number, so the same class always gives the same groups.
3. Take the students one by one. Each student goes to the group that is **furthest below its target** and still has a free place. The target of a group is `class average × size of the group`; what is missing is `target − sum of the scores already in the group`.

Because the strongest students are placed first and always go to the group that needs them most, they are spread over all the groups. The weaker students then fill the remaining places, and each group ends close to the class average.

Example with 8 students (scores 20, 19, 18, 17, 11, 11, 10, 10; class average 14.5):

| Step | Student | Goes to | Why |
|---|---|---|---|
| 1 | 20 | Group 1 | Both groups are empty; the first one is used. |
| 2 | 19 | Group 2 | Group 2 is missing more points. |
| 3 | 18 | Group 2 | Group 2 (19) is still below Group 1 (20). |
| 4 | 17 | Group 1 | Group 1 (20) is below Group 2 (37). |
| 5 to 8 | 11, 11, 10, 10 | alternating | Both groups end with 58 points. |

Result: Group 1 = 20, 17, 11, 10 and Group 2 = 19, 18, 11, 10. Both averages are 14.5.

## 5. What makes a group appropriate

- It has 4 or 5 students whenever that is possible.
- Every eligible student is in exactly one group, and no student appears twice.
- Its average is close to the class average. The groups are called **balanced** when no group is more than 1.0 value away from the class average (`GroupBalance.BALANCED_LIMIT`).

## 6. How the criteria are combined

There is a single numeric criterion (the score in the area), and the cold-start sources are combined by **priority**, not by weights: a source is only used when the previous one does not exist. We did not mix sources with weights because the three values do not mean the same thing, and a simple rule is easier to explain to teachers and students.

## 7. What is shown to explain the groups (UC21, team feature)

| Who | What they see |
|---|---|
| Teacher | Knowledge area used, class average, average of each group and its difference to the class average, score and score source of each student, number of students per source, and whether the groups are balanced. |
| Student | Their group and the names of the members, the knowledge area used and a sentence saying whether the groups are balanced. Never scores, grades or averages. |

## 8. Lifecycle of the groups

| Status | Meaning |
|---|---|
| NOT_GENERATED | The context exists; no groups yet. |
| PROPOSED | Groups were generated and stored. Only the teacher sees them. |
| PUBLISHED | The teacher published them. Each student sees their own group. |

Generating again replaces the stored groups only after the teacher confirms it. Replacing published groups needs the same confirmation and puts the context back in PROPOSED, so the new groups are reviewed before students see them.

## 9. Limitations

- The method is greedy: it is fast and simple, but it does not try every possible combination, so it does not guarantee the perfect result. In our tests with 23 students no group was more than 0.5 from the class average.
- Only one knowledge area is used. Preferences, availability, previous groups and peer reviews are not considered.
- Transferred students with credited course units are not supported (UC10 is not implemented).
