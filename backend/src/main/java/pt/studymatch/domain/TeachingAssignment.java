package pt.studymatch.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * The teacher responsible for a course unit in one academic year (UC07).
 * A course unit has at most one teacher per academic year.
 */
@Entity
@Table(name = "teaching_assignments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"course_unit_id", "academic_year_id"}))
public class TeachingAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_unit_id", nullable = false)
    private CourseUnit courseUnit;

    @ManyToOne(optional = false)
    @JoinColumn(name = "academic_year_id", nullable = false)
    private AcademicYear academicYear;

    protected TeachingAssignment() {
    }

    public TeachingAssignment(Teacher teacher, CourseUnit courseUnit, AcademicYear academicYear) {
        checkCanTeach(teacher);
        this.teacher = teacher;
        this.courseUnit = courseUnit;
        this.academicYear = academicYear;
    }

    /**
     * Replaces the teacher of the course unit. Assigning the same teacher again is refused.
     */
    public void changeTeacher(Teacher newTeacher) {
        checkCanTeach(newTeacher);
        if (isOf(newTeacher)) {
            throw new IllegalArgumentException("Este docente já está atribuído a esta unidade curricular.");
        }
        this.teacher = newTeacher;
    }

    public boolean isOf(Teacher other) {
        return teacher.getId().equals(other.getId());
    }

    private static void checkCanTeach(Teacher teacher) {
        if (!teacher.isActive()) {
            throw new IllegalArgumentException("Só docentes com a conta ativa podem ser atribuídos.");
        }
    }

    public Long getId() {
        return id;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public CourseUnit getCourseUnit() {
        return courseUnit;
    }

    public AcademicYear getAcademicYear() {
        return academicYear;
    }
}
