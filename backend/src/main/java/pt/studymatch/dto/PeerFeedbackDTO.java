package pt.studymatch.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * The peer reviews a student received, summarised and anonymous (UC14, UC20).
 * With fewer than 3 reviews the ratings are null and there are no comments.
 */
public class PeerFeedbackDTO {

    private final int reviewsCount;
    private final boolean enoughReviews;
    private final BigDecimal commitment;
    private final BigDecimal knowledge;
    private final BigDecimal communication;
    private final BigDecimal reliability;
    private final List<String> comments;

    public PeerFeedbackDTO(int reviewsCount, boolean enoughReviews, BigDecimal commitment, BigDecimal knowledge,
            BigDecimal communication, BigDecimal reliability, List<String> comments) {
        this.reviewsCount = reviewsCount;
        this.enoughReviews = enoughReviews;
        this.commitment = commitment;
        this.knowledge = knowledge;
        this.communication = communication;
        this.reliability = reliability;
        this.comments = comments;
    }

    public int getReviewsCount() {
        return reviewsCount;
    }

    public boolean getEnoughReviews() {
        return enoughReviews;
    }

    public BigDecimal getCommitment() {
        return commitment;
    }

    public BigDecimal getKnowledge() {
        return knowledge;
    }

    public BigDecimal getCommunication() {
        return communication;
    }

    public BigDecimal getReliability() {
        return reliability;
    }

    public List<String> getComments() {
        return comments;
    }
}
