package pt.studymatch.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import pt.studymatch.enums.ScoreSource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Sprint 3 (#73, UC18): automatic group generation. */
class GroupGeneratorTest {

    private static final Set<Integer> IMPOSSIBLE_WITH_FOUR_OR_FIVE = Set.of(2, 3, 6, 7, 11);

    @Test
    void twentyThreeStudentsShouldGiveThreeGroupsOfFiveAndTwoOfFour() {
        assertThat(GroupGenerator.groupSizes(23)).containsExactly(5, 5, 5, 4, 4);
    }

    @ParameterizedTest
    @CsvSource({"4, '4'", "5, '5'", "8, '4,4'", "9, '5,4'", "10, '5,5'", "12, '4,4,4'", "21, '5,4,4,4,4'",
        "30, '5,5,5,5,5,5'"})
    void shouldUseGroupsOfFourOrFive(int students, String expectedSizes) {
        assertThat(sizesAsText(students)).isEqualTo(expectedSizes);
    }

    @ParameterizedTest
    @CsvSource({"2, '2'", "3, '3'", "6, '3,3'", "7, '4,3'", "11, '4,4,3'"})
    void shouldUseSmallerGroupsWhenFourOrFiveIsImpossible(int students, String expectedSizes) {
        assertThat(sizesAsText(students)).isEqualTo(expectedSizes);
    }

    @Test
    void everySizeDistributionFromTwoToThirtyStudentsShouldFollowTheRules() {
        for (int students = 2; students <= 30; students++) {
            List<Integer> sizes = GroupGenerator.groupSizes(students);
            int smallest = sizes.stream().mapToInt(Integer::intValue).min().orElseThrow();
            int largest = sizes.stream().mapToInt(Integer::intValue).max().orElseThrow();

            assertThat(sizes.stream().mapToInt(Integer::intValue).sum()).isEqualTo(students);
            assertThat(largest).isLessThanOrEqualTo(5);
            assertThat(largest - smallest).isLessThanOrEqualTo(1);
            if (IMPOSSIBLE_WITH_FOUR_OR_FIVE.contains(students)) {
                assertThat(smallest).isGreaterThanOrEqualTo(2);
            } else {
                assertThat(smallest).isGreaterThanOrEqualTo(4);
            }
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1})
    void fewerThanTwoStudentsShouldBeRefused(int students) {
        assertThatThrownBy(() -> GroupGenerator.groupSizes(students))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("pelo menos 2 estudantes");
    }

    @Test
    void everyStudentShouldBeInExactlyOneGroup() {
        List<ScoredStudent> students = classOf(23);

        List<ProposedGroup> groups = GroupGenerator.generate(students);

        List<String> assigned = new ArrayList<>();
        for (ProposedGroup group : groups) {
            for (ScoredStudent member : group.getMembers()) {
                assigned.add(member.getStudent().getNumber());
            }
        }
        assertThat(assigned).hasSize(23);
        assertThat(new HashSet<>(assigned)).hasSize(23);
        assertThat(groups).extracting(group -> group.getMembers().size()).containsExactly(5, 5, 5, 4, 4);
    }

    @Test
    void groupAveragesShouldBeCloseToTheClassAverage() {
        List<ScoredStudent> students = classOf(23);
        BigDecimal classAverage = GroupGenerator.averageOf(students);

        List<ProposedGroup> groups = GroupGenerator.generate(students);

        for (ProposedGroup group : groups) {
            BigDecimal difference = group.average().subtract(classAverage).abs();
            assertThat(difference).isLessThanOrEqualTo(new BigDecimal("0.50"));
        }
    }

    @Test
    void strongestStudentsShouldNotBeInTheSameGroup() {
        List<ScoredStudent> students = List.of(scored(1, 20), scored(2, 19), scored(3, 18), scored(4, 17),
                scored(5, 11), scored(6, 11), scored(7, 10), scored(8, 10));

        List<ProposedGroup> groups = GroupGenerator.generate(students);

        assertThat(groups).hasSize(2);
        assertThat(groups.get(0).average()).isEqualByComparingTo("14.5");
        assertThat(groups.get(1).average()).isEqualByComparingTo("14.5");
    }

    @Test
    void coldStartStudentsShouldBeIncludedLikeTheOthers() {
        List<ScoredStudent> students = new ArrayList<>(classOf(7));
        students.add(new ScoredStudent(DomainFixtures.student("50001", 152), new BigDecimal("15.2"),
                ScoreSource.ENTRY_GRADE));

        List<ProposedGroup> groups = GroupGenerator.generate(students);

        long coldStartMembers = groups.stream()
                .flatMap(group -> group.getMembers().stream())
                .filter(member -> member.getSource() == ScoreSource.ENTRY_GRADE)
                .count();
        assertThat(coldStartMembers).isEqualTo(1);
        assertThat(groups).extracting(group -> group.getMembers().size()).containsExactly(4, 4);
    }

    @Test
    void sameStudentTwiceShouldBeRefused() {
        List<ScoredStudent> students = List.of(scored(1, 15), scored(2, 14), scored(1, 15));

        assertThatThrownBy(() -> GroupGenerator.generate(students))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mais do que uma vez");
    }

    @Test
    void sameStudentsShouldAlwaysGiveTheSameGroups() {
        List<ScoredStudent> students = classOf(23);

        assertThat(numbersByGroup(GroupGenerator.generate(students)))
                .isEqualTo(numbersByGroup(GroupGenerator.generate(students)));
    }

    /** A class with scores between 10 and 18, spread in a fixed way. */
    private List<ScoredStudent> classOf(int howMany) {
        List<ScoredStudent> students = new ArrayList<>();
        for (int index = 0; index < howMany; index++) {
            students.add(scored(index + 1, 10 + (index * 7) % 9));
        }
        return students;
    }

    private ScoredStudent scored(int number, double score) {
        Student student = DomainFixtures.student(String.valueOf(40000 + number), 150);
        return new ScoredStudent(student, BigDecimal.valueOf(score), ScoreSource.AREA_AVERAGE);
    }

    private String sizesAsText(int students) {
        return String.join(",", GroupGenerator.groupSizes(students).stream().map(String::valueOf).toList());
    }

    private List<List<String>> numbersByGroup(List<ProposedGroup> groups) {
        return groups.stream()
                .map(group -> group.getMembers().stream().map(member -> member.getStudent().getNumber()).toList())
                .toList();
    }
}
