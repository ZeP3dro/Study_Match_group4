package pt.studymatch.dto;

import java.util.List;

/**
 * A generated group with its members, as seen by the teacher.
 */
public class StudentGroupDTO {

    private final int number;
    private final List<GroupMemberDTO> members;

    public StudentGroupDTO(int number, List<GroupMemberDTO> members) {
        this.number = number;
        this.members = members;
    }

    public int getNumber() {
        return number;
    }

    public List<GroupMemberDTO> getMembers() {
        return members;
    }
}
