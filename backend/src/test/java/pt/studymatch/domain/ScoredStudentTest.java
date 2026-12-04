package pt.studymatch.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pt.studymatch.enums.ScoreSource;
import static org.assertj.core.api.Assertions.assertThat;

/** Sprint 3 (#72): group score with the cold-start strategy. */
class ScoredStudentTest {

    private static final int CURRENT_YEAR = 2026;
    private static final int LAST_YEAR = 2025;

    private final AcademicYear currentYear = AcademicYear.startingIn(CURRENT_YEAR);
    private final StudyPlan plan = DomainFixtures.studyPlan();
    private final KnowledgeArea software = DomainFixtures.area("Engenharia de Software");
    private final KnowledgeArea maths = DomainFixtures.area("Matemática");
    private final Student student = DomainFixtures.student("40001", 152);

    private ScoredStudent scoreInSemester(int currentSemester, CourseUnitEnrolment... enrolments) {
        return ScoredStudent.calculate(student, software, List.of(enrolments), currentYear, currentSemester);
    }

    @Test
    void shouldUseTheAreaAverageWhenTheStudentHasGradesInTheArea() {
        ScoredStudent scored = scoreInSemester(1,
                DomainFixtures.result(student, unit("S1", 6, software, 1), LAST_YEAR, 14),
                DomainFixtures.result(student, unit("S2", 12, software, 2), LAST_YEAR, 17),
                DomainFixtures.result(student, unit("M1", 6, maths, 1), LAST_YEAR, 10));

        assertThat(scored.getScore()).isEqualByComparingTo("16");
        assertThat(scored.getSource()).isEqualTo(ScoreSource.AREA_AVERAGE);
    }

    @Test
    void shouldUseTheUniversityAverageWhenThereAreNoGradesInTheArea() {
        ScoredStudent scored = scoreInSemester(1,
                DomainFixtures.result(student, unit("M1", 6, maths, 1), LAST_YEAR, 12),
                DomainFixtures.result(student, unit("M2", 6, maths, 2), LAST_YEAR, 16));

        assertThat(scored.getScore()).isEqualByComparingTo("14");
        assertThat(scored.getSource()).isEqualTo(ScoreSource.UNIVERSITY_AVERAGE);
    }

    @Test
    void shouldUseTheEntryGradeWhenThereAreNoGradesAtAll() {
        ScoredStudent scored = scoreInSemester(1);

        assertThat(scored.getScore()).isEqualByComparingTo("15.2");
        assertThat(scored.getSource()).isEqualTo(ScoreSource.ENTRY_GRADE);
    }

    @Test
    void gradesOfTheCurrentSemesterShouldBeIgnored() {
        ScoredStudent scored = scoreInSemester(1,
                DomainFixtures.result(student, unit("S1", 6, software, 1), CURRENT_YEAR, 19));

        assertThat(scored.getScore()).isEqualByComparingTo("15.2");
        assertThat(scored.getSource()).isEqualTo(ScoreSource.ENTRY_GRADE);
    }

    @Test
    void firstSemesterGradesShouldCountInTheSecondSemesterOfTheSameYear() {
        ScoredStudent scored = scoreInSemester(2,
                DomainFixtures.result(student, unit("S1", 6, software, 1), CURRENT_YEAR, 19),
                DomainFixtures.result(student, unit("S2", 6, software, 2), CURRENT_YEAR, 11));

        assertThat(scored.getScore()).isEqualByComparingTo("19");
        assertThat(scored.getSource()).isEqualTo(ScoreSource.AREA_AVERAGE);
    }

    @Test
    void scoreShouldSwitchFromEntryGradeToRealAverageWhenAGradeExists() {
        CourseUnitEnrolment enrolment = new CourseUnitEnrolment(student, unit("S1", 6, software, 1),
                AcademicYear.startingIn(LAST_YEAR), LocalDate.of(LAST_YEAR, 9, 1));
        assertThat(scoreInSemester(1, enrolment).getSource()).isEqualTo(ScoreSource.ENTRY_GRADE);

        enrolment.recordGrade(BigDecimal.valueOf(13));

        assertThat(scoreInSemester(1, enrolment).getScore()).isEqualByComparingTo("13");
        assertThat(scoreInSemester(1, enrolment).getSource()).isEqualTo(ScoreSource.AREA_AVERAGE);
    }

    @Test
    void repeatedCourseUnitShouldCountOnlyOnceWithItsBestGrade() {
        CourseUnit unit = unit("S1", 6, software, 1);
        ScoredStudent scored = scoreInSemester(1,
                DomainFixtures.result(student, unit, 2024, 8),
                DomainFixtures.result(student, unit, LAST_YEAR, 12));

        assertThat(scored.getScore()).isEqualByComparingTo("12");
    }

    @Test
    void failedGradeShouldStillCountForTheAverage() {
        ScoredStudent scored = scoreInSemester(1,
                DomainFixtures.result(student, unit("S1", 6, software, 1), LAST_YEAR, 8),
                DomainFixtures.result(student, unit("S2", 6, software, 2), LAST_YEAR, 14));

        assertThat(scored.getScore()).isEqualByComparingTo("11");
    }

    @ParameterizedTest
    @CsvSource({"2026-09-01, 1", "2026-12-15, 1", "2027-01-31, 1", "2027-02-01, 2", "2027-07-31, 2"})
    void shouldFindTheSemesterOfADate(LocalDate date, int expectedSemester) {
        assertThat(AcademicYear.semesterOf(date)).isEqualTo(expectedSemester);
    }

    private CourseUnit unit(String code, int ects, KnowledgeArea area, int semester) {
        return DomainFixtures.courseUnit(plan, code, ects, area, semester);
    }
}
