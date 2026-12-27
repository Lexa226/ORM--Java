package ru.mephi.lms.repo;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.Quiz;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
  List<Quiz> findByModuleCourseId(Long courseId);

  Optional<Quiz> findByModuleId(Long moduleId);
}
