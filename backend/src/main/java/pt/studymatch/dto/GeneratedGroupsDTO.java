package pt.studymatch.dto;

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
    private final List<StudentGroupDTO> groups;

    public GeneratedGroupsDTO(Long contextId, GroupingStatus status, LocalDateTime generatedAt,
            List<StudentGroupDTO> groups) {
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

    public List<StudentGroupDTO> getGroups() {
        return groups;
    }
}
