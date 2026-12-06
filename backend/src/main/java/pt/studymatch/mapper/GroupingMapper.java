package pt.studymatch.mapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Component;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.GroupBalance;
import pt.studymatch.domain.GroupMembership;
import pt.studymatch.domain.GroupingContext;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.StudentGroup;
import pt.studymatch.dto.EligibleStudentDTO;
import pt.studymatch.dto.GeneratedGroupsDTO;
import pt.studymatch.dto.GroupColleagueDTO;
import pt.studymatch.dto.GroupExplanationDTO;
import pt.studymatch.dto.GroupMemberDTO;
import pt.studymatch.dto.GroupingContextDTO;
import pt.studymatch.dto.MyGroupDTO;
import pt.studymatch.dto.PeerFeedbackDTO;
import pt.studymatch.dto.StudentGroupDTO;
import pt.studymatch.enums.ScoreSource;

/**
 * Converts grouping contexts and groups to the DTOs sent to the teacher and to the student.
 */
@Component
public class GroupingMapper {

    public GroupingContextDTO toDTO(GroupingContext context, List<Student> eligibleStudents, LocalDate today) {
        CourseUnit unit = context.getCourseUnit();
        return new GroupingContextDTO(context.getId(), unit.getId(), unit.getCode(), unit.getName(),
                context.getKnowledgeArea().getName(), context.getAcademicYear().label(),
                context.getActivityName(), context.getCreatedBy().getName(), context.getCreatedAt(),
                context.getGeneratedAt(), context.getStatus(), context.getActivityEndDate(),
                context.getReviewPeriodEnd(), context.reviewState(today),
                eligibleStudents.stream().map(this::toDTO).toList());
    }

    public GeneratedGroupsDTO toGroupsDTO(GroupingContext context, List<StudentGroup> groups) {
        GroupBalance balance = new GroupBalance(groups);
        BigDecimal classAverage = balance.getClassAverage();
        return new GeneratedGroupsDTO(context.getId(), context.getStatus(), context.getGeneratedAt(),
                classAverage, toExplanationDTO(context, balance),
                groups.stream().map(group -> toDTO(group, classAverage)).toList());
    }

    /**
     * UC21: the area used, how balanced the groups are and where the scores come from.
     */
    private GroupExplanationDTO toExplanationDTO(GroupingContext context, GroupBalance balance) {
        return new GroupExplanationDTO(context.getKnowledgeArea().getName(), balance.largestDifference(),
                balance.isBalanced(), balance.studentsWith(ScoreSource.AREA_AVERAGE),
                balance.studentsWith(ScoreSource.UNIVERSITY_AVERAGE),
                balance.studentsWith(ScoreSource.ENTRY_GRADE));
    }

    private StudentGroupDTO toDTO(StudentGroup group, BigDecimal classAverage) {
        BigDecimal average = group.average();
        BigDecimal difference = average == null || classAverage == null ? null : average.subtract(classAverage);
        return new StudentGroupDTO(group.getNumber(), average, difference,
                group.getMembers().stream().map(this::toDTO).toList());
    }

    private GroupMemberDTO toDTO(GroupMembership member) {
        Student student = member.getStudent();
        return new GroupMemberDTO(student.getId(), student.getNumber(), student.getName(), member.getScore(),
                member.getScoreSource());
    }

    /**
     * The group as the student sees it: only names, never scores or averages.
     * The balance of all the groups of the context is given only as "balanced or not".
     */
    public MyGroupDTO toMyGroupDTO(StudentGroup group, Student viewer, GroupBalance balance, LocalDate today,
            BigDecimal groupRating, PeerFeedbackDTO feedback) {
        GroupingContext context = group.getContext();
        List<GroupColleagueDTO> members = group.getMembers().stream()
                .map(member -> new GroupColleagueDTO(member.getStudent().getId(), member.getStudent().getName(),
                        member.getStudent().getId().equals(viewer.getId())))
                .toList();
        return new MyGroupDTO(context.getId(), context.getCourseUnit().getName(), context.getActivityName(),
                group.getNumber(), context.getKnowledgeArea().getName(), balance.numberOfGroups(),
                balance.isBalanced(), members, context.getActivityEndDate(), context.getReviewPeriodEnd(),
                context.reviewState(today), groupRating, feedback);
    }

    private EligibleStudentDTO toDTO(Student student) {
        return new EligibleStudentDTO(student.getId(), student.getNumber(), student.getName());
    }
}
