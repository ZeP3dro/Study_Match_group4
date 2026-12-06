package pt.studymatch.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.AcademicYear;
import pt.studymatch.domain.CourseUnitEnrolment;
import pt.studymatch.domain.GroupGenerator;
import pt.studymatch.domain.GroupingContext;
import pt.studymatch.domain.ProposedGroup;
import pt.studymatch.domain.ScoredStudent;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.StudentGroup;
import pt.studymatch.domain.Teacher;
import pt.studymatch.repository.CourseUnitEnrolmentRepository;
import pt.studymatch.repository.GroupRatingRepository;
import pt.studymatch.repository.PeerReviewRepository;
import pt.studymatch.repository.StudentGroupRepository;

/**
 * UC18: generates the groups of a context, stores them and returns them when asked again.
 * UC19: publishes the groups.
 * UC20: gives a student their published groups.
 */
@Service
@Transactional
public class GroupService {

    private final StudentGroupRepository groups;
    private final CourseUnitEnrolmentRepository enrolments;
    private final PeerReviewRepository reviews;
    private final GroupRatingRepository ratings;
    private final GroupingContextService contexts;
    private final AcademicYearService years;

    public GroupService(StudentGroupRepository groups, CourseUnitEnrolmentRepository enrolments,
            PeerReviewRepository reviews, GroupRatingRepository ratings,
            GroupingContextService contexts, AcademicYearService years) {
        this.groups = groups;
        this.enrolments = enrolments;
        this.reviews = reviews;
        this.ratings = ratings;
        this.contexts = contexts;
        this.years = years;
    }

    @Transactional(readOnly = true)
    public List<StudentGroup> groupsOf(GroupingContext context) {
        return groups.findByContextOrderByNumberAsc(context);
    }

    /**
     * Generates and stores the groups. When the context already has groups, they are only
     * replaced if the teacher confirmed it.
     */
    public List<StudentGroup> generate(Teacher teacher, Long contextId, boolean replaceExisting) {
        GroupingContext context = contexts.findOwned(teacher, contextId);
        context.checkCanGenerate(replaceExisting);

        List<Student> eligible = contexts.eligibleStudents(context);
        GroupingContext.checkEnoughStudents(eligible.size());
        List<ProposedGroup> proposal = GroupGenerator.generate(scoresOf(eligible, context));

        deleteGroupsOf(context);
        List<StudentGroup> saved = new ArrayList<>();
        for (ProposedGroup proposed : proposal) {
            StudentGroup group = new StudentGroup(context, proposed.getNumber());
            for (ScoredStudent member : proposed.getMembers()) {
                group.addMember(member.getStudent(), member.getScore(), member.getSource());
            }
            saved.add(groups.save(group));
        }
        context.markGenerated(LocalDateTime.now());
        return saved;
    }

    /**
     * UC19: publishes the proposed groups, so the students can see their group.
     */
    public GroupingContext publish(Teacher teacher, Long contextId) {
        GroupingContext context = contexts.findOwned(teacher, contextId);
        context.publish();
        return context;
    }

    /**
     * UC20: the groups of the student that are already published. Proposed groups stay hidden.
     */
    @Transactional(readOnly = true)
    public List<StudentGroup> publishedGroupsOf(Student student) {
        return groups.findByMembersStudent(student).stream()
                .filter(group -> group.getContext().isPublished())
                .toList();
    }

    /**
     * The published group of the student in one context. The answer is the same when the context
     * does not exist, is not published or does not include the student, so nothing is revealed.
     */
    @Transactional(readOnly = true)
    public StudentGroup publishedGroupOf(Student student, Long contextId) {
        return publishedGroupsOf(student).stream()
                .filter(group -> group.getContext().getId().equals(contextId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Ainda não tens um grupo publicado nesta atividade."));
    }

    private List<ScoredStudent> scoresOf(List<Student> students, GroupingContext context) {
        AcademicYear currentYear = years.current();
        int currentSemester = years.currentSemester();
        Map<Long, List<CourseUnitEnrolment>> enrolmentsByStudent = enrolmentsByStudent(students);
        return students.stream()
                .map(student -> ScoredStudent.calculate(student, context.getKnowledgeArea(),
                        enrolmentsByStudent.getOrDefault(student.getId(), List.of()),
                        currentYear, currentSemester))
                .toList();
    }

    /**
     * Reads the enrolments of all the students with a single query and separates them by student.
     * Before, there was one query for each student (see docs/quality-report.md).
     */
    private Map<Long, List<CourseUnitEnrolment>> enrolmentsByStudent(List<Student> students) {
        Map<Long, List<CourseUnitEnrolment>> byStudent = new HashMap<>();
        for (CourseUnitEnrolment enrolment : enrolments.findByStudentIn(students)) {
            Long studentId = enrolment.getStudent().getId();
            byStudent.computeIfAbsent(studentId, id -> new ArrayList<>()).add(enrolment);
        }
        return byStudent;
    }

    private void deleteGroupsOf(GroupingContext context) {
        List<StudentGroup> oldGroups = groups.findByContextOrderByNumberAsc(context);
        // UC22: the reviews belong to the old groups, so they are removed with them.
        reviews.deleteByGroupIn(oldGroups);
        ratings.deleteByGroupIn(oldGroups);
        reviews.flush();
        groups.deleteAll(oldGroups);
        // The old groups must leave the database before the new ones use the same numbers.
        groups.flush();
    }
}
