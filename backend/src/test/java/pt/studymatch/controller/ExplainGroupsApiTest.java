package pt.studymatch.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.Student;
import pt.studymatch.service.StudentService.RegisteredStudent;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sprint 3 (#78, UC21, team feature): explain group formation. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ExplainGroupsApiTest extends GroupingApiTestSupport {

    private MockHttpSession teacher;
    private MockHttpSession memberOfTheGroup;
    private long contextId;

    /** Four students: one with area average, one with university average and two with entry grade only. */
    @BeforeEach
    void prepareGroupsWithTheThreeScoreSources() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        Student withAreaGrade = enrolledStudent("Com Média da Área", 120, unit);
        gradeLastYear(withAreaGrade, FIRST_YEAR_UNIT_OF_SAME_AREA, 16);
        Student withOtherGrade = enrolledStudent("Com Média Global", 120, unit);
        gradeLastYear(withOtherGrade, FIRST_YEAR_UNIT_OF_OTHER_AREA, 14);
        enrolledStudent("Só Nota de Ingresso", 150, unit);
        RegisteredStudent registered = students.register("Joana Silva", previousYear().getStartYear(), 160);
        enrolments.enrol(registered.getStudent().getId(), unit.getId(), academicYears.current().getId());

        teacher = signInAsTeacher();
        contextId = createdContextId(teacher, unit);
        generate(teacher, contextId, false).andExpect(status().isCreated());
        publish(teacher, contextId).andExpect(status().isOk());
        memberOfTheGroup = signIn(registered.getStudent().getNumber(), registered.getInitialPassword());
    }

    @Test
    void teacherShouldSeeTheAreaTheAveragesAndTheScoreSources() throws Exception {
        mvc.perform(get("/grouping-contexts/" + contextId + "/groups").session(teacher))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.classAverage").value(15.25))
                .andExpect(jsonPath("$.groups[0].average").value(15.25))
                .andExpect(jsonPath("$.explanation.knowledgeAreaName").value(containsString("Engenharia de Software")))
                .andExpect(jsonPath("$.explanation.largestDifference").value(0))
                .andExpect(jsonPath("$.explanation.balanced").value(true))
                .andExpect(jsonPath("$.explanation.studentsWithAreaAverage").value(1))
                .andExpect(jsonPath("$.explanation.studentsWithUniversityAverage").value(1))
                .andExpect(jsonPath("$.explanation.studentsWithEntryGrade").value(2))
                .andExpect(jsonPath("$.groups[0].members[?(@.name == 'Com Média da Área')].scoreSource")
                        .value("AREA_AVERAGE"));
    }

    @Test
    void studentShouldSeeTheAreaAndTheBalanceButNeverAverages() throws Exception {
        String response = mvc.perform(get("/my-groups/" + contextId).session(memberOfTheGroup))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.knowledgeAreaName").value(containsString("Engenharia de Software")))
                .andExpect(jsonPath("$.numberOfGroups").value(1))
                .andExpect(jsonPath("$.balanced").value(true))
                .andReturn().getResponse().getContentAsString();

        assertThat(response).doesNotContainIgnoringCase("average");
        assertThat(response).doesNotContainIgnoringCase("score");
        assertThat(response).doesNotContain("15.25");
    }
}
