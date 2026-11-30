package pt.studymatch.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.AcademicYear;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.Teacher;
import pt.studymatch.domain.TeachingAssignment;
import pt.studymatch.repository.TeacherRepository;
import pt.studymatch.repository.TeachingAssignmentRepository;

/**
 * UC07 assign teachers to course units. Assignments are always made for the current academic year.
 */
@Service
@Transactional
public class TeachingAssignmentService {

    private final TeachingAssignmentRepository assignments;
    private final TeacherRepository teachers;
    private final CourseUnitService units;
    private final AcademicYearService years;

    public TeachingAssignmentService(TeachingAssignmentRepository assignments, TeacherRepository teachers,
            CourseUnitService units, AcademicYearService years) {
        this.assignments = assignments;
        this.teachers = teachers;
        this.units = units;
        this.years = years;
    }

    @Transactional(readOnly = true)
    public List<TeachingAssignment> currentAssignments() {
        return assignments.findByAcademicYear(years.current());
    }

    @Transactional(readOnly = true)
    public List<TeachingAssignment> assignmentsOf(Teacher teacher) {
        return assignments.findByTeacherAndAcademicYear(teacher, years.current());
    }

    @Transactional(readOnly = true)
    public boolean isAssigned(Teacher teacher, CourseUnit unit) {
        return assignments.findByCourseUnitAndAcademicYear(unit, years.current())
                .filter(assignment -> assignment.isOf(teacher))
                .isPresent();
    }

    /**
     * Assigns the teacher to the course unit. If the course unit already has another teacher
     * this year, that teacher is replaced.
     */
    public TeachingAssignment assign(Long courseUnitId, Long teacherId) {
        CourseUnit unit = units.findById(courseUnitId);
        Teacher teacher = teachers.findById(teacherId)
                .orElseThrow(() -> new NoSuchElementException("Docente não encontrado."));
        AcademicYear year = years.current();

        Optional<TeachingAssignment> existing = assignments.findByCourseUnitAndAcademicYear(unit, year);
        if (existing.isPresent()) {
            existing.get().changeTeacher(teacher);
            return existing.get();
        }
        return assignments.save(new TeachingAssignment(teacher, unit, year));
    }

    public void remove(Long courseUnitId) {
        CourseUnit unit = units.findById(courseUnitId);
        TeachingAssignment assignment = assignments.findByCourseUnitAndAcademicYear(unit, years.current())
                .orElseThrow(() -> new NoSuchElementException("Esta unidade curricular não tem docente atribuído."));
        assignments.delete(assignment);
    }
}
