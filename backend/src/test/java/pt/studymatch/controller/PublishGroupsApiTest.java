package pt.studymatch.controller;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.CourseUnit;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sprint 3 (#75, UC19): review and publish groups. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PublishGroupsApiTest extends GroupingApiTestSupport {

    @Test
    void teacherShouldSeeEachGroupAverageAndTheDifferenceToTheClassAverage() throws Exception {
        MockHttpSession teacher = signInAsTeacher();
        long contextId = contextWithGroups(teacher, 9);

        JsonNode generated = bodyOf(mvc.perform(get("/grouping-contexts/" + contextId + "/groups").session(teacher))
                .andExpect(status().isOk())
                .andReturn());

        BigDecimal classAverage = generated.get("classAverage").decimalValue();
        assertThat(classAverage).isEqualByComparingTo("11.6");
        for (JsonNode group : generated.get("groups")) {
            BigDecimal average = group.get("average").decimalValue();
            BigDecimal difference = group.get("differenceToClassAverage").decimalValue();
            assertThat(difference).isEqualByComparingTo(average.subtract(classAverage));
            assertThat(difference.abs()).isLessThanOrEqualTo(new BigDecimal("0.50"));
        }
    }

    @Test
    void teacherShouldPublishProposedGroups() throws Exception {
        MockHttpSession teacher = signInAsTeacher();
        long contextId = contextWithGroups(teacher, 9);

        publish(teacher, contextId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.groups.length()").value(2));

        mvc.perform(get("/grouping-contexts/" + contextId).session(teacher))
                .andExpect(jsonPath("$.status").value("PUBLISHED"));
    }

    @Test
    void publishingTwiceShouldBeRefused() throws Exception {
        MockHttpSession teacher = signInAsTeacher();
        long contextId = contextWithGroups(teacher, 9);
        publish(teacher, contextId);

        publish(teacher, contextId)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Os grupos já estão publicados."));
    }

    @Test
    void publishingWithoutGroupsShouldBeRefused() throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(4, unit);
        MockHttpSession teacher = signInAsTeacher();
        long contextId = createdContextId(teacher, unit);

        publish(teacher, contextId)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("Ainda não há grupos para publicar")));
    }

    @Test
    void anotherTeacherAndStudentsShouldNotPublish() throws Exception {
        long contextId = contextWithGroups(signInAsTeacher(), 4);

        publish(signInAsAnotherTeacher(), contextId).andExpect(status().isForbidden());
        publish(signInAsStudent(), contextId).andExpect(status().isForbidden());
    }

    @Test
    void replacingPublishedGroupsShouldNeedConfirmationAndGoBackToProposed() throws Exception {
        MockHttpSession teacher = signInAsTeacher();
        long contextId = contextWithGroups(teacher, 9);
        publish(teacher, contextId);

        generate(teacher, contextId, false)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("já foram publicados")));
        generate(teacher, contextId, true)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PROPOSED"));
    }

    /** Creates a context of the default teacher with the given number of students and generates the groups. */
    private long contextWithGroups(MockHttpSession teacher, int numberOfStudents) throws Exception {
        CourseUnit unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        enrolManyStudents(numberOfStudents, unit);
        long contextId = createdContextId(teacher, unit);
        generate(teacher, contextId, false).andExpect(status().isCreated());
        return contextId;
    }
}
