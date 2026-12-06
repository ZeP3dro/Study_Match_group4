package pt.studymatch.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.CourseUnitEnrolment;
import pt.studymatch.domain.GroupingContext;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.Teacher;
import pt.studymatch.repository.CourseUnitEnrolmentRepository;
import pt.studymatch.repository.GroupingContextRepository;

/**
 * UC17 grouping context: a teacher creates the activity for which groups will be formed
 * and sees the students that are eligible.
 */
@Service
@Transactional
public class GroupingContextService {

    private final GroupingContextRepository contexts;
    private final CourseUnitEnrolmentRepository enrolments;
    private final CourseUnitService units;
    private final AcademicYearService years;
    private final TeachingAssignmentService teaching;

    public GroupingContextService(GroupingContextRepository contexts, CourseUnitEnrolmentRepository enrolments,
            CourseUnitService units, AcademicYearService years, TeachingAssignmentService teaching) {
        this.contexts = contexts;
        this.enrolments = enrolments;
        this.units = units;
        this.years = years;
        this.teaching = teaching;
    }

    public GroupingContext create(Teacher teacher, Long courseUnitId, String activityName) {
        CourseUnit unit = units.findById(courseUnitId);
        if (!teaching.isAssigned(teacher, unit)) {
            throw new AccessDeniedException("The teacher is not assigned to this course unit");
        }
        GroupingContext context = new GroupingContext(unit, years.current(), activityName, teacher,
                LocalDateTime.now());
        GroupingContext.checkEnoughStudents(eligibleStudents(context).size());
        return contexts.save(context);
    }

    /**
     * UC22: the teacher defines the end of the activity and of the review period.
     */
    public GroupingContext scheduleReview(Teacher teacher, Long contextId, LocalDate activityEnd,
            LocalDate reviewEnd) {
        GroupingContext context = findOwned(teacher, contextId);
        context.scheduleReview(activityEnd, reviewEnd);
        return context;
    }

    @Transactional(readOnly = true)
    public List<GroupingContext> contextsOf(Teacher teacher) {
        return contexts.findByCreatedByOrderByCreatedAtDesc(teacher);
    }

    /**
     * Finds a context and checks that it belongs to the teacher.
     */
    @Transactional(readOnly = true)
    public GroupingContext findOwned(Teacher teacher, Long contextId) {
        GroupingContext context = contexts.findById(contextId)
                .orElseThrow(() -> new NoSuchElementException("Contexto de agrupamento não encontrado."));
        if (!context.isOwnedBy(teacher)) {
            throw new AccessDeniedException("The context belongs to another teacher");
        }
        return context;
    }

    /**
     * Eligible students: active students enrolled in the course unit in the academic year of the context.
     */
    @Transactional(readOnly = true)
    public List<Student> eligibleStudents(GroupingContext context) {
        return enrolments.findByCourseUnitAndAcademicYear(context.getCourseUnit(), context.getAcademicYear())
                .stream()
                .map(CourseUnitEnrolment::getStudent)
                .filter(Student::isEligibleForGroups)
                .sorted(Comparator.comparing(Student::getName))
                .toList();
    }
}
