package pt.studymatch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pt.studymatch.domain.GroupRating;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.StudentGroup;

public interface GroupRatingRepository extends JpaRepository<GroupRating, Long> {

    Optional<GroupRating> findByGroupAndReviewer(StudentGroup group, Student reviewer);

    List<GroupRating> findByGroup(StudentGroup group);

    void deleteByGroupIn(List<StudentGroup> groups);
}
