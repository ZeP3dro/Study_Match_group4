package pt.studymatch.domain;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import pt.studymatch.enums.ScoreSource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Sprint 3 (#78, UC21): explanation of the generated groups. */
class GroupBalanceTest {

    private final GroupingContext context = DomainFixtures.context(DomainFixtures.area("Engenharia de Software"));
    private int nextStudentNumber = 40001;

    @Test
    void shouldCalculateTheClassAverageAndTheLargestDifference() {
        StudentGroup first = group(1, 16, 14);
        StudentGroup second = group(2, 13, 13);

        GroupBalance balance = new GroupBalance(List.of(first, second));

        assertThat(balance.getClassAverage()).isEqualByComparingTo("14");
        assertThat(first.average()).isEqualByComparingTo("15");
        assertThat(balance.largestDifference()).isEqualByComparingTo("1");
        assertThat(balance.numberOfGroups()).isEqualTo(2);
    }

    @Test
    void groupsUpToOneValueFromTheClassAverageShouldBeBalanced() {
        assertThat(new GroupBalance(List.of(group(1, 16, 14), group(2, 13, 13))).isBalanced()).isTrue();
    }

    @Test
    void groupsFurtherThanOneValueFromTheClassAverageShouldNotBeBalanced() {
        assertThat(new GroupBalance(List.of(group(1, 18, 18), group(2, 12, 12))).isBalanced()).isFalse();
    }

    @Test
    void shouldCountTheStudentsOfEachScoreSource() {
        StudentGroup group = new StudentGroup(context, 1);
        group.addMember(newStudent(), new BigDecimal("15"), ScoreSource.AREA_AVERAGE);
        group.addMember(newStudent(), new BigDecimal("14"), ScoreSource.AREA_AVERAGE);
        group.addMember(newStudent(), new BigDecimal("13"), ScoreSource.UNIVERSITY_AVERAGE);
        group.addMember(newStudent(), new BigDecimal("15.2"), ScoreSource.ENTRY_GRADE);

        GroupBalance balance = new GroupBalance(List.of(group));

        assertThat(balance.studentsWith(ScoreSource.AREA_AVERAGE)).isEqualTo(2);
        assertThat(balance.studentsWith(ScoreSource.UNIVERSITY_AVERAGE)).isEqualTo(1);
        assertThat(balance.studentsWith(ScoreSource.ENTRY_GRADE)).isEqualTo(1);
    }

    @Test
    void sameStudentShouldNotBeAddedTwiceToAGroup() {
        StudentGroup group = new StudentGroup(context, 1);
        Student student = newStudent();
        group.addMember(student, new BigDecimal("15"), ScoreSource.AREA_AVERAGE);

        assertThatThrownBy(() -> group.addMember(student, new BigDecimal("15"), ScoreSource.AREA_AVERAGE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("já pertence a este grupo");
    }

    private StudentGroup group(int number, double... scores) {
        StudentGroup group = new StudentGroup(context, number);
        for (double score : scores) {
            group.addMember(newStudent(), BigDecimal.valueOf(score), ScoreSource.AREA_AVERAGE);
        }
        return group;
    }

    private Student newStudent() {
        return DomainFixtures.student(String.valueOf(nextStudentNumber++), 150);
    }
}
