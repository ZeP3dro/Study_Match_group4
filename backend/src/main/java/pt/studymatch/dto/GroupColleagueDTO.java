package pt.studymatch.dto;

/**
 * A member of a group as seen by a student: only the name, and whether it is the student.
 * The id is needed to review the colleague (UC22).
 */
public class GroupColleagueDTO {

    private final Long studentId;
    private final String name;
    private final boolean me;

    public GroupColleagueDTO(Long studentId, String name, boolean me) {
        this.studentId = studentId;
        this.name = name;
        this.me = me;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public boolean getMe() {
        return me;
    }
}
