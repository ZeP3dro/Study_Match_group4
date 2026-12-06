package pt.studymatch.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * The peer reviews a student received, summarised (UC14, UC20). The averages and the comments
 * are only available with at least 3 reviews, so the student cannot work out who wrote what.
 * It never says who wrote a review.
 */
public class PeerFeedback {

    public static final int MIN_REVIEWS = 3;

    private final List<PeerReview> reviews;

    public PeerFeedback(List<PeerReview> reviews) {
        this.reviews = List.copyOf(reviews);
    }

    public int reviewsCount() {
        return reviews.size();
    }

    public boolean hasEnoughReviews() {
        return reviews.size() >= MIN_REVIEWS;
    }

    public BigDecimal commitment() {
        return averageOf(PeerReview::getCommitment);
    }

    public BigDecimal knowledge() {
        return averageOf(PeerReview::getKnowledge);
    }

    public BigDecimal communication() {
        return averageOf(PeerReview::getCommunication);
    }

    public BigDecimal reliability() {
        return averageOf(PeerReview::getReliability);
    }

    /**
     * The comments in alphabetical order, so their order does not reveal who wrote them.
     */
    public List<String> comments() {
        if (!hasEnoughReviews()) {
            return List.of();
        }
        return reviews.stream()
                .map(PeerReview::getComment)
                .filter(comment -> comment != null)
                .sorted()
                .toList();
    }

    /**
     * Average of some ratings from 1 to 5, with one decimal place. Null with fewer than 3 ratings.
     */
    public static BigDecimal averageOfRatings(List<Integer> ratings) {
        if (ratings.size() < MIN_REVIEWS) {
            return null;
        }
        int total = 0;
        for (int rating : ratings) {
            total += rating;
        }
        return BigDecimal.valueOf(total).divide(BigDecimal.valueOf(ratings.size()), 1, RoundingMode.HALF_UP);
    }

    private BigDecimal averageOf(ToIntFunction<PeerReview> criterion) {
        return averageOfRatings(reviews.stream().map(criterion::applyAsInt).toList());
    }
}
