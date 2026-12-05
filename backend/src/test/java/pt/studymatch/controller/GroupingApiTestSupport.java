package pt.studymatch.controller;

import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import pt.studymatch.domain.AcademicYear;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.CourseUnitEnrolment;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.Teacher;
import pt.studymatch.repository.AcademicYearRepository;
import pt.studymatch.repository.UserAccountRepository;
import pt.studymatch.service.AcademicYearService;
import pt.studymatch.service.CourseUnitService;
import pt.studymatch.service.EnrolmentService;
import pt.studymatch.service.StudentService;
import pt.studymatch.service.TeacherService;
import pt.studymatch.service.TeacherService.RegisteredTeacher;
import pt.studymatch.service.TeachingAssignmentService;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Builds the data needed by the group formation tests: a teacher assigned to a course unit
 * and students enrolled in it this year.
 */
abstract class GroupingApiTestSupport extends ApiTestSupport {

    /** "Engenharia de Software": 2nd year, area "Sistemas de Informação e Engenharia de Software". */
    protected static final String COURSE_UNIT_WITH_AREA = "EI202";
    /** "Análise de Sistemas": 1st year, same area as EI202. */
    protected static final String FIRST_YEAR_UNIT_OF_SAME_AREA = "EI110";
    /** "Algoritmos e Programação": 1st year, another area. */
    protected static final String FIRST_YEAR_UNIT_OF_OTHER_AREA = "EI101";
    /** "Introdução à Engenharia Informática": has no knowledge area. */
    protected static final String COURSE_UNIT_WITHOUT_AREA = "EI105";

    @Autowired
    protected UserAccountRepository accounts;
    @Autowired
    protected CourseUnitService courseUnits;
    @Autowired
    protected AcademicYearService academicYears;
    @Autowired
    protected AcademicYearRepository academicYearRepository;
    @Autowired
    protected StudentService students;
    @Autowired
    protected TeacherService teachers;
    @Autowired
    protected EnrolmentService enrolments;
    @Autowired
    protected TeachingAssignmentService teaching;

    protected Teacher defaultTeacher() {
        return (Teacher) accounts.findByNumber("23456").orElseThrow();
    }

    protected CourseUnit courseUnit(String code) {
        return courseUnits.findAll().stream()
                .filter(unit -> unit.getCode().equals(code))
                .findFirst()
                .orElseThrow();
    }

    /** Assigns the default teacher (23456) to the course unit and returns the course unit. */
    protected CourseUnit courseUnitOfDefaultTeacher(String code) {
        CourseUnit unit = courseUnit(code);
        teaching.assign(unit.getId(), defaultTeacher().getId());
        return unit;
    }

    protected AcademicYear previousYear() {
        AcademicYear previous = AcademicYear.startingIn(academicYears.current().getStartYear() - 1);
        return academicYearRepository.findByStartDate(previous.getStartDate())
                .orElseGet(() -> academicYearRepository.save(previous));
    }

    /** Registers a student that started last year, without enrolments. */
    protected Student student(String name, int entryGrade) {
        return students.register(name, previousYear().getStartYear(), entryGrade).getStudent();
    }

    /** Registers a student and enrols them in the course unit in the current academic year. */
    protected Student enrolledStudent(String name, int entryGrade, CourseUnit unit) {
        Student student = student(name, entryGrade);
        enrolments.enrol(student.getId(), unit.getId(), academicYears.current().getId());
        return student;
    }

    protected void enrolManyStudents(int howMany, CourseUnit unit) {
        for (int index = 0; index < howMany; index++) {
            enrolledStudent("Estudante " + (index + 1), 100 + index * 4, unit);
        }
    }

    /** Gives the student a grade in a course unit taken in the previous academic year. */
    protected void gradeLastYear(Student student, String courseUnitCode, double grade) {
        CourseUnitEnrolment enrolment = enrolments.enrol(student.getId(), courseUnit(courseUnitCode).getId(),
                previousYear().getId());
        enrolments.recordGrade(student.getId(), enrolment.getId(), BigDecimal.valueOf(grade));
    }

    /** Registers another teacher and signs in with the generated password. */
    protected MockHttpSession signInAsAnotherTeacher() throws Exception {
        RegisteredTeacher registered = teachers.register("Outro Docente", "Departamento de Matemática");
        return signIn(registered.getTeacher().getNumber(), registered.getInitialPassword());
    }

    protected ResultActions createContext(MockHttpSession session, CourseUnit unit, String activityName)
            throws Exception {
        String body = "{\"courseUnitId\":" + unit.getId() + ",\"activityName\":\"" + activityName + "\"}";
        return mvc.perform(post("/grouping-contexts").session(session).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    protected ResultActions generate(MockHttpSession session, long contextId, boolean replaceExisting)
            throws Exception {
        return mvc.perform(post("/grouping-contexts/" + contextId + "/groups").session(session).with(csrf())
                .param("replaceExisting", String.valueOf(replaceExisting)));
    }

    protected ResultActions publish(MockHttpSession session, long contextId) throws Exception {
        return mvc.perform(post("/grouping-contexts/" + contextId + "/publish").session(session).with(csrf()));
    }

    /** Creates a context and returns its id. */
    protected long createdContextId(MockHttpSession session, CourseUnit unit) throws Exception {
        MvcResult result = createContext(session, unit, "Trabalho Prático 1")
                .andExpect(status().isCreated())
                .andReturn();
        return bodyOf(result).get("id").asLong();
    }
}
