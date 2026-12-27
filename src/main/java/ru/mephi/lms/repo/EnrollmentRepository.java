package ru.mephi.lms.repo;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
  Optional<Enrollment> findByCourseIdAndStudentId(Long courseId, Long studentId);

  List<Enrollment> findByCourseId(Long courseId);

  List<Enrollment> findByStudentId(Long studentId);
}
