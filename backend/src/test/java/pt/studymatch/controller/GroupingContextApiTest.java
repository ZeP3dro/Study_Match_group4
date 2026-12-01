package pt.studymatch.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.Student;
import pt.studymatch.enums.StudentStatus;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sprint 3 (#71, UC17): grouping context and eligible students. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class GroupingContextApiTest extends GroupingApiTestSupport {

    @Test
    void teacherShouldCreateAContextAndSeeTheEligibleStudents() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(3, unit);
        MockHttpSession teacher = signInAsTeacher();

        long contextId = createdContextId(teacher, unit);

        mvc.perform(get("/grouping-contexts/" + contextId).session(teacher))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activityName").value("Trabalho Prático 1"))
                .andExpect(jsonPath("$.courseUnitCode").value(COURSE_UNIT_WITH_AREA))
                .andExpect(jsonPath("$.knowledgeAreaName").value(containsString("Engenharia de Software")))
                .andExpect(jsonPath("$.status").value("NOT_GENERATED"))
                .andExpect(jsonPath("$.generatedAt").doesNotExist())
                .andExpect(jsonPath("$.eligibleStudents.length()").value(3));
    }

    @Test
    void courseUnitWithoutKnowledgeAreaShouldBeRefused() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITHOUT_AREA);
        enrolManyStudents(3, unit);

        createContext(signInAsTeacher(), unit, "Trabalho Prático 1")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("não tem área de conhecimento")));
    }

    @Test
    void teacherNotAssignedToTheCourseUnitShouldBeRefused() throws Exception {
        CourseUnit unit = courseUnit(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(3, unit);

        createContext(signInAsTeacher(), unit, "Trabalho Prático 1")
                .andExpect(status().isForbidden());
    }

    @Test
    void fewerThanTwoEligibleStudentsShouldBeRefused() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(1, unit);

        createContext(signInAsTeacher(), unit, "Trabalho Prático 1")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("pelo menos 2 estudantes")));
    }

    @Test
    void missingActivityNameShouldBeRefused() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(3, unit);

        createContext(signInAsTeacher(), unit, " ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.activityName").value("O nome da atividade é obrigatório."));
    }

    @Test
    void inactiveStudentShouldNotBeEligible() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(2, unit);
        Student suspended = enrolledStudent("Estudante Suspenso", 150, unit);
        students.changeStatus(suspended.getId(), StudentStatus.SUSPENDED);
        MockHttpSession teacher = signInAsTeacher();

        long contextId = createdContextId(teacher, unit);

        mvc.perform(get("/grouping-contexts/" + contextId).session(teacher))
                .andExpect(jsonPath("$.eligibleStudents.length()").value(2))
                .andExpect(jsonPath("$.eligibleStudents[?(@.name == 'Estudante Suspenso')]").isEmpty());
    }

    @Test
    void studentEnrolledOnlyInAnotherYearShouldNotBeEligible() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(2, unit);
        Student lastYearStudent = student("Estudante do Ano Passado", 150);
        gradeLastYear(lastYearStudent, COURSE_UNIT_WITH_AREA, 9);
        MockHttpSession teacher = signInAsTeacher();

        long contextId = createdContextId(teacher, unit);

        mvc.perform(get("/grouping-contexts/" + contextId).session(teacher))
                .andExpect(jsonPath("$.eligibleStudents.length()").value(2));
    }

    @Test
    void teacherShouldOnlySeeTheirOwnContexts() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(3, unit);
        MockHttpSession teacher = signInAsTeacher();
        long contextId = createdContextId(teacher, unit);
        MockHttpSession otherTeacher = signInAsAnotherTeacher();

        mvc.perform(get("/grouping-contexts").session(teacher))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/grouping-contexts").session(otherTeacher))
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/grouping-contexts/" + contextId).session(otherTeacher))
                .andExpect(status().isForbidden());
    }

    @Test
    void studentAndAdministratorShouldNotCreateContexts() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(3, unit);

        createContext(signInAsStudent(), unit, "Trabalho Prático 1").andExpect(status().isForbidden());
        createContext(signInAsAdministrator(), unit, "Trabalho Prático 1").andExpect(status().isForbidden());
    }
}
