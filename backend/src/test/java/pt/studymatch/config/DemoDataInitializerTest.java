package pt.studymatch.config;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.CourseUnitEnrolment;
import pt.studymatch.domain.Student;
import pt.studymatch.repository.CourseUnitEnrolmentRepository;
import pt.studymatch.repository.StudentRepository;
import pt.studymatch.repository.TeachingAssignmentRepository;
import pt.studymatch.service.AcademicYearService;
import pt.studymatch.service.CourseUnitService;
import static org.assertj.core.api.Assertions.assertThat;

/** Sprint 3 (#79): the demo dataset used in the demonstration, Postman and JMeter. */
@SpringBootTest(properties = {
        "studymatch.demo-data=true",
        "spring.datasource.url=jdbc:h2:mem:demodata;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"})
@ActiveProfiles("test")
@Transactional
class DemoDataInitializerTest {

    @Autowired
    private DemoDataInitializer demoData;
    @Autowired
    private StudentRepository students;
    @Autowired
    private CourseUnitEnrolmentRepository enrolments;
    @Autowired
    private TeachingAssignmentRepository assignments;
    @Autowired
    private CourseUnitService courseUnits;
    @Autowired
    private AcademicYearService academicYears;

    @Test
    void shouldCreateTwentyThreeStudentsEnrolledInTheDemoCourseUnit() {
        List<CourseUnitEnrolment> enrolled = enrolments.findByCourseUnit(demoCourseUnit()).stream()
                .filter(enrolment -> enrolment.getAcademicYear().getId().equals(academicYears.current().getId()))
                .toList();

        assertThat(demoStudents()).hasSize(DemoDataInitializer.DEMO_STUDENTS);
        assertThat(enrolled).hasSize(DemoDataInitializer.DEMO_STUDENTS);
    }

    @Test
    void shouldMixStudentsWithAndWithoutGrades() {
        long withGrades = demoStudents().stream().filter(this::hasGrades).count();

        assertThat(withGrades).isEqualTo(18);
        assertThat(demoStudents().size() - withGrades).isEqualTo(5);
    }

    @Test
    void shouldAssignTheDemoCourseUnitToTheDefaultTeacher() {
        assertThat(assignments.findByCourseUnitAndAcademicYear(demoCourseUnit(), academicYears.current()))
                .hasValueSatisfying(assignment -> assertThat(assignment.getTeacher().getNumber()).isEqualTo("23456"));
    }

    @Test
    void runningItAgainShouldNotDuplicateTheData() {
        demoData.createDemoData();

        assertThat(demoStudents()).hasSize(DemoDataInitializer.DEMO_STUDENTS);
    }

    private List<Student> demoStudents() {
        return students.findByNumberContainingOrderByNumberAsc("400");
    }

    private boolean hasGrades(Student student) {
        return enrolments.findAllOf(student).stream().anyMatch(CourseUnitEnrolment::hasGrade);
    }

    private CourseUnit demoCourseUnit() {
        return courseUnits.findAll().stream()
                .filter(unit -> unit.getCode().equals(DemoDataInitializer.DEMO_COURSE_UNIT_CODE))
                .findFirst()
                .orElseThrow();
    }
}
