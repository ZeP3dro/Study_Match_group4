package pt.studymatch.controller;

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
import pt.studymatch.domain.Student;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** UC09: the teacher of a course unit records and corrects grades. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TeacherGradeApiTest extends GroupingApiTestSupport {

    private CourseUnit unit;
    private Student student;
    private long enrolmentId;
    private MockHttpSession teacher;

    @BeforeEach
    void prepareCourseUnitWithOneStudent() throws Exception {
        unit = courseUnitOfDefaultTeacher(COURSE_UNIT_WITH_AREA);
        student = student("Joana Silva", 150);
        enrolmentId = enrolments.enrol(student.getId(), unit.getId(), academicYears.current().getId()).getId();
        teacher = signInAsTeacher();
    }

    @Test
    void teacherShouldSeeTheStudentsEnrolledThisYear() throws Exception {
        Student lastYearOnly = student("Estudante do Ano Passado", 150);
        gradeLastYear(lastYearOnly, COURSE_UNIT_WITH_AREA, 9);

        mvc.perform(get(enrolmentsPath(unit)).session(teacher))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].studentName").value("Joana Silva"))
                .andExpect(jsonPath("$[0].enrolmentId").value(enrolmentId))
                .andExpect(jsonPath("$[0].grade").doesNotExist());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "9.9", "10", "20"})
    void teacherShouldRecordGradesOnTheWholeScale(String grade) throws Exception {
        sendGrade(teacher, unit, enrolmentId, grade, false)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grade").value(Double.parseDouble(grade)))
                .andExpect(jsonPath("$.higherGradeKept").value(false));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.1", "20.1", "12.55"})
    void invalidGradesShouldBeRejected(String grade) throws Exception {
        sendGrade(teacher, unit, enrolmentId, grade, false).andExpect(status().isBadRequest());
    }

    @Test
    void missingGradeShouldBeRejected() throws Exception {
        mvc.perform(put(enrolmentsPath(unit) + "/" + enrolmentId + "/grade").session(teacher).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.grade").value("Indica a nota."));
    }

    @Test
    void higherGradeShouldReplaceTheRecordedOne() throws Exception {
        sendGrade(teacher, unit, enrolmentId, "11", false);

        sendGrade(teacher, unit, enrolmentId, "15", false)
                .andExpect(jsonPath("$.grade").value(15.0))
                .andExpect(jsonPath("$.higherGradeKept").value(false));
    }

    @Test
    void lowerGradeWithoutCorrectionShouldKeepTheHigherGrade() throws Exception {
        sendGrade(teacher, unit, enrolmentId, "15", false);

        sendGrade(teacher, unit, enrolmentId, "12", false)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grade").value(15.0))
                .andExpect(jsonPath("$.higherGradeKept").value(true));
    }

    @Test
    void lowerGradeMarkedAsCorrectionShouldReplaceTheGrade() throws Exception {
        sendGrade(teacher, unit, enrolmentId, "15", false);

        sendGrade(teacher, unit, enrolmentId, "12", true)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grade").value(12.0))
                .andExpect(jsonPath("$.higherGradeKept").value(false));
    }

    @Test
    void recordedGradeShouldUpdateTheProfileOfTheStudent() throws Exception {
        sendGrade(teacher, unit, enrolmentId, "17", false);

        mvc.perform(get("/students/" + student.getId() + "/profile").session(signInAsAdministrator()))
                .andExpect(jsonPath("$.universityAverage").value(17.0))
                .andExpect(jsonPath("$.areas[?(@.name == '" + unit.getKnowledgeArea().getName() + "')].source")
                        .value("AREA_AVERAGE"));
    }

    @Test
    void teacherNotAssignedToTheCourseUnitShouldBeRefused() throws Exception {
        MockHttpSession otherTeacher = signInAsAnotherTeacher();

        mvc.perform(get(enrolmentsPath(unit)).session(otherTeacher)).andExpect(status().isForbidden());
        sendGrade(otherTeacher, unit, enrolmentId, "18", false).andExpect(status().isForbidden());
    }

    @Test
    void teacherShouldLoseAccessWhenTheAssignmentIsRemoved() throws Exception {
        teaching.remove(unit.getId());

        mvc.perform(get(enrolmentsPath(unit)).session(teacher)).andExpect(status().isForbidden());
        sendGrade(teacher, unit, enrolmentId, "18", false).andExpect(status().isForbidden());
    }

    @Test
    void enrolmentOfAnotherCourseUnitShouldNotBeGraded() throws Exception {
        CourseUnit otherUnit = courseUnit(FIRST_YEAR_UNIT_OF_OTHER_AREA);
        long otherEnrolmentId = enrolments.enrol(student.getId(), otherUnit.getId(),
                academicYears.current().getId()).getId();

        sendGrade(teacher, unit, otherEnrolmentId, "18", false).andExpect(status().isNotFound());
    }

    @Test
    void studentAndAdministratorShouldNotUseTheTeacherEndpoint() throws Exception {
        sendGrade(signInAsStudent(), unit, enrolmentId, "20", false).andExpect(status().isForbidden());
        sendGrade(signInAsAdministrator(), unit, enrolmentId, "20", false).andExpect(status().isForbidden());
        mvc.perform(get(enrolmentsPath(unit))).andExpect(status().isUnauthorized());
    }

    @Test
    void administratorShouldStillRecordAndCorrectGrades() throws Exception {
        MockHttpSession admin = signInAsAdministrator();
        String path = "/students/" + student.getId() + "/enrolments/" + enrolmentId + "/grade";

        mvc.perform(put(path).session(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\":16}"))
                .andExpect(status().isOk());
        mvc.perform(put(path).session(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\":13}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grade").value(13.0));
    }

    private String enrolmentsPath(CourseUnit courseUnit) {
        return "/teaching-assignments/mine/course-units/" + courseUnit.getId() + "/enrolments";
    }

    private ResultActions sendGrade(MockHttpSession session, CourseUnit courseUnit, long enrolment, String grade,
            boolean correction) throws Exception {
        String body = "{\"grade\":" + grade + ",\"correction\":" + correction + "}";
        return mvc.perform(put(enrolmentsPath(courseUnit) + "/" + enrolment + "/grade").session(session)
                .with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
