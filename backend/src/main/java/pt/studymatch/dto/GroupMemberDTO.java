package pt.studymatch.dto;

import java.math.BigDecimal;
import pt.studymatch.enums.ScoreSource;

/**
 * A member of a group as seen by the teacher: with the score and where it comes from.
 */
public class GroupMemberDTO {

    private final Long studentId;
    private final String number;
    private final String name;
    private final BigDecimal score;
    private final ScoreSource scoreSource;

    public GroupMemberDTO(Long studentId, String number, String name, BigDecimal score, ScoreSource scoreSource) {
        this.studentId = studentId;
        this.number = number;
        this.name = name;
        this.score = score;
        this.scoreSource = scoreSource;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getNumber() {
        return number;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getScore() {
        return score;
    }

    public ScoreSource getScoreSource() {
        return scoreSource;
    }
}
