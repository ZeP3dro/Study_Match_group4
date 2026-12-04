package pt.studymatch.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.Student;
import pt.studymatch.enums.StudentStatus;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sprint 3 (#74, UC18): generated groups are stored and can be consulted later. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class GroupGenerationApiTest extends GroupingApiTestSupport {

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void generatedGroupsShouldBeSavedAndReturnedInALaterRequest() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(23, unit);
        MockHttpSession teacher = signInAsTeacher();
        long contextId = createdContextId(teacher, unit);

        generate(teacher, contextId, false)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PROPOSED"))
                .andExpect(jsonPath("$.generatedAt").isNotEmpty())
                .andExpect(jsonPath("$.groups.length()").value(5));

        // Empties the memory of Hibernate, so the next request really reads from the database.
        entityManager.flush();
        entityManager.clear();

        JsonNode stored = bodyOf(mvc.perform(get("/grouping-contexts/" + contextId + "/groups").session(teacher))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PROPOSED"))
                .andReturn());
        assertThat(sizesOf(stored)).containsExactly(5, 5, 5, 4, 4);
        assertThat(studentIdsOf(stored)).hasSize(23);
        assertThat(new HashSet<>(studentIdsOf(stored))).hasSize(23);
    }

    @Test
    void membersShouldKeepTheScoreAndItsSource() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        Student withAreaGrade = enrolledStudent("Com Média da Área", 120, unit);
        gradeLastYear(withAreaGrade, FIRST_YEAR_UNIT_OF_SAME_AREA, 17);
        Student withOtherGrade = enrolledStudent("Com Média Global", 120, unit);
        gradeLastYear(withOtherGrade, FIRST_YEAR_UNIT_OF_OTHER_AREA, 13);
        enrolledStudent("Só Nota de Ingresso", 152, unit);
        MockHttpSession teacher = signInAsTeacher();
        long contextId = createdContextId(teacher, unit);

        generate(teacher, contextId, false)
                .andExpect(jsonPath("$.groups.length()").value(1))
                .andExpect(jsonPath("$.groups[0].members[?(@.name == 'Com Média da Área')].score").value(17.0))
                .andExpect(jsonPath("$.groups[0].members[?(@.name == 'Com Média da Área')].scoreSource")
                        .value("AREA_AVERAGE"))
                .andExpect(jsonPath("$.groups[0].members[?(@.name == 'Com Média Global')].score").value(13.0))
                .andExpect(jsonPath("$.groups[0].members[?(@.name == 'Com Média Global')].scoreSource")
                        .value("UNIVERSITY_AVERAGE"))
                .andExpect(jsonPath("$.groups[0].members[?(@.name == 'Só Nota de Ingresso')].score").value(15.2))
                .andExpect(jsonPath("$.groups[0].members[?(@.name == 'Só Nota de Ingresso')].scoreSource")
                        .value("ENTRY_GRADE"));
    }

    @Test
    void generatingAgainShouldNeedConfirmation() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(9, unit);
        MockHttpSession teacher = signInAsTeacher();
        long contextId = createdContextId(teacher, unit);
        generate(teacher, contextId, false);

        generate(teacher, contextId, false)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("Já existe uma proposta de grupos")));
    }

    @Test
    void confirmedRegenerationShouldReplaceThePreviousGroups() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(9, unit);
        MockHttpSession teacher = signInAsTeacher();
        long contextId = createdContextId(teacher, unit);
        generate(teacher, contextId, false);
        // A new student arrives, so the new generation must have 10 students instead of 9.
        enrolledStudent("Estudante Novo", 150, unit);

        generate(teacher, contextId, true).andExpect(status().isCreated());

        entityManager.flush();
        entityManager.clear();
        JsonNode stored = bodyOf(mvc.perform(get("/grouping-contexts/" + contextId + "/groups").session(teacher))
                .andReturn());
        assertThat(sizesOf(stored)).containsExactly(5, 5);
        assertThat(new HashSet<>(studentIdsOf(stored))).hasSize(10);
    }

    @Test
    void contextWithoutGroupsShouldReturnAnEmptyList() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(4, unit);
        MockHttpSession teacher = signInAsTeacher();
        long contextId = createdContextId(teacher, unit);

        mvc.perform(get("/grouping-contexts/" + contextId + "/groups").session(teacher))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NOT_GENERATED"))
                .andExpect(jsonPath("$.groups.length()").value(0));
    }

    @Test
    void generationShouldFailWhenThereAreNoLongerTwoEligibleStudents() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolledStudent("Estudante Ativo", 150, unit);
        Student other = enrolledStudent("Estudante Que Desiste", 150, unit);
        MockHttpSession teacher = signInAsTeacher();
        long contextId = createdContextId(teacher, unit);
        students.changeStatus(other.getId(), StudentStatus.DROPPED_OUT);

        generate(teacher, contextId, false)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("pelo menos 2 estudantes")));
    }

    @Test
    void onlyTheTeacherOfTheContextShouldGenerateAndSeeTheGroups() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(4, unit);
        long contextId = createdContextId(signInAsTeacher(), unit);
        MockHttpSession otherTeacher = signInAsAnotherTeacher();

        generate(otherTeacher, contextId, false).andExpect(status().isForbidden());
        generate(signInAsStudent(), contextId, false).andExpect(status().isForbidden());
        mvc.perform(get("/grouping-contexts/" + contextId + "/groups").session(otherTeacher))
                .andExpect(status().isForbidden());
        mvc.perform(get("/grouping-contexts/" + contextId + "/groups").session(signInAsStudent()))
                .andExpect(status().isForbidden());
    }

    @Test
    void unknownContextShouldNotBeFound() throws Exception {
        generate(signInAsTeacher(), 999999, false).andExpect(status().isNotFound());
    }

    private ResultActions generate(MockHttpSession session, long contextId, boolean replaceExisting)
            throws Exception {
        return mvc.perform(post("/grouping-contexts/" + contextId + "/groups").session(session).with(csrf())
                .param("replaceExisting", String.valueOf(replaceExisting)));
    }

    private List<Integer> sizesOf(JsonNode generated) {
        List<Integer> sizes = new ArrayList<>();
        for (JsonNode group : generated.get("groups")) {
            sizes.add(group.get("members").size());
        }
        return sizes;
    }

    private List<Long> studentIdsOf(JsonNode generated) {
        List<Long> ids = new ArrayList<>();
        for (JsonNode group : generated.get("groups")) {
            for (JsonNode member : group.get("members")) {
                ids.add(member.get("studentId").asLong());
            }
        }
        return ids;
    }
}
