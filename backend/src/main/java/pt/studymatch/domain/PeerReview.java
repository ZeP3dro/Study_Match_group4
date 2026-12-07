package pt.studymatch.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * The review one member of a group gives to another member after the activity (UC22).
 * There is one review for each pair reviewer/reviewed in a group. Who wrote it is stored,
 * so it can be edited, but it is never shown to the reviewed student or to the teacher.
 */
@Entity
@Table(name = "peer_reviews",
        uniqueConstraints = @UniqueConstraint(columnNames = {"group_id", "reviewer_id", "reviewed_id"}))
public class PeerReview {

    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 5;
    public static final int MAX_COMMENT_LENGTH = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private StudentGroup group;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private Student reviewer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reviewed_id", nullable = false)
    private Student reviewed;

    @Column(name = "commitment", nullable = false)
    private int commitment;

    @Column(name = "knowledge", nullable = false)
    private int knowledge;

    @Column(name = "communication", nullable = false)
    private int communication;

    @Column(name = "reliability", nullable = false)
    private int reliability;

    @Column(name = "comment", nullable = true, length = MAX_COMMENT_LENGTH)
    private String comment;

    protected PeerReview() {
    }

    public PeerReview(StudentGroup group, Student reviewer, Student reviewed) {
        if (reviewer.getId().equals(reviewed.getId())) {
            throw new IllegalArgumentException("Não te podes avaliar a ti próprio.");
        }
        if (!group.hasMember(reviewer) || !group.hasMember(reviewed)) {
            throw new IllegalArgumentException("Só podes avaliar colegas do teu grupo.");
        }
        this.group = group;
        this.reviewer = reviewer;
        this.reviewed = reviewed;
    }

    /**
     * Sets or edits the ratings. Every criterion needs a rating from 1 to 5; the comment is optional.
     */
    public void rate(int commitment, int knowledge, int communication, int reliability, String comment) {
        this.commitment = validRating(commitment);
        this.knowledge = validRating(knowledge);
        this.communication = validRating(communication);
        this.reliability = validRating(reliability);
        this.comment = validComment(comment);
    }

    public static int validRating(int rating) {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new IllegalArgumentException("As classificações vão de 1 a 5.");
        }
        return rating;
    }

    private static String validComment(String comment) {
        if (comment == null || comment.isBlank()) {
            return null;
        }
        if (comment.strip().length() > MAX_COMMENT_LENGTH) {
            throw new IllegalArgumentException("O comentário pode ter no máximo 500 caracteres.");
        }
        return comment.strip();
    }

    public Long getId() {
        return id;
    }

    public StudentGroup getGroup() {
        return group;
    }

    public Student getReviewer() {
        return reviewer;
    }

    public Student getReviewed() {
        return reviewed;
    }

    public int getCommitment() {
        return commitment;
    }

    public int getKnowledge() {
        return knowledge;
    }

    public int getCommunication() {
        return communication;
    }

    public int getReliability() {
        return reliability;
    }

    public String getComment() {
        return comment;
    }
}
