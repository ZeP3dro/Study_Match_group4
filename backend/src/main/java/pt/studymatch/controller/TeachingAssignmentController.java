package pt.studymatch.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.studymatch.dto.TeachingAssignmentDTO;
import pt.studymatch.dto.TeachingAssignmentRequestDTO;
import pt.studymatch.mapper.TeachingAssignmentMapper;
import pt.studymatch.service.CurrentUserService;
import pt.studymatch.service.TeachingAssignmentService;

/**
 * UC07: the administrator assigns teachers to course units; a teacher lists their own course units.
 */
@RestController
@RequestMapping("/teaching-assignments")
public class TeachingAssignmentController {

    private final TeachingAssignmentService assignments;
    private final CurrentUserService currentUser;
    private final TeachingAssignmentMapper mapper;

    public TeachingAssignmentController(TeachingAssignmentService assignments, CurrentUserService currentUser,
            TeachingAssignmentMapper mapper) {
        this.assignments = assignments;
        this.currentUser = currentUser;
        this.mapper = mapper;
    }

    @GetMapping
    @PreAuthorize(AccessRules.ADMINISTRATOR_ONLY)
    public List<TeachingAssignmentDTO> currentAssignments() {
        return assignments.currentAssignments().stream().map(mapper::toDTO).toList();
    }

    @GetMapping("/mine")
    @PreAuthorize(AccessRules.TEACHER_ONLY)
    public List<TeachingAssignmentDTO> myCourseUnits() {
        return assignments.assignmentsOf(currentUser.currentTeacher()).stream().map(mapper::toDTO).toList();
    }

    @PutMapping("/course-units/{courseUnitId}")
    @PreAuthorize(AccessRules.ADMINISTRATOR_ONLY)
    public TeachingAssignmentDTO assign(@PathVariable Long courseUnitId,
            @Valid @RequestBody TeachingAssignmentRequestDTO request) {
        return mapper.toDTO(assignments.assign(courseUnitId, request.getTeacherId()));
    }

    @DeleteMapping("/course-units/{courseUnitId}")
    @PreAuthorize(AccessRules.ADMINISTRATOR_ONLY)
    public ResponseEntity<Void> remove(@PathVariable Long courseUnitId) {
        assignments.remove(courseUnitId);
        return ResponseEntity.noContent().build();
    }
}
