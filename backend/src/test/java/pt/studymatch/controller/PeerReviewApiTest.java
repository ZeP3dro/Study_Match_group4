package pt.studymatch.controller;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.service.StudentService.RegisteredStudent;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** UC22: the members of a published group review each other, anonymously, during the review period. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PeerReviewApiTest extends GroupingApiTestSupport {

    private static final String[] NAMES = {"Ana Alves", "Bruno Brito", "Carla Costa", "Diogo Dias",
        "Eva Esteves", "Filipe Faria", "Gabriela Gomes", "Hugo Henriques"};

    private final Map<Long, RegisteredStudent> registered = new HashMap<>();
    private CourseUnit unit;
    private MockHttpSession teacher;
    private long contextId;

    /** The student used in the tests, their 3 colleagues and a student of the other group. */
    private long me;
    private List<Long> colleagues;
    private long studentOfAnotherGroup;

    /** 8 students, so there are 2 published groups of 4. Every student can sign in. */
    @BeforeEach
    void prepareTwoPublishedGroups() throws Exception {
        unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        for (String name : NAMES) {
            RegisteredStudent student = students.register(name, previousYear().getStartYear(), 150);
            enrolments.enrol(student.getStudent().getId(), unit.getId(), academicYears.current().getId());
            registered.put(student.getStudent().getId(), student);
        }
        teacher = signInAsTeacher();
        contextId = createdContextId(teacher, unit);
        generate(teacher, contextId, false).andExpect(status().isCreated());
        publish(teacher, contextId).andExpect(status().isOk());

        me = registered.keySet().iterator().next();
        colleagues = new ArrayList<>();
        JsonNode myGroup = bodyOf(mvc.perform(get("/my-groups/" + contextId).session(sessionOf(me))).andReturn());
        for (JsonNode member : myGroup.get("members")) {
            if (!member.get("me").asBoolean()) {
                colleagues.add(member.get("studentId").asLong());
            }
        }
        studentOfAnotherGroup = registered.keySet().stream()
                .filter(id -> id != me && !colleagues.contains(id))
                .findFirst().orElseThrow();
    }

    // --- Review period (teacher) ---

    @Test
    void teacherShouldDefineTheReviewPeriod() throws Exception {
        schedule(teacher, LocalDate.now().plusDays(5), LocalDate.now().plusDays(12))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewState").value("NOT_STARTED"))
                .andExpect(jsonPath("$.activityEndDate").value(LocalDate.now().plusDays(5).toString()));
    }

    @Test
    void contextWithoutDatesShouldHaveNoReviewPeriod() throws Exception {
        mvc.perform(get("/grouping-contexts/" + contextId).session(teacher))
                .andExpect(jsonPath("$.reviewState").value("NOT_SCHEDULED"));
    }

    @Test
    void reviewPeriodShouldEndAfterTheActivity() throws Exception {
        schedule(teacher, LocalDate.now(), LocalDate.now()).andExpect(status().isConflict());
        schedule(teacher, LocalDate.now(), LocalDate.now().minusDays(1)).andExpect(status().isConflict());
    }

    @Test
    void reviewPeriodShouldNeedBothDates() throws Exception {
        mvc.perform(put("/grouping-contexts/" + contextId + "/review-period").session(teacher).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.activityEndDate").exists())
                .andExpect(jsonPath("$.fieldErrors.reviewPeriodEnd").exists());
    }

    @Test
    void onlyTheOwnerOfTheContextShouldDefineTheReviewPeriod() throws Exception {
        LocalDate end = LocalDate.now().plusDays(1);
        schedule(signInAsAnotherTeacher(), end, end.plusDays(7)).andExpect(status().isForbidden());
        schedule(sessionOf(me), end, end.plusDays(7)).andExpect(status().isForbidden());
        schedule(signInAsAdministrator(), end, end.plusDays(7)).andExpect(status().isForbidden());
    }

    // --- When reviews are accepted ---

    @Test
    void reviewsShouldNotBeAcceptedWithoutAReviewPeriod() throws Exception {
        review(me, colleagues.get(0), 4, 4, 4, 4, null).andExpect(status().isConflict());
        rateGroup(me, "4").andExpect(status().isConflict());
    }

    @Test
    void reviewsShouldNotBeAcceptedBeforeTheActivityEnds() throws Exception {
        schedule(teacher, LocalDate.now(), LocalDate.now().plusDays(7));

        review(me, colleagues.get(0), 4, 4, 4, 4, null).andExpect(status().isConflict());
    }

    @Test
    void reviewsShouldBeAcceptedUntilTheLastDayOfThePeriod() throws Exception {
        schedule(teacher, LocalDate.now().minusDays(7), LocalDate.now());

        review(me, colleagues.get(0), 4, 4, 4, 4, null).andExpect(status().isOk());
    }

    @Test
    void reviewsShouldNotBeAcceptedAfterThePeriodCloses() throws Exception {
        closeReviews();

        review(me, colleagues.get(0), 4, 4, 4, 4, null)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("O período de avaliação terminou. Já não são aceites avaliações."));
        rateGroup(me, "4").andExpect(status().isConflict());
    }

    // --- Reviewing colleagues ---

    @Test
    void studentShouldReviewAColleague() throws Exception {
        openReviews();

        review(me, colleagues.get(0), 1, 3, 4, 5, "Sempre disponível para ajudar.")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(colleagues.get(0)))
                .andExpect(jsonPath("$.commitment").value(1))
                .andExpect(jsonPath("$.reliability").value(5));

        mvc.perform(get("/my-groups/" + contextId + "/reviews").session(sessionOf(me)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviews.length()").value(1))
                .andExpect(jsonPath("$.reviews[0].comment").value("Sempre disponível para ajudar."));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 6, -1})
    void ratingsOutsideOneToFiveShouldBeRejected(int rating) throws Exception {
        openReviews();

        review(me, colleagues.get(0), rating, 3, 3, 3, null).andExpect(status().isBadRequest());
        review(me, colleagues.get(0), 3, 3, 3, rating, null).andExpect(status().isBadRequest());
    }

    @Test
    void everyCriterionShouldBeRated() throws Exception {
        openReviews();

        mvc.perform(put(reviewPath(colleagues.get(0))).session(sessionOf(me)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"commitment\":4,\"knowledge\":4,\"communication\":4}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.reliability").value("Classifica todos os critérios."));
    }

    @Test
    void commentShouldHaveAtMost500Characters() throws Exception {
        openReviews();

        review(me, colleagues.get(0), 4, 4, 4, 4, "a".repeat(500)).andExpect(status().isOk());
        review(me, colleagues.get(0), 4, 4, 4, 4, "a".repeat(501)).andExpect(status().isBadRequest());
    }

    @Test
    void studentShouldNotReviewThemselves() throws Exception {
        openReviews();

        review(me, me, 5, 5, 5, 5, null)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Não te podes avaliar a ti próprio."));
    }

    @Test
    void studentShouldNotReviewMembersOfOtherGroups() throws Exception {
        openReviews();

        review(me, studentOfAnotherGroup, 4, 4, 4, 4, null).andExpect(status().isNotFound());
    }

    @Test
    void studentWithoutAGroupInTheActivityShouldNotReview() throws Exception {
        openReviews();
        RegisteredStudent outsider = students.register("Estudante de Fora", previousYear().getStartYear(), 150);
        MockHttpSession session = signIn(outsider.getStudent().getNumber(), outsider.getInitialPassword());

        mvc.perform(put(reviewPath(me)).session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(reviewBody(4, 4, 4, 4, null)))
                .andExpect(status().isNotFound());
        mvc.perform(get("/my-groups/" + contextId + "/reviews").session(session))
                .andExpect(status().isNotFound());
    }

    @Test
    void reviewingTheSameColleagueAgainShouldEditTheReview() throws Exception {
        openReviews();
        review(me, colleagues.get(0), 2, 2, 2, 2, "Primeira versão");

        review(me, colleagues.get(0), 5, 4, 3, 2, "Versão corrigida").andExpect(status().isOk());

        mvc.perform(get("/my-groups/" + contextId + "/reviews").session(sessionOf(me)))
                .andExpect(jsonPath("$.reviews.length()").value(1))
                .andExpect(jsonPath("$.reviews[0].commitment").value(5))
                .andExpect(jsonPath("$.reviews[0].comment").value("Versão corrigida"));
    }

    @Test
    void onlyStudentsShouldReview() throws Exception {
        openReviews();

        for (MockHttpSession session : List.of(teacher, signInAsAdministrator())) {
            mvc.perform(put(reviewPath(me)).session(session).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON).content(reviewBody(4, 4, 4, 4, null)))
                    .andExpect(status().isForbidden());
            mvc.perform(get("/my-groups/" + contextId + "/reviews").session(session))
                    .andExpect(status().isForbidden());
        }
    }

    // --- Rating the group ---

    @Test
    void studentShouldRateTheGroupAndChangeTheRating() throws Exception {
        openReviews();

        rateGroup(me, "2").andExpect(status().isOk()).andExpect(jsonPath("$.myGroupRating").value(2));
        rateGroup(me, "5").andExpect(status().isOk()).andExpect(jsonPath("$.myGroupRating").value(5));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "6", "null"})
    void invalidGroupRatingsShouldBeRejected(String rating) throws Exception {
        openReviews();

        rateGroup(me, rating).andExpect(status().isBadRequest());
    }

    // --- Results in the group (UC20) ---

    @Test
    void resultsShouldStayHiddenWhileThePeriodIsOpen() throws Exception {
        openReviews();
        everyColleagueReviewsMe();

        mvc.perform(get("/my-groups/" + contextId).session(sessionOf(me)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewState").value("OPEN"))
                .andExpect(jsonPath("$.feedback").doesNotExist())
                .andExpect(jsonPath("$.groupRating").doesNotExist());
    }

    @Test
    void studentShouldSeeTheResultsAfterThePeriodCloses() throws Exception {
        openReviews();
        review(colleagues.get(0), me, 5, 4, 3, 2, "Trabalha bem em equipa.");
        review(colleagues.get(1), me, 4, 4, 3, 2, null);
        review(colleagues.get(2), me, 4, 5, 3, 1, "Cumpre os prazos.");
        for (long colleague : colleagues) {
            rateGroup(colleague, "4");
        }
        closeReviews();

        mvc.perform(get("/my-groups/" + contextId).session(sessionOf(me)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewState").value("CLOSED"))
                .andExpect(jsonPath("$.feedback.reviewsCount").value(3))
                .andExpect(jsonPath("$.feedback.enoughReviews").value(true))
                .andExpect(jsonPath("$.feedback.commitment").value(4.3))
                .andExpect(jsonPath("$.feedback.knowledge").value(4.3))
                .andExpect(jsonPath("$.feedback.communication").value(3.0))
                .andExpect(jsonPath("$.feedback.reliability").value(1.7))
                .andExpect(jsonPath("$.feedback.comments.length()").value(2))
                .andExpect(jsonPath("$.groupRating").value(4.0));
    }

    @Test
    void resultsShouldNeedAtLeastThreeReviews() throws Exception {
        openReviews();
        review(colleagues.get(0), me, 5, 5, 5, 5, "Comentário que não pode aparecer");
        review(colleagues.get(1), me, 4, 4, 4, 4, null);
        rateGroup(colleagues.get(0), "5");
        closeReviews();

        mvc.perform(get("/my-groups/" + contextId).session(sessionOf(me)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feedback.reviewsCount").value(2))
                .andExpect(jsonPath("$.feedback.enoughReviews").value(false))
                .andExpect(jsonPath("$.feedback.commitment").doesNotExist())
                .andExpect(jsonPath("$.feedback.comments.length()").value(0))
                .andExpect(jsonPath("$.groupRating").doesNotExist());
    }

    @Test
    void resultsShouldOnlyIncludeReviewsAboutTheStudent() throws Exception {
        openReviews();
        everyColleagueReviewsMe();
        review(me, colleagues.get(0), 1, 1, 1, 1, "Sobre outro colega");
        closeReviews();

        mvc.perform(get("/my-groups/" + contextId).session(sessionOf(me)))
                .andExpect(jsonPath("$.feedback.reviewsCount").value(3))
                .andExpect(jsonPath("$.feedback.commitment").value(4.0));
    }

    // --- Anonymity ---

    @Test
    void reviewedStudentShouldNeverLearnWhoWroteAReview() throws Exception {
        openReviews();
        everyColleagueReviewsMe();
        closeReviews();

        String response = mvc.perform(get("/my-groups/" + contextId).session(sessionOf(me)))
                .andReturn().getResponse().getContentAsString();
        JsonNode feedback = json.readTree(response).get("feedback");

        assertThat(response).doesNotContainIgnoringCase("reviewer");
        assertThat(feedback.toString()).doesNotContain("studentId");
        for (long colleague : colleagues) {
            assertThat(feedback.toString()).doesNotContain(registered.get(colleague).getStudent().getName());
        }
        // The reviews written by the others are not in the list of the student's own reviews.
        mvc.perform(get("/my-groups/" + contextId + "/reviews").session(sessionOf(me)))
                .andExpect(jsonPath("$.reviews.length()").value(0));
    }

    @Test
    void teacherShouldNeverSeeTheReviewsOfTheGroups() throws Exception {
        openReviews();
        everyColleagueReviewsMe();
        closeReviews();

        String groups = mvc.perform(get("/grouping-contexts/" + contextId + "/groups").session(teacher))
                .andReturn().getResponse().getContentAsString();

        assertThat(groups).doesNotContainIgnoringCase("reviewer").doesNotContain("Comentário");
        mvc.perform(get("/students/" + me + "/profile").session(teacher))
                .andExpect(status().isForbidden());
        mvc.perform(get("/my-groups/" + contextId + "/reviews").session(teacher))
                .andExpect(status().isForbidden());
    }

    @Test
    void studentShouldStillNotReceiveScoresGradesOrAveragesWithTheResults() throws Exception {
        openReviews();
        everyColleagueReviewsMe();
        closeReviews();

        String response = mvc.perform(get("/my-groups/" + contextId).session(sessionOf(me)))
                .andReturn().getResponse().getContentAsString();

        assertThat(response).doesNotContainIgnoringCase("score");
        assertThat(response).doesNotContainIgnoringCase("average");
        assertThat(response).doesNotContainIgnoringCase("grade");
    }

    // --- Results in the profile (UC14) ---

    @Test
    void profileShouldShowTheReviewsOnlyAfterThePeriodCloses() throws Exception {
        openReviews();
        everyColleagueReviewsMe();

        mvc.perform(get("/students/" + me + "/profile").session(sessionOf(me)))
                .andExpect(jsonPath("$.peerFeedback.reviewsCount").value(0))
                .andExpect(jsonPath("$.peerFeedback.enoughReviews").value(false));

        closeReviews();

        mvc.perform(get("/students/" + me + "/profile").session(sessionOf(me)))
                .andExpect(jsonPath("$.peerFeedback.reviewsCount").value(3))
                .andExpect(jsonPath("$.peerFeedback.commitment").value(4.0))
                .andExpect(jsonPath("$.peerFeedback.comments.length()").value(3));
    }

    @Test
    void profileWithFewerThanThreeReviewsShouldHideRatingsAndComments() throws Exception {
        openReviews();
        review(colleagues.get(0), me, 5, 5, 5, 5, "Não pode aparecer");
        closeReviews();

        mvc.perform(get("/students/" + me + "/profile").session(sessionOf(me)))
                .andExpect(jsonPath("$.peerFeedback.reviewsCount").value(1))
                .andExpect(jsonPath("$.peerFeedback.enoughReviews").value(false))
                .andExpect(jsonPath("$.peerFeedback.commitment").doesNotExist())
                .andExpect(jsonPath("$.peerFeedback.comments.length()").value(0));
    }

    @Test
    void administratorShouldSeeTheReviewsInTheProfileButNotOtherStudents() throws Exception {
        openReviews();
        everyColleagueReviewsMe();
        closeReviews();

        mvc.perform(get("/students/" + me + "/profile").session(signInAsAdministrator()))
                .andExpect(jsonPath("$.peerFeedback.reviewsCount").value(3));
        mvc.perform(get("/students/" + me + "/profile").session(sessionOf(colleagues.get(0))))
                .andExpect(status().isForbidden());
    }

    // --- Regression: generating the groups again ---

    @Test
    void replacingTheGroupsShouldRemoveTheirReviews() throws Exception {
        openReviews();
        everyColleagueReviewsMe();
        rateGroup(me, "5");

        generate(teacher, contextId, true).andExpect(status().isCreated());
        publish(teacher, contextId).andExpect(status().isOk());
        closeReviews();

        mvc.perform(get("/students/" + me + "/profile").session(sessionOf(me)))
                .andExpect(jsonPath("$.peerFeedback.reviewsCount").value(0));
    }

    // --- Helpers ---

    private MockHttpSession sessionOf(long studentId) throws Exception {
        RegisteredStudent student = registered.get(studentId);
        return signIn(student.getStudent().getNumber(), student.getInitialPassword());
    }

    private ResultActions schedule(MockHttpSession session, LocalDate activityEnd, LocalDate reviewEnd)
            throws Exception {
        String body = "{\"activityEndDate\":\"" + activityEnd + "\",\"reviewPeriodEnd\":\"" + reviewEnd + "\"}";
        return mvc.perform(put("/grouping-contexts/" + contextId + "/review-period").session(session).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    /** The activity ended yesterday and reviews are accepted for one more week. */
    private void openReviews() throws Exception {
        schedule(teacher, LocalDate.now().minusDays(1), LocalDate.now().plusDays(7)).andExpect(status().isOk());
    }

    /** The review period ended yesterday. */
    private void closeReviews() throws Exception {
        schedule(teacher, LocalDate.now().minusDays(8), LocalDate.now().minusDays(1)).andExpect(status().isOk());
    }

    private void everyColleagueReviewsMe() throws Exception {
        for (long colleague : colleagues) {
            review(colleague, me, 4, 4, 4, 4, "Comentário de um colega").andExpect(status().isOk());
        }
    }

    private String reviewPath(long reviewedId) {
        return "/my-groups/" + contextId + "/reviews/" + reviewedId;
    }

    private String reviewBody(int commitment, int knowledge, int communication, int reliability, String comment) {
        String commentJson = comment == null ? "null" : "\"" + comment + "\"";
        return "{\"commitment\":" + commitment + ",\"knowledge\":" + knowledge + ",\"communication\":"
                + communication + ",\"reliability\":" + reliability + ",\"comment\":" + commentJson + "}";
    }

    private ResultActions review(long reviewerId, long reviewedId, int commitment, int knowledge,
            int communication, int reliability, String comment) throws Exception {
        return mvc.perform(put(reviewPath(reviewedId)).session(sessionOf(reviewerId)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(reviewBody(commitment, knowledge, communication, reliability, comment)));
    }

    private ResultActions rateGroup(long reviewerId, String rating) throws Exception {
        return mvc.perform(put("/my-groups/" + contextId + "/group-rating").session(sessionOf(reviewerId))
                .with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"rating\":" + rating + "}"));
    }
}
