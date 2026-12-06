package pt.studymatch.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.CourseUnitEnrolment;
import pt.studymatch.domain.Teacher;
import pt.studymatch.repository.CourseUnitEnrolmentRepository;

/**
 * UC09: a teacher sees the students enrolled in their course units this academic year
 * and records or corrects their grades.
 */
@Service
@Transactional
public class TeacherGradeService {

    /** The enrolment after the request, and whether a higher grade was kept instead of the new one. */
    public static class GradeResult {

        private final CourseUnitEnrolment enrolment;
        private final boolean higherGradeKept;

        GradeResult(CourseUnitEnrolment enrolment, boolean higherGradeKept) {
            this.enrolment = enrolment;
            this.higherGradeKept = higherGradeKept;
        }

        public CourseUnitEnrolment getEnrolment() {
            return enrolment;
        }

        public boolean isHigherGradeKept() {
            return higherGradeKept;
        }
    }

    private final CourseUnitEnrolmentRepository enrolments;
    private final CourseUnitService units;
    private final AcademicYearService years;
    private final TeachingAssignmentService teaching;

    public TeacherGradeService(CourseUnitEnrolmentRepository enrolments, CourseUnitService units,
            AcademicYearService years, TeachingAssignmentService teaching) {
        this.enrolments = enrolments;
        this.units = units;
        this.years = years;
        this.teaching = teaching;
    }

    @Transactional(readOnly = true)
    public List<CourseUnitEnrolment> enrolmentsOf(Teacher teacher, Long courseUnitId) {
        CourseUnit unit = assignedCourseUnit(teacher, courseUnitId);
        return enrolments.findByCourseUnitAndAcademicYear(unit, years.current()).stream()
                .sorted(Comparator.comparing(enrolment -> enrolment.getStudent().getName()))
                .toList();
    }

    /**
     * Records a grade. A normal grade (for example a resit) never lowers the grade already
     * recorded. To replace it with a lower grade the teacher has to say it is a correction.
     */
    public GradeResult recordGrade(Teacher teacher, Long courseUnitId, Long enrolmentId, BigDecimal grade,
            boolean correction) {
        CourseUnit unit = assignedCourseUnit(teacher, courseUnitId);
        CourseUnitEnrolment enrolment = enrolments.findById(enrolmentId)
                .filter(item -> item.getCourseUnit().getId().equals(unit.getId()))
                .filter(item -> item.getAcademicYear().getId().equals(years.current().getId()))
                .orElseThrow(() -> new NoSuchElementException(
                        "Inscrição não encontrada nesta unidade curricular neste ano letivo."));
        if (correction) {
            enrolment.recordGrade(grade);
            return new GradeResult(enrolment, false);
        }
        boolean recorded = enrolment.recordBestGrade(grade);
        return new GradeResult(enrolment, !recorded);
    }

    private CourseUnit assignedCourseUnit(Teacher teacher, Long courseUnitId) {
        CourseUnit unit = units.findById(courseUnitId);
        if (!teaching.isAssigned(teacher, unit)) {
            throw new AccessDeniedException("The teacher is not assigned to this course unit");
        }
        return unit;
    }
}
