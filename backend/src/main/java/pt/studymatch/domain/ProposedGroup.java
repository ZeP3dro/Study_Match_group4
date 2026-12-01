package pt.studymatch.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * A group being built by the {@link GroupGenerator}. It is not stored: the stored version
 * is {@code StudentGroup}.
 */
public class ProposedGroup {

    private final int number;
    private final int size;
    private final List<ScoredStudent> members = new ArrayList<>();

    ProposedGroup(int number, int size) {
        this.number = number;
        this.size = size;
    }

    void add(ScoredStudent student) {
        members.add(student);
    }

    boolean isFull() {
        return members.size() == size;
    }

    /**
     * How many points the group still needs to reach the class average with all its places taken.
     * The group with the biggest value is the one that most needs a strong student.
     */
    BigDecimal pointsMissing(BigDecimal classAverage) {
        BigDecimal target = classAverage.multiply(BigDecimal.valueOf(size));
        return target.subtract(total());
    }

    private BigDecimal total() {
        BigDecimal total = BigDecimal.ZERO;
        for (ScoredStudent member : members) {
            total = total.add(member.getScore());
        }
        return total;
    }

    public BigDecimal average() {
        return GroupGenerator.averageOf(members);
    }

    public int getNumber() {
        return number;
    }

    public List<ScoredStudent> getMembers() {
        return List.copyOf(members);
    }
}
