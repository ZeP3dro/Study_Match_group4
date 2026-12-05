package pt.studymatch.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.studymatch.enums.CourseUnitType;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Sprint 3 (#82): tests added after the JaCoCo analysis, which showed that the option-group
 * rules of the study plan (UC06) were weakly covered (39% of the branches of StudyPlan).
 */
class StudyPlanOptionGroupTest {

    private StudyPlan plan;

    /** A 1st year with 54 ECTS of mandatory course units, so there are 6 ECTS left. */
    @BeforeEach
    void createPlanWithFiftyFourEcts() {
        plan = DomainFixtures.studyPlan();
        for (int index = 1; index <= 9; index++) {
            new CourseUnit(plan, "EI10" + index, "UC " + index, 6, 1, 1, CourseUnitType.MANDATORY);
        }
    }

    @Test
    void optionGroupShouldCountOnlyOnceEvenWithSeveralCourseUnits() {
        optional("OP1A", 6, 2, "Opção 1");
        optional("OP1B", 6, 2, "Opção 1");

        assertThat(plan.curricularYearEcts(1)).isEqualTo(60);
    }

    @Test
    void differentOptionGroupsShouldEachCount() {
        optional("OP1A", 6, 2, "Opção 1");

        assertThatThrownBy(() -> optional("OP2A", 6, 2, "Opção 2"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("66 ECTS");
    }

    @Test
    void courseUnitsOfTheSameOptionGroupShouldHaveTheSameEcts() {
        optional("OP1A", 6, 2, "Opção 1");

        assertThatThrownBy(() -> optional("OP1B", 3, 2, "Opção 1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mesmos ECTS e semestre");
    }

    @Test
    void courseUnitsOfTheSameOptionGroupShouldBeInTheSameSemester() {
        optional("OP1A", 6, 2, "Opção 1");

        assertThatThrownBy(() -> optional("OP1B", 6, 1, "Opção 1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mesmos ECTS e semestre");
    }

    @Test
    void optionalCourseUnitShouldNeedAnOptionGroup() {
        assertThatThrownBy(() -> optional("OP1A", 6, 2, " "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("grupo de opção");
    }

    @Test
    void optionGroupNameShouldIgnoreCaseAndSpaces() {
        CourseUnit first = optional("OP1A", 6, 2, "opção 1 ");
        CourseUnit second = optional("OP1B", 6, 2, "OPÇÃO 1");

        assertThat(first.hasSameOptionGroup(second)).isTrue();
        assertThat(first.getOptionGroup()).isEqualTo("OPÇÃO 1");
    }

    @Test
    void mandatoryCourseUnitShouldNeverBelongToAnOptionGroup() {
        CourseUnit optional = optional("OP1A", 6, 2, "Opção 1");
        CourseUnit mandatory = new CourseUnit(plan, "EI201", "UC do 2.º ano", 6, 2, 1,
                CourseUnitType.MANDATORY, "Opção 1");

        assertThat(mandatory.getOptionGroup()).isNull();
        assertThat(mandatory.hasSameOptionGroup(optional)).isFalse();
    }

    @Test
    void eachCurricularYearShouldHaveItsOwnTotal() {
        new CourseUnit(plan, "EI201", "UC do 2.º ano", 12, 2, 1, CourseUnitType.MANDATORY);

        assertThat(plan.curricularYearEcts(1)).isEqualTo(54);
        assertThat(plan.curricularYearEcts(2)).isEqualTo(12);
        assertThat(plan.curricularYearEcts(3)).isZero();
    }

    private CourseUnit optional(String code, int ects, int semester, String optionGroup) {
        return new CourseUnit(plan, code, "Opcional " + code, ects, 1, semester, CourseUnitType.OPTIONAL, optionGroup);
    }
}
