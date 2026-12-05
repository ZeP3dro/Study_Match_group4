package pt.studymatch.mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import pt.studymatch.domain.AcademicYear;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.GroupingContext;
import pt.studymatch.domain.KnowledgeArea;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.StudentGroup;
import pt.studymatch.domain.StudyPlan;
import pt.studymatch.domain.Teacher;
import pt.studymatch.dto.GeneratedGroupsDTO;
import pt.studymatch.enums.CourseUnitType;
import pt.studymatch.enums.ScoreSource;
import static org.assertj.core.api.Assertions.assertThat;

class GroupingMapperTest {

    private final GroupingMapper mapper = new GroupingMapper();
    private final GroupingContext context = context();

    @Test
    void shouldRepresentAnEmptyGroupWithoutInventingAnAverage() {
        GeneratedGroupsDTO result = mapper.toGroupsDTO(context, List.of(new StudentGroup(context, 1)));

        assertThat(result.getClassAverage()).isNull();
        assertThat(result.getGroups().getFirst().getAverage()).isNull();
        assertThat(result.getGroups().getFirst().getDifferenceToClassAverage()).isNull();
        assertThat(result.getGroups().getFirst().getMembers()).isEmpty();
        assertThat(result.getExplanation().getBalanced()).isTrue();
    }

    @Test
    void shouldIgnoreEmptyGroupsWhenCalculatingTheBalanceOfPopulatedGroups() {
        StudentGroup populated = new StudentGroup(context, 2);
        Student student = new Student("40001", "Estudante", "encoded", 2024, 150);
        ReflectionTestUtils.setField(student, "id", 1L);
        populated.addMember(student, new BigDecimal("15"), ScoreSource.ENTRY_GRADE);

        GeneratedGroupsDTO result = mapper.toGroupsDTO(context,
                List.of(new StudentGroup(context, 1), populated));

        assertThat(result.getClassAverage()).isEqualByComparingTo("15");
        assertThat(result.getGroups().getFirst().getDifferenceToClassAverage()).isNull();
        assertThat(result.getGroups().get(1).getAverage()).isEqualByComparingTo("15");
        assertThat(result.getGroups().get(1).getDifferenceToClassAverage()).isEqualByComparingTo("0");
        assertThat(result.getExplanation().getLargestDifference()).isEqualByComparingTo("0");
    }

    @Test
    void shouldRepresentAContextBeforeGroupsHaveBeenGenerated() {
        GeneratedGroupsDTO result = mapper.toGroupsDTO(context, List.of());

        assertThat(result.getClassAverage()).isNull();
        assertThat(result.getGroups()).isEmpty();
        assertThat(result.getExplanation().getLargestDifference()).isEqualByComparingTo("0");
    }

    private static GroupingContext context() {
        StudyPlan plan = new StudyPlan("Engenharia Informática", 3, 180);
        CourseUnit unit = new CourseUnit(plan, "EI202", "UC", 6, 1, 1, CourseUnitType.MANDATORY);
        unit.setKnowledgeArea(new KnowledgeArea("Engenharia de Software", ""));
        Teacher teacher = new Teacher("23456", "Docente", "encoded", "Informática");
        return new GroupingContext(unit, AcademicYear.startingIn(2026), "Trabalho", teacher,
                LocalDateTime.of(2026, 12, 1, 10, 0));
    }
}
