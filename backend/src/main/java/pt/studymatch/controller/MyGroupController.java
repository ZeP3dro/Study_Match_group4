package pt.studymatch.controller;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.studymatch.domain.GroupBalance;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.StudentGroup;
import pt.studymatch.dto.MyGroupDTO;
import pt.studymatch.mapper.GroupingMapper;
import pt.studymatch.service.CurrentUserService;
import pt.studymatch.service.GroupService;

/**
 * UC20: a student sees their published groups and the names of the other members.
 * UC21: the student also sees the area used and whether the groups are balanced.
 */
@RestController
@RequestMapping("/my-groups")
@PreAuthorize(AccessRules.STUDENT_ONLY)
public class MyGroupController {

    private final GroupService groups;
    private final CurrentUserService currentUser;
    private final GroupingMapper mapper;

    public MyGroupController(GroupService groups, CurrentUserService currentUser, GroupingMapper mapper) {
        this.groups = groups;
        this.currentUser = currentUser;
        this.mapper = mapper;
    }

    @GetMapping
    public List<MyGroupDTO> myGroups() {
        Student student = currentUser.currentStudent();
        return groups.publishedGroupsOf(student).stream()
                .map(group -> toDTO(group, student))
                .toList();
    }

    @GetMapping("/{contextId}")
    public MyGroupDTO myGroup(@PathVariable Long contextId) {
        Student student = currentUser.currentStudent();
        return toDTO(groups.publishedGroupOf(student, contextId), student);
    }

    private MyGroupDTO toDTO(StudentGroup group, Student student) {
        GroupBalance balance = new GroupBalance(groups.groupsOf(group.getContext()));
        return mapper.toMyGroupDTO(group, student, balance);
    }
}
