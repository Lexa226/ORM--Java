package ru.mephi.lms.repo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.QuizSubmission;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
  List<QuizSubmission> findByStudentId(Long studentId);

  List<QuizSubmission> findByQuizId(Long quizId);

  boolean existsByQuizId(Long quizId);
}
