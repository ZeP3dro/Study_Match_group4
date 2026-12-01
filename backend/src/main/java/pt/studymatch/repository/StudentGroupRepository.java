package pt.studymatch.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pt.studymatch.domain.GroupingContext;
import pt.studymatch.domain.StudentGroup;

public interface StudentGroupRepository extends JpaRepository<StudentGroup, Long> {

    List<StudentGroup> findByContextOrderByNumberAsc(GroupingContext context);
}
