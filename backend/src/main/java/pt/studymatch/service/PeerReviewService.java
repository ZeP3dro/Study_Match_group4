package pt.studymatch.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.GroupMembership;
import pt.studymatch.domain.GroupRating;
import pt.studymatch.domain.GroupingContext;
import pt.studymatch.domain.PeerFeedback;
import pt.studymatch.domain.PeerReview;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.StudentGroup;
import pt.studymatch.enums.ReviewState;
import pt.studymatch.repository.GroupRatingRepository;
import pt.studymatch.repository.PeerReviewRepository;

/**
 * UC22: members of a published group review each other and rate the group, after the activity
 * ends and until the review period closes. The results are only used after the period closes.
 */
@Service
@Transactional
public class PeerReviewService {

    private final PeerReviewRepository reviews;
    private final GroupRatingRepository ratings;
    private final GroupService groups;
    private final AcademicYearService years;

    public PeerReviewService(PeerReviewRepository reviews, GroupRatingRepository ratings, GroupService groups,
            AcademicYearService years) {
        this.reviews = reviews;
        this.ratings = ratings;
        this.groups = groups;
        this.years = years;
    }

    /**
     * Creates the review of a colleague, or edits it when it already exists.
     */
    public PeerReview review(Student reviewer, Long contextId, Long reviewedStudentId, int commitment,
            int knowledge, int communication, int reliability, String comment) {
        StudentGroup group = openGroupOf(reviewer, contextId);
        Student reviewed = group.getMembers().stream()
                .map(GroupMembership::getStudent)
                .filter(member -> member.getId().equals(reviewedStudentId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Esse estudante não pertence ao teu grupo."));
        PeerReview review = reviews.findByGroupAndReviewerAndReviewed(group, reviewer, reviewed)
                .orElseGet(() -> new PeerReview(group, reviewer, reviewed));
        review.rate(commitment, knowledge, communication, reliability, comment);
        return reviews.save(review);
    }

    /**
     * Gives the overall rating of the group, or changes it when it already exists.
     */
    public GroupRating rateGroup(Student reviewer, Long contextId, int rating) {
        StudentGroup group = openGroupOf(reviewer, contextId);
        Optional<GroupRating> existing = ratings.findByGroupAndReviewer(group, reviewer);
        if (existing.isPresent()) {
            existing.get().changeRating(rating);
            return existing.get();
        }
        return ratings.save(new GroupRating(group, reviewer, rating));
    }

    /** The reviews the student wrote in this group, so they can be edited. */
    @Transactional(readOnly = true)
    public List<PeerReview> writtenBy(Student reviewer, StudentGroup group) {
        return reviews.findByGroupAndReviewer(group, reviewer);
    }

    @Transactional(readOnly = true)
    public Integer groupRatingBy(Student reviewer, StudentGroup group) {
        return ratings.findByGroupAndReviewer(group, reviewer).map(GroupRating::getRating).orElse(null);
    }

    /**
     * UC20: what the student received in one group. It is empty until the review period closes.
     */
    @Transactional(readOnly = true)
    public PeerFeedback feedbackIn(Student student, StudentGroup group) {
        if (!isClosed(group.getContext())) {
            return new PeerFeedback(List.of());
        }
        return new PeerFeedback(reviews.findByGroupAndReviewed(group, student));
    }

    /**
     * Average of the overall ratings of a group. Null until the period closes or with fewer than 3 ratings.
     */
    @Transactional(readOnly = true)
    public BigDecimal groupRatingOf(StudentGroup group) {
        if (!isClosed(group.getContext())) {
            return null;
        }
        return PeerFeedback.averageOfRatings(ratings.findByGroup(group).stream().map(GroupRating::getRating).toList());
    }

    /**
     * UC14: every review the student received in activities whose review period already closed.
     */
    @Transactional(readOnly = true)
    public PeerFeedback profileFeedbackOf(Student student) {
        return new PeerFeedback(reviews.findByReviewed(student).stream()
                .filter(review -> isClosed(review.getGroup().getContext()))
                .toList());
    }

    private boolean isClosed(GroupingContext context) {
        return context.reviewState(years.today()) == ReviewState.CLOSED;
    }

    /**
     * The published group of the student in the context, only while reviews are accepted.
     */
    private StudentGroup openGroupOf(Student student, Long contextId) {
        StudentGroup group = groups.publishedGroupOf(student, contextId);
        LocalDate today = years.today();
        ReviewState state = group.getContext().reviewState(today);
        if (state == ReviewState.NOT_SCHEDULED) {
            throw new IllegalArgumentException("O docente ainda não definiu o período de avaliação entre colegas.");
        }
        if (state == ReviewState.NOT_STARTED) {
            throw new IllegalArgumentException("A avaliação entre colegas só abre depois de a atividade terminar.");
        }
        if (state == ReviewState.CLOSED) {
            throw new IllegalArgumentException("O período de avaliação terminou. Já não são aceites avaliações.");
        }
        return group;
    }
}
