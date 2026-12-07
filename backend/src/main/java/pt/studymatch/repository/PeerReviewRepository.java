package pt.studymatch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pt.studymatch.domain.PeerReview;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.StudentGroup;

public interface PeerReviewRepository extends JpaRepository<PeerReview, Long> {

    Optional<PeerReview> findByGroupAndReviewerAndReviewed(StudentGroup group, Student reviewer, Student reviewed);

    /** The reviews a student wrote in a group. */
    List<PeerReview> findByGroupAndReviewer(StudentGroup group, Student reviewer);

    /** The reviews a student received in a group. */
    List<PeerReview> findByGroupAndReviewed(StudentGroup group, Student reviewed);

    /** Every review a student received, in all groups. */
    List<PeerReview> findByReviewed(Student reviewed);

    void deleteByGroupIn(List<StudentGroup> groups);
}
