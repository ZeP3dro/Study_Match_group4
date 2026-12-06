package pt.studymatch.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.AcademicYear;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.GroupingContext;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.Teacher;
import pt.studymatch.repository.AcademicYearRepository;
import pt.studymatch.repository.UserAccountRepository;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Sprint 3 (#83): quality improvement. The enrolments of all the students are read with one
 * query, so the number of queries of a generation does not grow with the size of the class.
 */
@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@ActiveProfiles("test")
@Transactional
class GroupGenerationQueriesTest {

    @Autowired
    private GroupService groups;
    @Autowired
    private GroupingContextService contexts;
    @Autowired
    private TeachingAssignmentService teaching;
    @Autowired
    private StudentService students;
    @Autowired
    private EnrolmentService enrolments;
    @Autowired
    private CourseUnitService courseUnits;
    @Autowired
    private AcademicYearService academicYears;
    @Autowired
    private AcademicYearRepository academicYearRepository;
    @Autowired
    private UserAccountRepository accounts;
    @Autowired
    private EntityManagerFactory entityManagerFactory;
    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void queriesOfAGenerationShouldNotGrowWithTheNumberOfStudents() {
        long queriesWithNineStudents = queriesToGenerateGroupsFor(9, "EI202");
        long queriesWithTwentyThreeStudents = queriesToGenerateGroupsFor(23, "EI204");

        System.out.printf("Group generation query executions: 9 students=%d; 23 students=%d%n",
                queriesWithNineStudents, queriesWithTwentyThreeStudents);
        assertThat(queriesWithTwentyThreeStudents).isEqualTo(queriesWithNineStudents);
    }

    /**
     * Creates a context with the given number of students and counts the queries run by the generation.
     */
    private long queriesToGenerateGroupsFor(int numberOfStudents, String courseUnitCode) {
        Teacher teacher = (Teacher) accounts.findByNumber("23456").orElseThrow();
        CourseUnit unit = courseUnits.findAll().stream()
                .filter(candidate -> candidate.getCode().equals(courseUnitCode))
                .findFirst()
                .orElseThrow();
        teaching.assign(unit.getId(), teacher.getId());
        int firstYear = previousYear().getStartYear();
        for (int index = 0; index < numberOfStudents; index++) {
            Student student = students.register("Estudante " + index, firstYear, 100 + index * 4).getStudent();
            enrolments.enrol(student.getId(), unit.getId(), academicYears.current().getId());
        }
        GroupingContext context = contexts.create(teacher, unit.getId(), "Trabalho Prático 1");
        entityManager.flush();
        entityManager.clear();

        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        groups.generate(teacher, context.getId(), false);
        return statistics.getQueryExecutionCount();
    }

    private AcademicYear previousYear() {
        AcademicYear previous = AcademicYear.startingIn(academicYears.current().getStartYear() - 1);
        return academicYearRepository.findByStartDate(previous.getStartDate())
                .orElseGet(() -> academicYearRepository.save(previous));
    }
}
