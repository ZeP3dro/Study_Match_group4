package pt.studymatch.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import pt.studymatch.enums.ReviewState;

/**
 * The published group of a student (UC20). It only has names: grades, scores and averages
 * of the colleagues are never sent to a student.
 *
 * UC21: the student also sees the knowledge area used and whether the groups are balanced,
 * but never the numbers behind it.
 *
 * UC22: after the review period closes, the student sees what the colleagues said about them,
 * always without the name of who said it.
 */
public class MyGroupDTO {

    private final Long contextId;
    private final String courseUnitName;
    private final String activityName;
    private final int groupNumber;
    private final String knowledgeAreaName;
    private final int numberOfGroups;
    private final boolean balanced;
    private final List<GroupColleagueDTO> members;
    private final LocalDate activityEndDate;
    private final LocalDate reviewPeriodEnd;
    private final ReviewState reviewState;
    private final BigDecimal groupRating;
    private final PeerFeedbackDTO feedback;

    public MyGroupDTO(Long contextId, String courseUnitName, String activityName, int groupNumber,
            String knowledgeAreaName, int numberOfGroups, boolean balanced, List<GroupColleagueDTO> members,
            LocalDate activityEndDate, LocalDate reviewPeriodEnd, ReviewState reviewState, BigDecimal groupRating,
            PeerFeedbackDTO feedback) {
        this.knowledgeAreaName = knowledgeAreaName;
        this.numberOfGroups = numberOfGroups;
        this.balanced = balanced;
        this.contextId = contextId;
        this.courseUnitName = courseUnitName;
        this.activityName = activityName;
        this.groupNumber = groupNumber;
        this.members = members;
        this.activityEndDate = activityEndDate;
        this.reviewPeriodEnd = reviewPeriodEnd;
        this.reviewState = reviewState;
        this.groupRating = groupRating;
        this.feedback = feedback;
    }

    public Long getContextId() {
        return contextId;
    }

    public String getCourseUnitName() {
        return courseUnitName;
    }

    public String getActivityName() {
        return activityName;
    }

    public int getGroupNumber() {
        return groupNumber;
    }

    public String getKnowledgeAreaName() {
        return knowledgeAreaName;
    }

    public int getNumberOfGroups() {
        return numberOfGroups;
    }

    public boolean getBalanced() {
        return balanced;
    }

    public List<GroupColleagueDTO> getMembers() {
        return members;
    }

    public LocalDate getActivityEndDate() {
        return activityEndDate;
    }

    public LocalDate getReviewPeriodEnd() {
        return reviewPeriodEnd;
    }

    public ReviewState getReviewState() {
        return reviewState;
    }

    /** Overall rating of the group, from 1 to 5. Null until the period closes or with fewer than 3 ratings. */
    public BigDecimal getGroupRating() {
        return groupRating;
    }

    /** Null until the review period closes. */
    public PeerFeedbackDTO getFeedback() {
        return feedback;
    }
}
