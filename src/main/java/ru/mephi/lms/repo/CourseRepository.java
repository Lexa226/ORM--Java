package ru.mephi.lms.repo;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
  @EntityGraph(attributePaths = {"modules", "category", "teacher"})
  Optional<Course> findDetailedById(Long id);

  List<Course> findByCategoryId(Long categoryId);
}
