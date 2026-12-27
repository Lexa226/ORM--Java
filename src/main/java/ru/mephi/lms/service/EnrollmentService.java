package ru.mephi.lms.service;

import static ru.mephi.lms.service.Access.require;

import java.time.Clock;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.lms.dto.Views.*;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Service
@RequiredArgsConstructor
@Transactional
public class EnrollmentService {
  private final CourseRepository courses;
  private final EnrollmentRepository enrollments;
  private final AssignmentRepository assignments;
  private final CourseReviewRepository reviews;
  private final Clock clock;
  private final Access access;

  public Registration enroll(Long courseId, Long studentId) {
    Course course = require(courses, courseId, "Курс");
    User student = access.user(studentId, Role.STUDENT);
    if (enrollments.findByCourseIdAndStudentId(courseId, studentId).isPresent()) {
      throw Problem.conflict("Студент уже записан на курс");
    }
    Enrollment enrollment = new Enrollment();
    enrollment.setCourse(course);
    enrollment.setStudent(student);
    enrollment.setEnrolledAt(clock.instant());
    enrollments.saveAndFlush(enrollment);
    return new Registration(enrollment.getId(), studentId, courseId, enrollment.getEnrolledAt());
  }

  public void leave(Long courseId, Long studentId) {
    Enrollment enrollment =
        enrollments
            .findByCourseIdAndStudentId(courseId, studentId)
            .orElseThrow(() -> Problem.missing("Запись на курс"));
    enrollments.delete(enrollment);
  }

  @Transactional(readOnly = true)
  public List<Person> students(Long courseId) {
    require(courses, courseId, "Курс");
    return enrollments.findByCourseId(courseId).stream()
        .map(e -> Mapping.person(e.getStudent()))
        .toList();
  }

  @Transactional(readOnly = true)
  public List<CourseInfo> courses(Long studentId) {
    access.user(studentId, Role.STUDENT);
    return enrollments.findByStudentId(studentId).stream()
        .map(e -> Mapping.info(e.getCourse()))
        .toList();
  }

  @Transactional(readOnly = true)
  public List<Task> tasks(Long studentId) {
    access.user(studentId, Role.STUDENT);
    var ids =
        enrollments.findByStudentId(studentId).stream().map(e -> e.getCourse().getId()).toList();
    return assignments.findByLessonModuleCourseIdInOrderByDueDateAsc(ids).stream()
        .map(Mapping::task)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<Comment> reviews(Long courseId) {
    require(courses, courseId, "Курс");
    return reviews.findByCourseId(courseId).stream().map(Mapping::comment).toList();
  }
}
