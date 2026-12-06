package pt.studymatch.config;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.AcademicYear;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.CourseUnitEnrolment;
import pt.studymatch.domain.KnowledgeArea;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.Teacher;
import pt.studymatch.domain.TeachingAssignment;
import pt.studymatch.repository.AcademicYearRepository;
import pt.studymatch.repository.CourseUnitEnrolmentRepository;
import pt.studymatch.repository.CourseUnitRepository;
import pt.studymatch.repository.StudentRepository;
import pt.studymatch.repository.TeacherRepository;
import pt.studymatch.repository.TeachingAssignmentRepository;
import pt.studymatch.repository.UserAccountRepository;
import pt.studymatch.service.AcademicYearService;

/**
 * Demo dataset for the Sprint 3 demonstration, Postman and JMeter (#79).
 *
 * It creates 23 second-year students enrolled in "Engenharia de Software" (EI202) this year,
 * so the group generation gives 5 + 5 + 5 + 4 + 4. The students mix the three score sources:
 * <ul>
 *   <li>12 students with grades in the whole 1st year (area average);</li>
 *   <li>6 students with 1st-year grades but none in the area of EI202 (university average);</li>
 *   <li>5 students without any grade yet (entry grade).</li>
 * </ul>
 * It can be switched off with the property {@code studymatch.demo-data=false} (used by the tests).
 */
@Component
public class DemoDataInitializer {

    public static final String DEMO_COURSE_UNIT_CODE = "EI202";
    public static final int DEMO_STUDENTS = 23;
    private static final String SECOND_DEMO_COURSE_UNIT_CODE = "EI204";
    private static final int FIRST_STUDENT_NUMBER = 40001;
    private static final String DEFAULT_TEACHER_NUMBER = "23456";
    private static final int STUDENTS_WITH_AREA_AVERAGE = 12;
    private static final int STUDENTS_WITH_UNIVERSITY_AVERAGE = 6;

    private static final String[] NAMES = {
        "Ana Costa", "Bruno Almeida", "Carla Ferreira", "Diogo Alves", "Eva Martins", "Filipe Rocha",
        "Gabriela Sousa", "Hugo Pinto", "Inês Carvalho", "João Mendes", "Karina Lopes", "Luís Ferreira",
        "Marta Neves", "Nuno Ribeiro", "Olívia Santos", "Pedro Costa", "Quitéria Gomes", "Rui Teixeira",
        "Sara Martins", "Tiago Lopes", "Úrsula Dias", "Vasco Moreira", "Xavier Reis"};

    private static final int[] ENTRY_GRADES = {
        152, 168, 141, 175, 133, 160, 148, 182, 126, 157, 171, 139,
        164, 145, 178, 130, 155, 169, 143, 187, 136, 161, 150};

    private final UserAccountRepository accounts;
    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final CourseUnitRepository units;
    private final CourseUnitEnrolmentRepository enrolments;
    private final AcademicYearRepository years;
    private final AcademicYearService yearService;
    private final TeachingAssignmentRepository assignments;
    private final PasswordEncoder encoder;
    private final boolean enabled;
    private final String studentPassword;

    public DemoDataInitializer(UserAccountRepository accounts, StudentRepository students,
            TeacherRepository teachers, CourseUnitRepository units, CourseUnitEnrolmentRepository enrolments,
            AcademicYearRepository years, AcademicYearService yearService,
            TeachingAssignmentRepository assignments, PasswordEncoder encoder,
            @Value("${studymatch.demo-data:true}") boolean enabled,
            @Value("${studymatch.demo-enabled:true}") boolean demoEnabled,
            @Value("${studymatch.demo-passwords.student:}") String studentPassword) {
        this.accounts = accounts;
        this.students = students;
        this.teachers = teachers;
        this.units = units;
        this.enrolments = enrolments;
        this.years = years;
        this.yearService = yearService;
        this.assignments = assignments;
        this.encoder = encoder;
        this.enabled = demoEnabled && enabled;
        this.studentPassword = studentPassword;
    }

    @Transactional
    public void createDemoData() {
        if (!enabled || accounts.findByNumber(String.valueOf(FIRST_STUDENT_NUMBER)).isPresent()) {
            return;
        }
        AcademicYear currentYear = yearService.current();
        AcademicYear previousYear = previousYearOf(currentYear);
        KnowledgeArea demoArea = courseUnit(DEMO_COURSE_UNIT_CODE).getKnowledgeArea();
        List<CourseUnit> allUnits = units.findAllByOrderByCurricularYearAscSemesterAscCodeAsc();
        // The same encoded password is reused, because encoding it 23 times would slow down the start.
        if (studentPassword == null || studentPassword.isBlank()) {
            throw new IllegalStateException("Configura DEMO_STUDENT_PASSWORD para criar os estudantes de demonstração.");
        }
        String password = encoder.encode(studentPassword);

        for (int index = 0; index < DEMO_STUDENTS; index++) {
            Student student = students.save(new Student(String.valueOf(FIRST_STUDENT_NUMBER + index),
                    NAMES[index], password, previousYear.getStartYear(), ENTRY_GRADES[index]));
            for (CourseUnit unit : allUnits) {
                if (unit.getCurricularYear() == 1) {
                    enrolLastYear(student, index, unit, previousYear, demoArea);
                } else if (unit.getCurricularYear() == 2 && unit.getSemester() == 1) {
                    enrolments.save(new CourseUnitEnrolment(student, unit, currentYear, currentYear.getStartDate()));
                }
            }
        }
        assignDefaultTeacher(DEMO_COURSE_UNIT_CODE, currentYear);
        assignDefaultTeacher(SECOND_DEMO_COURSE_UNIT_CODE, currentYear);
    }

    /**
     * Enrols the student in a 1st-year course unit last year and decides whether it gets a grade.
     */
    private void enrolLastYear(Student student, int index, CourseUnit unit, AcademicYear previousYear,
            KnowledgeArea demoArea) {
        CourseUnitEnrolment enrolment = new CourseUnitEnrolment(student, unit, previousYear,
                previousYear.getStartDate());
        boolean hasAreaAverage = index < STUDENTS_WITH_AREA_AVERAGE;
        boolean hasUniversityAverage = index < STUDENTS_WITH_AREA_AVERAGE + STUDENTS_WITH_UNIVERSITY_AVERAGE;
        if (hasAreaAverage || (hasUniversityAverage && !unit.belongsTo(demoArea))) {
            enrolment.recordGrade(gradeFor(index, unit));
        }
        enrolments.save(enrolment);
    }

    /**
     * A fixed grade between 8 and 20 for each student and course unit, so the demo is always the same.
     */
    private static BigDecimal gradeFor(int studentIndex, CourseUnit unit) {
        int unitNumber = Integer.parseInt(unit.getCode().substring(2));
        int base = 10 + (studentIndex * 7) % 9;
        int variation = (unitNumber * 3 + studentIndex) % 5 - 2;
        return BigDecimal.valueOf(Math.min(20, base + variation));
    }

    private AcademicYear previousYearOf(AcademicYear currentYear) {
        AcademicYear previous = AcademicYear.startingIn(currentYear.getStartYear() - 1);
        return years.findByStartDate(previous.getStartDate()).orElseGet(() -> years.save(previous));
    }

    private void assignDefaultTeacher(String courseUnitCode, AcademicYear currentYear) {
        CourseUnit unit = courseUnit(courseUnitCode);
        Teacher teacher = teachers.findByNumberContainingOrderByNumberAsc(DEFAULT_TEACHER_NUMBER).getFirst();
        if (assignments.findByCourseUnitAndAcademicYear(unit, currentYear).isEmpty()) {
            assignments.save(new TeachingAssignment(teacher, unit, currentYear));
        }
    }

    private CourseUnit courseUnit(String code) {
        return units.findAllByOrderByCurricularYearAscSemesterAscCodeAsc().stream()
                .filter(unit -> unit.getCode().equals(code))
                .findFirst()
                .orElseThrow();
    }
}
