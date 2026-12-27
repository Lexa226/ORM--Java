package ru.mephi.lms.service;

import static ru.mephi.lms.service.Access.require;

import org.springframework.stereotype.Service;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.dto.Views.*;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Service
public class CourseReviewService extends CrudService<CourseReview, Review, Comment> {
  private final CourseRepository courses;
  private final Access access;
  private final java.time.Clock clock;

  public CourseReviewService(
      CourseReviewRepository repo, CourseRepository courses, Access access, java.time.Clock clock) {
    super(repo, CourseReview::new, "Отзыв");
    this.courses = courses;
    this.access = access;
    this.clock = clock;
  }

  @Override
  protected void apply(CourseReview e, Review data) {
    fixedParent(e, e.getCourse(), data.courseId());
    fixedParent(e, e.getStudent(), data.studentId());
    Course course = require(courses, data.courseId(), "Курс");
    e.setStudent(access.member(course, data.studentId()));
    e.setCourse(course);
    e.setRating(data.rating());
    e.setComment(data.comment());
    if (e.getId() == null) {
      e.setCreatedAt(clock.instant());
    }
  }

  @Override
  protected Comment view(CourseReview e) {
    return Mapping.comment(e);
  }
}
