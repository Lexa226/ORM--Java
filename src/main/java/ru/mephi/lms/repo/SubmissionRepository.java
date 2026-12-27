package ru.mephi.lms.repo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.Submission;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
  List<Submission> findByStudentId(Long studentId);

  List<Submission> findByAssignmentId(Long assignmentId);

  boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
}
