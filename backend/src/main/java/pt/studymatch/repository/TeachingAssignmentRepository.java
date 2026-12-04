package pt.studymatch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pt.studymatch.domain.AcademicYear;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.Teacher;
import pt.studymatch.domain.TeachingAssignment;

public interface TeachingAssignmentRepository extends JpaRepository<TeachingAssignment, Long> {

    List<TeachingAssignment> findByAcademicYear(AcademicYear academicYear);

    List<TeachingAssignment> findByTeacherAndAcademicYear(Teacher teacher, AcademicYear academicYear);

    Optional<TeachingAssignment> findByCourseUnitAndAcademicYear(CourseUnit courseUnit, AcademicYear academicYear);
}
