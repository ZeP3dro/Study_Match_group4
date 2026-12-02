package pt.studymatch.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.service.StudentService.RegisteredStudent;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sprint 3 (#77, UC20): a student sees their published group, never grades or scores of others. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MyGroupApiTest extends GroupingApiTestSupport {

    private MockHttpSession teacher;
    private MockHttpSession memberOfTheGroup;
    private long contextId;

    /** A context with 4 students and generated (not yet published) groups. One student can sign in. */
    @BeforeEach
    void prepareContextWithProposedGroups() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(3, unit);
        RegisteredStudent registered = students.register("Joana Silva", previousYear().getStartYear(), 164);
        enrolments.enrol(registered.getStudent().getId(), unit.getId(), academicYears.current().getId());

        teacher = signInAsTeacher();
        contextId = createdContextId(teacher, unit);
        generate(teacher, contextId, false).andExpect(status().isCreated());
        memberOfTheGroup = signIn(registered.getStudent().getNumber(), registered.getInitialPassword());
    }

    @Test
    void studentShouldSeeTheirPublishedGroupWithTheNamesOfTheMembers() throws Exception {
        publish(teacher, contextId);

        mvc.perform(get("/my-groups").session(memberOfTheGroup))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].contextId").value(contextId))
                .andExpect(jsonPath("$[0].activityName").value("Trabalho Prático 1"))
                .andExpect(jsonPath("$[0].groupNumber").value(1))
                .andExpect(jsonPath("$[0].members.length()").value(4))
                .andExpect(jsonPath("$[0].members[?(@.me == true)].name").value("Joana Silva"));
    }

    @Test
    void studentShouldNeverReceiveScoresGradesOrAverages() throws Exception {
        publish(teacher, contextId);

        String response = mvc.perform(get("/my-groups/" + contextId).session(memberOfTheGroup))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(response).doesNotContainIgnoringCase("score");
        assertThat(response).doesNotContainIgnoringCase("average");
        assertThat(response).doesNotContainIgnoringCase("grade");
    }

    @Test
    void proposedGroupsShouldStayHiddenFromTheStudent() throws Exception {
        mvc.perform(get("/my-groups").session(memberOfTheGroup))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/my-groups/" + contextId).session(memberOfTheGroup))
                .andExpect(status().isNotFound());
    }

    @Test
    void studentOutsideTheContextShouldNotSeeItsGroups() throws Exception {
        publish(teacher, contextId);
        MockHttpSession outsider = signInAsStudent();

        mvc.perform(get("/my-groups").session(outsider))
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/my-groups/" + contextId).session(outsider))
                .andExpect(status().isNotFound());
    }

    @Test
    void studentShouldNotOpenTheTeacherViewOfTheGroups() throws Exception {
        publish(teacher, contextId);

        mvc.perform(get("/grouping-contexts/" + contextId + "/groups").session(memberOfTheGroup))
                .andExpect(status().isForbidden());
        mvc.perform(get("/grouping-contexts/" + contextId).session(memberOfTheGroup))
                .andExpect(status().isForbidden());
    }

    @Test
    void teacherAndVisitorShouldNotUseTheStudentEndpoint() throws Exception {
        mvc.perform(get("/my-groups").session(teacher)).andExpect(status().isForbidden());
        mvc.perform(get("/my-groups")).andExpect(status().isUnauthorized());
    }
}
