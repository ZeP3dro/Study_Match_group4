package pt.studymatch.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.studymatch.domain.CourseUnitEnrolment;
import pt.studymatch.domain.Student;
import pt.studymatch.dto.StudentEnrolmentDTO;
import pt.studymatch.dto.TeacherGradeRequestDTO;
import pt.studymatch.service.CurrentUserService;
import pt.studymatch.service.TeacherGradeService;
import pt.studymatch.service.TeacherGradeService.GradeResult;

/**
 * UC09: the teacher of a course unit lists its enrolled students and records their grades.
 */
@RestController
@RequestMapping("/teaching-assignments/mine/course-units/{courseUnitId}/enrolments")
@PreAuthorize(AccessRules.TEACHER_ONLY)
public class TeacherGradeController {

    private final TeacherGradeService grades;
    private final CurrentUserService currentUser;

    public TeacherGradeController(TeacherGradeService grades, CurrentUserService currentUser) {
        this.grades = grades;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<StudentEnrolmentDTO> enrolledStudents(@PathVariable Long courseUnitId) {
        return grades.enrolmentsOf(currentUser.currentTeacher(), courseUnitId).stream()
                .map(enrolment -> toDTO(enrolment, false))
                .toList();
    }

    @PutMapping("/{enrolmentId}/grade")
    public StudentEnrolmentDTO recordGrade(@PathVariable Long courseUnitId, @PathVariable Long enrolmentId,
            @Valid @RequestBody TeacherGradeRequestDTO request) {
        GradeResult result = grades.recordGrade(currentUser.currentTeacher(), courseUnitId, enrolmentId,
                request.getGrade(), request.isCorrection());
        return toDTO(result.getEnrolment(), result.isHigherGradeKept());
    }

    private StudentEnrolmentDTO toDTO(CourseUnitEnrolment enrolment, boolean higherGradeKept) {
        Student student = enrolment.getStudent();
        return new StudentEnrolmentDTO(enrolment.getId(), student.getId(), student.getNumber(),
                student.getName(), enrolment.getGrade(), enrolment.isPassed(), higherGradeKept);
    }
}
