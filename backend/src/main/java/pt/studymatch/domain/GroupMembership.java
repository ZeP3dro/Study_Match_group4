package pt.studymatch.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import pt.studymatch.enums.ScoreSource;

/**
 * A student in a generated group. The score and its source are stored as they were when the
 * groups were generated, so the explanation does not change if grades change later.
 */
@Entity
@Table(name = "group_memberships",
        uniqueConstraints = @UniqueConstraint(columnNames = {"group_id", "student_id"}))
public class GroupMembership {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private StudentGroup group;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "score", nullable = false, precision = 4, scale = 2)
    private BigDecimal score;

    @Enumerated(EnumType.STRING)
    @Column(name = "score_source", nullable = false, length = 20)
    private ScoreSource scoreSource;

    protected GroupMembership() {
    }

    GroupMembership(StudentGroup group, Student student, BigDecimal score, ScoreSource scoreSource) {
        this.group = group;
        this.student = student;
        this.score = score;
        this.scoreSource = scoreSource;
    }

    /**
     * Average score of some members, with 2 decimal places. Used for a group and for the whole class.
     */
    public static BigDecimal averageOf(List<GroupMembership> members) {
        if (members.isEmpty()) {
            return null;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (GroupMembership member : members) {
            total = total.add(member.getScore());
        }
        return total.divide(BigDecimal.valueOf(members.size()), 2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public StudentGroup getGroup() {
        return group;
    }

    public Student getStudent() {
        return student;
    }

    public BigDecimal getScore() {
        return score;
    }

    public ScoreSource getScoreSource() {
        return scoreSource;
    }
}
