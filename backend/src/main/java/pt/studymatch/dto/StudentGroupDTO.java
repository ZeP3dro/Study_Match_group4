package pt.studymatch.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * A generated group with its members, its average and the difference to the class average,
 * as seen by the teacher (UC19).
 */
public class StudentGroupDTO {

    private final int number;
    private final BigDecimal average;
    private final BigDecimal differenceToClassAverage;
    private final List<GroupMemberDTO> members;

    public StudentGroupDTO(int number, BigDecimal average, BigDecimal differenceToClassAverage,
            List<GroupMemberDTO> members) {
        this.number = number;
        this.average = average;
        this.differenceToClassAverage = differenceToClassAverage;
        this.members = members;
    }

    public BigDecimal getAverage() {
        return average;
    }

    public BigDecimal getDifferenceToClassAverage() {
        return differenceToClassAverage;
    }

    public int getNumber() {
        return number;
    }

    public List<GroupMemberDTO> getMembers() {
        return members;
    }
}
