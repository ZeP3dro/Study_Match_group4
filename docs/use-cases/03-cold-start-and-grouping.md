# Use Cases – Cold Start and Grouping Context

Issue: #7. Actors and shared rules are described in [README.md](README.md).

## Cold-Start Strategy
When a group is formed for a course unit of area X, each student's score is calculated using only course units completed before the current semester, in this order:

1. **Area average:** ECTS-weighted average of the student's grades in area X.
2. **University average:** if there are no grades in area X, ECTS-weighted average of all course units with grades.
3. **Entry grade:** if there are no university grades, the higher-education entry grade converted to 0–20 (entry grade ÷ 10). The entry grade is mandatory, so every student has a score.

Examples:
- Algorithms and Programming (1st year, 1st semester): no student has university grades, so the **entry grade** is used.
- Databases (2nd year, 2nd semester): first course unit of Data and AI, so the **university average** is used.
- Web Technologies Lab (2nd year, 2nd semester): students have Programming grades, so the **area average** is used.

---

### UC16 – Register entry grade

**Objective:** Store the grade with which the student entered higher education, used when no university grades exist. Since Sprint 3 the entry grade is mandatory.

**Primary actor(s):** Academic Administrator

**Main success scenario:**
1. The administrator selects a student.
2. The administrator enters the entry grade (100–200).
3. The system validates the value.
4. The system saves the entry grade and updates the student profile (UC15).

**Alternative / exceptional flows:**
- 3a. The value is missing or outside 100–200: the system rejects it and the student is not saved.

**Business rules:**
- The entry grade is mandatory, goes from 100 to 200 and is converted to 10.0–20.0 by dividing by 10.
- Transferred students with credited course units are out of scope (known limitation).
- The entry grade is only used when the student has no university grades.

**Domain concepts revealed:** EntryGrade, Student, StudentProfile

---

### UC17 – Define grouping context

**Objective:** Describe the situation in which groups will be formed (course unit and activity).

**Primary actor(s):** Teacher

**Main success scenario:**
1. The teacher selects a course unit they teach in the current academic year.
2. The teacher enters the activity name (e.g. "Practical Assignment 1").
3. The system validates the data.
4. The system saves the grouping context and shows the eligible students.

**Alternative / exceptional flows:**
- 1a. The course unit has no knowledge area: the system informs the teacher that groups cannot be formed.
- 1b. The teacher is not assigned to the course unit: the system refuses the request.
- 3a. There are fewer than 2 eligible students: the system rejects it.

**Business rules:**
- Only the teacher assigned to the course unit can define its grouping contexts.
- Eligible students are active students enrolled in the course unit in the current academic year.
- A course unit can have several grouping contexts (one per activity).
- The teacher does not choose the group size: the system calculates it (UC18).

**Domain concepts revealed:** GroupingContext, Activity, CourseUnit, KnowledgeArea, AcademicYear

---

### UC18 – Generate groups automatically

**Objective:** Form balanced groups automatically for a grouping context.

**Primary actor(s):** Teacher

**Main success scenario:**
1. The teacher selects a grouping context and requests group generation.
2. The system obtains the eligible students.
3. For each student, the system calculates the score following the cold-start strategy (area average → university average → entry grade).
4. The system calculates the class average score.
5. The system calculates the number of groups and the size of each one.
6. The system distributes students into groups so that each group's average is as close as possible to the class average.
7. The system stores the proposed groups and shows them with each group's average.

**Alternative / exceptional flows:**
- 5a. Groups of 4 or 5 are impossible (2, 3, 6, 7 or 11 students): the system uses smaller groups of at least 2, with sizes differing by at most one (6 → 3 + 3, 7 → 4 + 3).
- 2a. There are fewer than 2 eligible students: the system refuses the generation.
- 1a. Groups already exist for this context: the system asks for confirmation before replacing them.

**Business rules:**
- Only course units completed before the current semester are used in the score.
- Groups have 4 or 5 students whenever it is mathematically possible (23 → 5 + 5 + 5 + 4 + 4); sizes differ by at most one member.
- Every eligible student is in exactly one group.
- The group sizes are calculated by the system, not chosen by the teacher.
- Groups are generated automatically; the teacher does not choose the members.

**Domain concepts revealed:** Group, GroupMembership, StudentScore, ScoreSource, ClassAverage, GroupingContext

---

### UC19 – Review and publish groups

**Objective:** Allow the teacher to check the generated groups and make them visible to students.

**Primary actor(s):** Teacher

**Main success scenario:**
1. The teacher opens the proposed groups of a grouping context.
2. The system shows each group, its members and its average, and the difference to the class average.
3. The teacher publishes the groups.
4. The system makes the groups visible to the students.

**Alternative / exceptional flows:**
- 3a. The teacher is not satisfied: the teacher can generate the groups again (UC18), after confirming that the current ones are replaced.
- 3b. The groups are already published: the system refuses to publish them again.

**Business rules:**
- Students only see groups after they are published.
- Published groups cannot be regenerated without confirmation. New groups are always a proposal and have to be published again.

**Domain concepts revealed:** Group, GroupStatus (Proposed, Published)

---

### UC20 – View my group

**Objective:** Allow a student to see the group they were assigned to and the peer reviews they received in that group activity.

**Primary actor(s):** Student

**Main success scenario:**
1. The student opens the list of their course units.
2. The student selects a grouping context.
3. The system shows the student's group and the names of the other members.
4. After the review period closes, the system shows the average ratings per criterion and the anonymous comments the student received from the group (UC22).

**Alternative / exceptional flows:**
- 3a. The groups are not published yet: the system informs the student.
- 4a. The review period is still open: the system informs the student that reviews will be available when it closes.

**Business rules:**
- Students never see grades, averages or scores of other students, nor the group average; only teachers can see them.
- Peer reviews are shown anonymously.

**Domain concepts revealed:** Group, GroupMembership, GroupingContext, PeerReview
