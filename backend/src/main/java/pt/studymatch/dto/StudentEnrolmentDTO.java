package pt.studymatch.dto;

import java.math.BigDecimal;

/**
 * A student enrolled in a course unit, as the teacher of that course unit sees it (UC09).
 */
public class StudentEnrolmentDTO {

    private final Long enrolmentId;
    private final Long studentId;
    private final String studentNumber;
    private final String studentName;
    private final BigDecimal grade;
    private final boolean passed;
    private final boolean higherGradeKept;

    public StudentEnrolmentDTO(Long enrolmentId, Long studentId, String studentNumber, String studentName,
            BigDecimal grade, boolean passed, boolean higherGradeKept) {
        this.enrolmentId = enrolmentId;
        this.studentId = studentId;
        this.studentNumber = studentNumber;
        this.studentName = studentName;
        this.grade = grade;
        this.passed = passed;
        this.higherGradeKept = higherGradeKept;
    }

    public Long getEnrolmentId() {
        return enrolmentId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public String getStudentName() {
        return studentName;
    }

    public BigDecimal getGrade() {
        return grade;
    }

    public boolean isPassed() {
        return passed;
    }

    /** True when the grade sent was lower than the recorded one and the recorded one was kept. */
    public boolean isHigherGradeKept() {
        return higherGradeKept;
    }
}
