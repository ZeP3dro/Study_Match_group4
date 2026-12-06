package pt.studymatch.domain;

import java.math.BigDecimal;
import java.util.List;
import pt.studymatch.enums.ScoreSource;

/**
 * Explains a set of generated groups (UC21, team feature): how far each group is from the
 * class average and how many students got their score from each source.
 */
public class GroupBalance {

    /** Groups are considered balanced when no group is more than 1 value away from the class average. */
    public static final BigDecimal BALANCED_LIMIT = BigDecimal.ONE;

    private final List<StudentGroup> groups;
    private final BigDecimal classAverage;

    public GroupBalance(List<StudentGroup> groups) {
        this.groups = List.copyOf(groups);
        this.classAverage = StudentGroup.classAverageOf(groups);
    }

    public BigDecimal getClassAverage() {
        return classAverage;
    }

    public int numberOfGroups() {
        return groups.size();
    }

    /**
     * The biggest distance between a group average and the class average. Zero when there are no groups.
     */
    public BigDecimal largestDifference() {
        BigDecimal largest = BigDecimal.ZERO;
        for (StudentGroup group : groups) {
            BigDecimal average = group.average();
            if (average == null || classAverage == null) {
                continue;
            }
            BigDecimal difference = average.subtract(classAverage).abs();
            if (difference.compareTo(largest) > 0) {
                largest = difference;
            }
        }
        return largest;
    }

    public boolean isBalanced() {
        return largestDifference().compareTo(BALANCED_LIMIT) <= 0;
    }

    /**
     * How many students have a score that comes from the given source.
     */
    public int studentsWith(ScoreSource source) {
        int count = 0;
        for (StudentGroup group : groups) {
            for (GroupMembership member : group.getMembers()) {
                if (member.getScoreSource() == source) {
                    count++;
                }
            }
        }
        return count;
    }
}
