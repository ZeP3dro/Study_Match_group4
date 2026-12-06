package pt.studymatch.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import pt.studymatch.enums.GroupingStatus;
import pt.studymatch.enums.ReviewState;

/**
 * A grouping context with its eligible students (UC17).
 */
public class GroupingContextDTO {

    private final Long id;
    private final Long courseUnitId;
    private final String courseUnitCode;
    private final String courseUnitName;
    private final String knowledgeAreaName;
    private final String academicYear;
    private final String activityName;
    private final String createdByName;
    private final LocalDateTime createdAt;
    private final LocalDateTime generatedAt;
    private final GroupingStatus status;
    private final LocalDate activityEndDate;
    private final LocalDate reviewPeriodEnd;
    private final ReviewState reviewState;
    private final List<EligibleStudentDTO> eligibleStudents;

    public GroupingContextDTO(Long id, Long courseUnitId, String courseUnitCode, String courseUnitName,
            String knowledgeAreaName, String academicYear, String activityName, String createdByName,
            LocalDateTime createdAt, LocalDateTime generatedAt, GroupingStatus status,
            LocalDate activityEndDate, LocalDate reviewPeriodEnd, ReviewState reviewState,
            List<EligibleStudentDTO> eligibleStudents) {
        this.id = id;
        this.courseUnitId = courseUnitId;
        this.courseUnitCode = courseUnitCode;
        this.courseUnitName = courseUnitName;
        this.knowledgeAreaName = knowledgeAreaName;
        this.academicYear = academicYear;
        this.activityName = activityName;
        this.createdByName = createdByName;
        this.createdAt = createdAt;
        this.generatedAt = generatedAt;
        this.status = status;
        this.activityEndDate = activityEndDate;
        this.reviewPeriodEnd = reviewPeriodEnd;
        this.reviewState = reviewState;
        this.eligibleStudents = eligibleStudents;
    }

    public Long getId() {
        return id;
    }

    public Long getCourseUnitId() {
        return courseUnitId;
    }

    public String getCourseUnitCode() {
        return courseUnitCode;
    }

    public String getCourseUnitName() {
        return courseUnitName;
    }

    public String getKnowledgeAreaName() {
        return knowledgeAreaName;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public String getActivityName() {
        return activityName;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public GroupingStatus getStatus() {
        return status;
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

    public List<EligibleStudentDTO> getEligibleStudents() {
        return eligibleStudents;
    }
}
