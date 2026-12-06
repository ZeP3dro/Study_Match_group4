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
 * The overall rating, from 1 to 5, that a member gives to their own group (UC22).
 * Each member gives at most one rating to the group.
 */
@Entity
@Table(name = "group_ratings",
        uniqueConstraints = @UniqueConstraint(columnNames = {"group_id", "reviewer_id"}))
public class GroupRating {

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

    @Column(name = "rating", nullable = false)
    private int rating;

    protected GroupRating() {
    }

    public GroupRating(StudentGroup group, Student reviewer, int rating) {
        if (!group.hasMember(reviewer)) {
            throw new IllegalArgumentException("Só podes avaliar o teu próprio grupo.");
        }
        this.group = group;
        this.reviewer = reviewer;
        changeRating(rating);
    }

    public void changeRating(int newRating) {
        this.rating = PeerReview.validRating(newRating);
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

    public int getRating() {
        return rating;
    }
}
