package pt.studymatch.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.repository.UserAccountRepository;
import pt.studymatch.service.CourseUnitService;
import pt.studymatch.service.TeacherService;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sprint 3 (#68, UC07): assign teachers to course units. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TeachingAssignmentApiTest extends ApiTestSupport {

    @Autowired
    private UserAccountRepository accounts;
    @Autowired
    private CourseUnitService courseUnits;
    @Autowired
    private TeacherService teachers;

    private long teacherId;
    private long otherTeacherId;
    private long courseUnitId;
    private long otherCourseUnitId;

    @BeforeEach
    void prepareData() {
        teacherId = accounts.findByNumber("23456").orElseThrow().getId();
        otherTeacherId = teachers.register("Outro Docente", "Departamento de Matemática").getTeacher().getId();
        courseUnitId = courseUnits.findAll().get(0).getId();
        otherCourseUnitId = courseUnits.findAll().get(1).getId();
    }

    @Test
    void administratorShouldAssignATeacherToACourseUnit() throws Exception {
        MockHttpSession admin = signInAsAdministrator();

        assign(admin, courseUnitId, teacherId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teacherNumber").value("23456"));

        mvc.perform(get("/teaching-assignments").session(admin))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].courseUnitId").value(courseUnitId));
    }

    @Test
    void assigningAnotherTeacherShouldReplaceThePreviousOne() throws Exception {
        MockHttpSession admin = signInAsAdministrator();
        assign(admin, courseUnitId, teacherId);

        assign(admin, courseUnitId, otherTeacherId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teacherName").value("Outro Docente"));

        mvc.perform(get("/teaching-assignments").session(admin))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void duplicateAssignmentShouldBeRefused() throws Exception {
        MockHttpSession admin = signInAsAdministrator();
        assign(admin, courseUnitId, teacherId);

        assign(admin, courseUnitId, teacherId)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Este docente já está atribuído a esta unidade curricular."));
    }

    @Test
    void administratorShouldRemoveAnAssignment() throws Exception {
        MockHttpSession admin = signInAsAdministrator();
        assign(admin, courseUnitId, teacherId);

        mvc.perform(delete("/teaching-assignments/course-units/" + courseUnitId).session(admin).with(csrf()))
                .andExpect(status().isNoContent());

        mvc.perform(get("/teaching-assignments").session(admin))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void teacherShouldOnlySeeTheirOwnCourseUnits() throws Exception {
        MockHttpSession admin = signInAsAdministrator();
        assign(admin, courseUnitId, teacherId);
        assign(admin, otherCourseUnitId, otherTeacherId);

        mvc.perform(get("/teaching-assignments/mine").session(signInAsTeacher()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].courseUnitId").value(courseUnitId));
    }

    @Test
    void studentAndTeacherShouldNotAssignTeachers() throws Exception {
        assign(signInAsStudent(), courseUnitId, teacherId).andExpect(status().isForbidden());
        assign(signInAsTeacher(), courseUnitId, teacherId).andExpect(status().isForbidden());
        mvc.perform(get("/teaching-assignments").session(signInAsTeacher())).andExpect(status().isForbidden());
        mvc.perform(get("/teaching-assignments/mine").session(signInAsStudent())).andExpect(status().isForbidden());
    }

    private ResultActions assign(MockHttpSession session, long unitId, long teacher) throws Exception {
        return mvc.perform(put("/teaching-assignments/course-units/" + unitId).session(session).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"teacherId\":" + teacher + "}"));
    }
}
