package ru.mephi.lms.repo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.Assignment;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
  List<Assignment> findByLessonModuleCourseIdInOrderByDueDateAsc(List<Long> courseIds);
}
