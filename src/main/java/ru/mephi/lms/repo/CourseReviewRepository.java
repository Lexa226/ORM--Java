package ru.mephi.lms.repo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.CourseReview;

public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {
  List<CourseReview> findByCourseId(Long courseId);
}
