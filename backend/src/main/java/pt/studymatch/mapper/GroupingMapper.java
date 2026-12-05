package pt.studymatch.mapper;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.GroupMembership;
import pt.studymatch.domain.GroupingContext;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.StudentGroup;
import pt.studymatch.dto.EligibleStudentDTO;
import pt.studymatch.dto.GeneratedGroupsDTO;
import pt.studymatch.dto.GroupColleagueDTO;
import pt.studymatch.dto.GroupMemberDTO;
import pt.studymatch.dto.GroupingContextDTO;
import pt.studymatch.dto.MyGroupDTO;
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
        BigDecimal classAverage = StudentGroup.classAverageOf(groups);
        return new GeneratedGroupsDTO(context.getId(), context.getStatus(), context.getGeneratedAt(),
                classAverage, groups.stream().map(group -> toDTO(group, classAverage)).toList());
    }

    private StudentGroupDTO toDTO(StudentGroup group, BigDecimal classAverage) {
        BigDecimal average = group.average();
        return new StudentGroupDTO(group.getNumber(), average, average.subtract(classAverage),
                group.getMembers().stream().map(this::toDTO).toList());
    }

    private GroupMemberDTO toDTO(GroupMembership member) {
        Student student = member.getStudent();
        return new GroupMemberDTO(student.getId(), student.getNumber(), student.getName(), member.getScore(),
                member.getScoreSource());
    }

    /**
     * The group as the student sees it: only names, never scores or averages.
     */
    public MyGroupDTO toMyGroupDTO(StudentGroup group, Student viewer) {
        GroupingContext context = group.getContext();
        List<GroupColleagueDTO> members = group.getMembers().stream()
                .map(member -> new GroupColleagueDTO(member.getStudent().getName(),
                        member.getStudent().getId().equals(viewer.getId())))
                .toList();
        return new MyGroupDTO(context.getId(), context.getCourseUnit().getName(), context.getActivityName(),
                group.getNumber(), members);
    }

    private EligibleStudentDTO toDTO(Student student) {
        return new EligibleStudentDTO(student.getId(), student.getNumber(), student.getName());
    }
}
