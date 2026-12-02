package pt.studymatch.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import pt.studymatch.enums.GroupingStatus;

/**
 * The groups generated for a grouping context, as seen by the teacher.
 */
public class GeneratedGroupsDTO {

    private final Long contextId;
    private final GroupingStatus status;
    private final LocalDateTime generatedAt;
    private final BigDecimal classAverage;
    private final GroupExplanationDTO explanation;
    private final List<StudentGroupDTO> groups;

    public GeneratedGroupsDTO(Long contextId, GroupingStatus status, LocalDateTime generatedAt,
            BigDecimal classAverage, GroupExplanationDTO explanation, List<StudentGroupDTO> groups) {
        this.classAverage = classAverage;
        this.explanation = explanation;
        this.contextId = contextId;
        this.status = status;
        this.generatedAt = generatedAt;
        this.groups = groups;
    }

    public Long getContextId() {
        return contextId;
    }

    public GroupingStatus getStatus() {
        return status;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public BigDecimal getClassAverage() {
        return classAverage;
    }

    public GroupExplanationDTO getExplanation() {
        return explanation;
    }

    public List<StudentGroupDTO> getGroups() {
        return groups;
    }
}
