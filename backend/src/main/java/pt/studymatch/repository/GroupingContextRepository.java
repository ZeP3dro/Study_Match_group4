package pt.studymatch.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pt.studymatch.domain.GroupingContext;
import pt.studymatch.domain.Teacher;

public interface GroupingContextRepository extends JpaRepository<GroupingContext, Long> {

    List<GroupingContext> findByCreatedByOrderByCreatedAtDesc(Teacher teacher);
}
