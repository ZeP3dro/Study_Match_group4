package pt.studymatch.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Automatic group generation (UC18).
 *
 * Goal: every group should have an average score as close as possible to the class average,
 * so the groups are balanced and no group gets all the strongest or all the weakest students.
 *
 * How it works:
 * <ol>
 *   <li>The system decides how many groups there are and the size of each one.</li>
 *   <li>The students are ordered from the highest score to the lowest.</li>
 *   <li>One by one, each student goes to the group that is furthest below the class average
 *       and still has a free place.</li>
 * </ol>
 */
public final class GroupGenerator {

    public static final int MAX_GROUP_SIZE = 5;
    public static final int MIN_STUDENTS = 2;

    private GroupGenerator() {
    }

    /**
     * Sizes of the groups for a number of students. The number of groups is the smallest one
     * that keeps every group with at most 5 students, and the students are divided evenly,
     * so the sizes never differ by more than one.
     *
     * This gives groups of 4 or 5 whenever that is possible (23 → 5 + 5 + 5 + 4 + 4).
     * With 2, 3, 6, 7 or 11 students it is impossible, so smaller groups are used
     * (6 → 3 + 3, 7 → 4 + 3, 11 → 4 + 4 + 3).
     */
    public static List<Integer> groupSizes(int numberOfStudents) {
        if (numberOfStudents < MIN_STUDENTS) {
            throw new IllegalArgumentException("São precisos pelo menos 2 estudantes para formar grupos.");
        }
        int numberOfGroups = (numberOfStudents + MAX_GROUP_SIZE - 1) / MAX_GROUP_SIZE;
        int smallerSize = numberOfStudents / numberOfGroups;
        int groupsWithOneMore = numberOfStudents % numberOfGroups;

        List<Integer> sizes = new ArrayList<>();
        for (int group = 0; group < numberOfGroups; group++) {
            sizes.add(group < groupsWithOneMore ? smallerSize + 1 : smallerSize);
        }
        return sizes;
    }

    /**
     * Distributes the students by the groups. Every student is placed in exactly one group.
     */
    public static List<ProposedGroup> generate(List<ScoredStudent> students) {
        checkNoDuplicates(students);
        List<ProposedGroup> groups = emptyGroups(groupSizes(students.size()));
        BigDecimal classAverage = averageOf(students);

        for (ScoredStudent student : fromHighestToLowestScore(students)) {
            groupThatNeedsItMost(groups, classAverage).add(student);
        }
        return groups;
    }

    /**
     * Average score of the students, with 2 decimal places.
     */
    public static BigDecimal averageOf(List<ScoredStudent> students) {
        BigDecimal total = BigDecimal.ZERO;
        for (ScoredStudent student : students) {
            total = total.add(student.getScore());
        }
        return total.divide(BigDecimal.valueOf(students.size()), 2, RoundingMode.HALF_UP);
    }

    private static void checkNoDuplicates(List<ScoredStudent> students) {
        Set<String> numbers = new HashSet<>();
        for (ScoredStudent student : students) {
            if (!numbers.add(student.getStudent().getNumber())) {
                throw new IllegalArgumentException("O estudante " + student.getStudent().getNumber()
                        + " aparece mais do que uma vez na lista.");
            }
        }
    }

    private static List<ProposedGroup> emptyGroups(List<Integer> sizes) {
        List<ProposedGroup> groups = new ArrayList<>();
        for (int index = 0; index < sizes.size(); index++) {
            groups.add(new ProposedGroup(index + 1, sizes.get(index)));
        }
        return groups;
    }

    /**
     * Students with the same score are ordered by number, so the result is always the same.
     */
    private static List<ScoredStudent> fromHighestToLowestScore(List<ScoredStudent> students) {
        Comparator<ScoredStudent> byScore = Comparator.comparing(ScoredStudent::getScore).reversed();
        Comparator<ScoredStudent> byNumber = Comparator.comparing(student -> student.getStudent().getNumber());
        return students.stream().sorted(byScore.thenComparing(byNumber)).toList();
    }

    private static ProposedGroup groupThatNeedsItMost(List<ProposedGroup> groups, BigDecimal classAverage) {
        ProposedGroup chosen = null;
        for (ProposedGroup group : groups) {
            if (group.isFull()) {
                continue;
            }
            if (chosen == null
                    || group.pointsMissing(classAverage).compareTo(chosen.pointsMissing(classAverage)) > 0) {
                chosen = group;
            }
        }
        return chosen;
    }
}
