package ru.mephi.lms.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Component
@RequiredArgsConstructor
public class Access {
  private final UserRepository users;
  private final EnrollmentRepository enrollments;

  static <T> T require(JpaRepository<T, Long> repo, Long id, String label) {
    return repo.findById(id).orElseThrow(() -> Problem.missing(label + " #" + id));
  }

  User user(Long id, Role role) {
    User user = require(users, id, "Пользователь");
    if (user.getRole() != role) {
      throw Problem.forbidden("Требуется роль " + role);
    }
    return user;
  }

  User member(Course course, Long id) {
    User student = user(id, Role.STUDENT);
    if (enrollments.findByCourseIdAndStudentId(course.getId(), id).isEmpty()) {
      throw Problem.forbidden("Сначала запишитесь на курс");
    }
    return student;
  }

  static void owner(Course course, Long teacherId) {
    if (!course.getTeacher().getId().equals(teacherId)) {
      throw Problem.forbidden("Действие доступно преподавателю курса");
    }
  }
}
