package pt.studymatch.mapper;

import org.springframework.stereotype.Component;
import pt.studymatch.domain.PeerFeedback;
import pt.studymatch.domain.PeerReview;
import pt.studymatch.dto.PeerFeedbackDTO;
import pt.studymatch.dto.PeerReviewDTO;

/**
 * Converts peer reviews to DTOs. The reviewer is never part of a DTO, so reviews stay anonymous.
 */
@Component
public class PeerReviewMapper {

    public PeerReviewDTO toDTO(PeerReview review) {
        return new PeerReviewDTO(review.getReviewed().getId(), review.getCommitment(), review.getKnowledge(),
                review.getCommunication(), review.getReliability(), review.getComment());
    }

    public PeerFeedbackDTO toDTO(PeerFeedback feedback) {
        return new PeerFeedbackDTO(feedback.reviewsCount(), feedback.hasEnoughReviews(), feedback.commitment(),
                feedback.knowledge(), feedback.communication(), feedback.reliability(), feedback.comments());
    }
}
