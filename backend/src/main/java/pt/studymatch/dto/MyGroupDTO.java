package pt.studymatch.dto;

import java.util.List;

/**
 * The published group of a student (UC20). It only has names: grades, scores and averages
 * of the colleagues are never sent to a student.
 *
 * UC21: the student also sees the knowledge area used and whether the groups are balanced,
 * but never the numbers behind it.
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

    public MyGroupDTO(Long contextId, String courseUnitName, String activityName, int groupNumber,
            String knowledgeAreaName, int numberOfGroups, boolean balanced, List<GroupColleagueDTO> members) {
        this.knowledgeAreaName = knowledgeAreaName;
        this.numberOfGroups = numberOfGroups;
        this.balanced = balanced;
        this.contextId = contextId;
        this.courseUnitName = courseUnitName;
        this.activityName = activityName;
        this.groupNumber = groupNumber;
        this.members = members;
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
}
