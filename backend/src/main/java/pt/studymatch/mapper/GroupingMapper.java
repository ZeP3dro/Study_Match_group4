package pt.studymatch.mapper;

import java.util.List;
import org.springframework.stereotype.Component;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.GroupMembership;
import pt.studymatch.domain.GroupingContext;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.StudentGroup;
import pt.studymatch.dto.EligibleStudentDTO;
import pt.studymatch.dto.GeneratedGroupsDTO;
import pt.studymatch.dto.GroupMemberDTO;
import pt.studymatch.dto.GroupingContextDTO;
import pt.studymatch.dto.StudentGroupDTO;

/**
 * Converts grouping contexts and groups to the DTOs sent to the teacher and to the student.
 */
@Component
public class GroupingMapper {

    public GroupingContextDTO toDTO(GroupingContext context, List<Student> eligibleStudents) {
        CourseUnit unit = context.getCourseUnit();
        return new GroupingContextDTO(context.getId(), unit.getId(), unit.getCode(), unit.getName(),
                context.getKnowledgeArea().getName(), context.getAcademicYear().label(),
                context.getActivityName(), context.getCreatedBy().getName(), context.getCreatedAt(),
                context.getGeneratedAt(), context.getStatus(),
                eligibleStudents.stream().map(this::toDTO).toList());
    }

    public GeneratedGroupsDTO toGroupsDTO(GroupingContext context, List<StudentGroup> groups) {
        return new GeneratedGroupsDTO(context.getId(), context.getStatus(), context.getGeneratedAt(),
                groups.stream().map(this::toDTO).toList());
    }

    private StudentGroupDTO toDTO(StudentGroup group) {
        return new StudentGroupDTO(group.getNumber(), group.getMembers().stream().map(this::toDTO).toList());
    }

    private GroupMemberDTO toDTO(GroupMembership member) {
        Student student = member.getStudent();
        return new GroupMemberDTO(student.getId(), student.getNumber(), student.getName(), member.getScore(),
                member.getScoreSource());
    }

    private EligibleStudentDTO toDTO(Student student) {
        return new EligibleStudentDTO(student.getId(), student.getNumber(), student.getName());
    }
}
