package pt.studymatch.dto;

import java.util.List;

/**
 * The published group of a student (UC20). It only has names: grades, scores and averages
 * of the colleagues are never sent to a student.
 */
public class MyGroupDTO {

    private final Long contextId;
    private final String courseUnitName;
    private final String activityName;
    private final int groupNumber;
    private final List<GroupColleagueDTO> members;

    public MyGroupDTO(Long contextId, String courseUnitName, String activityName, int groupNumber,
            List<GroupColleagueDTO> members) {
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

    public List<GroupColleagueDTO> getMembers() {
        return members;
    }
}
