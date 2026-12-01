package pt.studymatch.domain;

import java.math.BigDecimal;
import java.util.List;
import pt.studymatch.enums.ScoreSource;

/**
 * A student with the score used to form groups in one knowledge area, and where the score
 * comes from (UC18).
 *
 * The score follows the cold-start cascade of Sprint 2: area average, then university average,
 * then entry grade ÷ 10. Only course units taken before the current semester count, because
 * the grades of the current semester are not known yet for every student.
 */
public class ScoredStudent {

    private final Student student;
    private final BigDecimal score;
    private final ScoreSource source;

    public ScoredStudent(Student student, BigDecimal score, ScoreSource source) {
        this.student = student;
        this.score = score;
        this.source = source;
    }

    /**
     * Calculates the score of the student for the area, reusing the profile rules of Sprint 2
     * (best grade of each course unit counted once, weighted by ECTS, failed grades included).
     */
    public static ScoredStudent calculate(Student student, KnowledgeArea area,
            List<CourseUnitEnrolment> enrolments, AcademicYear currentYear, int currentSemester) {
        List<CourseUnitEnrolment> beforeThisSemester = enrolments.stream()
                .filter(enrolment -> enrolment.isBeforeSemester(currentYear, currentSemester))
                .toList();
        StudentProfile profile = StudentProfile.calculate(student, List.of(area),
                new AcademicRecord(beforeThisSemester));
        AreaScore areaScore = profile.getAreaScores().getFirst();
        return new ScoredStudent(student, areaScore.getValue(), areaScore.getSource());
    }

    public Student getStudent() {
        return student;
    }

    public BigDecimal getScore() {
        return score;
    }

    public ScoreSource getSource() {
        return source;
    }
}
