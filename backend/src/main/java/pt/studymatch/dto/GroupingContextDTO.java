package pt.studymatch.dto;

import java.time.LocalDateTime;
import java.util.List;
import pt.studymatch.enums.GroupingStatus;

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
    private final List<EligibleStudentDTO> eligibleStudents;

    public GroupingContextDTO(Long id, Long courseUnitId, String courseUnitCode, String courseUnitName,
            String knowledgeAreaName, String academicYear, String activityName, String createdByName,
            LocalDateTime createdAt, LocalDateTime generatedAt, GroupingStatus status,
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

    public List<EligibleStudentDTO> getEligibleStudents() {
        return eligibleStudents;
    }
}
