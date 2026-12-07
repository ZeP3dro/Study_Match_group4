package pt.studymatch.dto;

import java.util.List;

/**
 * What the student already submitted in a group, so it can be edited (UC22).
 */
public class MyReviewsDTO {

    private final Integer myGroupRating;
    private final List<PeerReviewDTO> reviews;

    public MyReviewsDTO(Integer myGroupRating, List<PeerReviewDTO> reviews) {
        this.myGroupRating = myGroupRating;
        this.reviews = reviews;
    }

    /** Null when the student did not rate the group yet. */
    public Integer getMyGroupRating() {
        return myGroupRating;
    }

    public List<PeerReviewDTO> getReviews() {
        return reviews;
    }
}
