package pt.studymatch.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import pt.studymatch.enums.GroupingStatus;
import pt.studymatch.enums.ReviewState;

/**
 * The activity of a course unit for which groups are formed, e.g. "Trabalho Prático 1" (UC17).
 * The knowledge area used to balance the groups is the area of the course unit.
 */
@Entity
@Table(name = "grouping_contexts")
public class GroupingContext {

    public static final int MIN_ELIGIBLE_STUDENTS = 2;
    private static final int MAX_ACTIVITY_NAME_LENGTH = 120;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_unit_id", nullable = false)
    private CourseUnit courseUnit;

    @ManyToOne(optional = false)
    @JoinColumn(name = "academic_year_id", nullable = false)
    private AcademicYear academicYear;

    @Column(name = "activity_name", nullable = false, length = MAX_ACTIVITY_NAME_LENGTH)
    private String activityName;

    @ManyToOne(optional = false)
    @JoinColumn(name = "created_by_id", nullable = false)
    private Teacher createdBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "generated_at", nullable = true)
    private LocalDateTime generatedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private GroupingStatus status = GroupingStatus.NOT_GENERATED;

    // UC22: reviews are accepted after the activity ends and until the review period ends.
    @Column(name = "activity_end_date", nullable = true)
    private LocalDate activityEndDate;

    @Column(name = "review_period_end", nullable = true)
    private LocalDate reviewPeriodEnd;

    protected GroupingContext() {
    }

    public GroupingContext(CourseUnit courseUnit, AcademicYear academicYear, String activityName,
            Teacher createdBy, LocalDateTime createdAt) {
        if (activityName == null || activityName.isBlank()) {
            throw new IllegalArgumentException("O nome da atividade é obrigatório.");
        }
        if (activityName.strip().length() > MAX_ACTIVITY_NAME_LENGTH) {
            throw new IllegalArgumentException("O nome da atividade pode ter no máximo 120 caracteres.");
        }
        if (!courseUnit.hasKnowledgeArea()) {
            throw new IllegalArgumentException("A unidade curricular não tem área de conhecimento. "
                    + "Pede à administração académica para a definir.");
        }
        this.courseUnit = courseUnit;
        this.academicYear = academicYear;
        this.activityName = activityName.strip();
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    /**
     * UC17: groups need at least 2 eligible students.
     */
    public static void checkEnoughStudents(int eligibleStudents) {
        if (eligibleStudents < MIN_ELIGIBLE_STUDENTS) {
            throw new IllegalArgumentException("São precisos pelo menos 2 estudantes elegíveis para formar grupos. "
                    + "Esta unidade curricular tem " + eligibleStudents + ".");
        }
    }

    /**
     * Existing groups are only replaced when the teacher confirmed it. Published groups are
     * already visible to the students, so the message is different.
     */
    public void checkCanGenerate(boolean replaceExisting) {
        if (replaceExisting || status == GroupingStatus.NOT_GENERATED) {
            return;
        }
        if (status == GroupingStatus.PUBLISHED) {
            throw new IllegalArgumentException("Os grupos já foram publicados. "
                    + "Confirma que os queres substituir por uma nova proposta.");
        }
        throw new IllegalArgumentException("Já existe uma proposta de grupos. Confirma que a queres substituir.");
    }

    /**
     * New groups are always a proposal: the teacher has to review and publish them.
     */
    public void markGenerated(LocalDateTime moment) {
        generatedAt = moment;
        status = GroupingStatus.PROPOSED;
    }

    /**
     * UC19: a proposal becomes visible to the students. It can only be published once.
     */
    public void publish() {
        if (status == GroupingStatus.NOT_GENERATED) {
            throw new IllegalArgumentException("Ainda não há grupos para publicar. Gera primeiro uma proposta.");
        }
        if (status == GroupingStatus.PUBLISHED) {
            throw new IllegalArgumentException("Os grupos já estão publicados.");
        }
        status = GroupingStatus.PUBLISHED;
    }

    /**
     * UC22: defines when the activity ends and until when the members can review each other.
     */
    public void scheduleReview(LocalDate activityEnd, LocalDate reviewEnd) {
        if (activityEnd == null || reviewEnd == null) {
            throw new IllegalArgumentException("Indica o fim da atividade e o fim do período de avaliação.");
        }
        if (!reviewEnd.isAfter(activityEnd)) {
            throw new IllegalArgumentException("O período de avaliação tem de terminar depois do fim da atividade.");
        }
        this.activityEndDate = activityEnd;
        this.reviewPeriodEnd = reviewEnd;
    }

    /**
     * UC22: reviews open the day after the activity ends and close after the last day of the period.
     */
    public ReviewState reviewState(LocalDate today) {
        if (activityEndDate == null || reviewPeriodEnd == null) {
            return ReviewState.NOT_SCHEDULED;
        }
        if (!today.isAfter(activityEndDate)) {
            return ReviewState.NOT_STARTED;
        }
        if (today.isAfter(reviewPeriodEnd)) {
            return ReviewState.CLOSED;
        }
        return ReviewState.OPEN;
    }

    public boolean isPublished() {
        return status == GroupingStatus.PUBLISHED;
    }

    public boolean isOwnedBy(Teacher teacher) {
        return createdBy.getId().equals(teacher.getId());
    }

    public KnowledgeArea getKnowledgeArea() {
        return courseUnit.getKnowledgeArea();
    }

    public Long getId() {
        return id;
    }

    public CourseUnit getCourseUnit() {
        return courseUnit;
    }

    public AcademicYear getAcademicYear() {
        return academicYear;
    }

    public String getActivityName() {
        return activityName;
    }

    public Teacher getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public GroupingStatus getStatus() {
        return status;
    }

    public LocalDate getActivityEndDate() {
        return activityEndDate;
    }

    public LocalDate getReviewPeriodEnd() {
        return reviewPeriodEnd;
    }
}
