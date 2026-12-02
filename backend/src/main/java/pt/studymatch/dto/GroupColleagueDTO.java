package pt.studymatch.dto;

/**
 * A member of a group as seen by a student: only the name, and whether it is the student.
 */
public class GroupColleagueDTO {

    private final String name;
    private final boolean me;

    public GroupColleagueDTO(String name, boolean me) {
        this.name = name;
        this.me = me;
    }

    public String getName() {
        return name;
    }

    public boolean getMe() {
        return me;
    }
}
