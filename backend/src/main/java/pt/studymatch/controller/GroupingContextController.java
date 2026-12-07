package pt.studymatch.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.studymatch.domain.GroupingContext;
import pt.studymatch.domain.StudentGroup;
import pt.studymatch.domain.Teacher;
import pt.studymatch.dto.GeneratedGroupsDTO;
import pt.studymatch.dto.GroupingContextDTO;
import pt.studymatch.dto.GroupingContextRequestDTO;
import pt.studymatch.dto.ReviewPeriodRequestDTO;
import pt.studymatch.mapper.GroupingMapper;
import pt.studymatch.service.AcademicYearService;
import pt.studymatch.service.CurrentUserService;
import pt.studymatch.service.GroupService;
import pt.studymatch.service.GroupingContextService;

/**
 * UC17: a teacher creates grouping contexts for their course units and sees the eligible students.
 * UC18: the teacher generates the groups of a context and consults them later.
 * UC19: the teacher reviews the groups and publishes them.
 * UC22: the teacher defines the peer-review period. The teacher never sees who reviewed whom.
 */
@RestController
@RequestMapping("/grouping-contexts")
@PreAuthorize(AccessRules.TEACHER_ONLY)
public class GroupingContextController {

    private final GroupingContextService contexts;
    private final GroupService groups;
    private final CurrentUserService currentUser;
    private final GroupingMapper mapper;
    private final AcademicYearService years;

    public GroupingContextController(GroupingContextService contexts, GroupService groups,
            CurrentUserService currentUser, GroupingMapper mapper, AcademicYearService years) {
        this.contexts = contexts;
        this.groups = groups;
        this.currentUser = currentUser;
        this.mapper = mapper;
        this.years = years;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupingContextDTO create(@Valid @RequestBody GroupingContextRequestDTO request) {
        Teacher teacher = currentUser.currentTeacher();
        return toDTO(contexts.create(teacher, request.getCourseUnitId(), request.getActivityName()));
    }

    @GetMapping
    public List<GroupingContextDTO> myContexts() {
        return contexts.contextsOf(currentUser.currentTeacher()).stream().map(this::toDTO).toList();
    }

    @GetMapping("/{contextId}")
    public GroupingContextDTO find(@PathVariable Long contextId) {
        return toDTO(contexts.findOwned(currentUser.currentTeacher(), contextId));
    }

    /**
     * Generates the groups. When groups already exist, replaceExisting=true is needed to replace them.
     */
    @PostMapping("/{contextId}/groups")
    @ResponseStatus(HttpStatus.CREATED)
    public GeneratedGroupsDTO generate(@PathVariable Long contextId,
            @RequestParam(defaultValue = "false") boolean replaceExisting) {
        Teacher teacher = currentUser.currentTeacher();
        List<StudentGroup> generated = groups.generate(teacher, contextId, replaceExisting);
        return mapper.toGroupsDTO(contexts.findOwned(teacher, contextId), generated);
    }

    @GetMapping("/{contextId}/groups")
    public GeneratedGroupsDTO groups(@PathVariable Long contextId) {
        GroupingContext context = contexts.findOwned(currentUser.currentTeacher(), contextId);
        return mapper.toGroupsDTO(context, groups.groupsOf(context));
    }

    /**
     * UC19: publishes the proposed groups.
     */
    @PostMapping("/{contextId}/publish")
    public GeneratedGroupsDTO publish(@PathVariable Long contextId) {
        GroupingContext context = groups.publish(currentUser.currentTeacher(), contextId);
        return mapper.toGroupsDTO(context, groups.groupsOf(context));
    }

    /**
     * UC22: defines the end of the activity and the end of the peer-review period.
     */
    @PutMapping("/{contextId}/review-period")
    public GroupingContextDTO scheduleReview(@PathVariable Long contextId,
            @Valid @RequestBody ReviewPeriodRequestDTO request) {
        return toDTO(contexts.scheduleReview(currentUser.currentTeacher(), contextId,
                request.getActivityEndDate(), request.getReviewPeriodEnd()));
    }

    private GroupingContextDTO toDTO(GroupingContext context) {
        return mapper.toDTO(context, contexts.eligibleStudents(context), years.today());
    }
}
