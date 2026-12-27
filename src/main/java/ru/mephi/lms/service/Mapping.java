package ru.mephi.lms.service;

import java.util.Comparator;
import ru.mephi.lms.dto.Views.*;
import ru.mephi.lms.model.*;

final class Mapping {
  private Mapping() {}

  static Person person(User u) {
    return new Person(u.getId(), u.getName(), u.getEmail(), u.getRole());
  }

  static Bio bio(Profile p) {
    return new Bio(p.getId(), p.getUser().getId(), p.getBio(), p.getAvatarUrl());
  }

  static Label category(Category c) {
    return new Label(c.getId(), c.getName());
  }

  static Label tag(Tag t) {
    return new Label(t.getId(), t.getName());
  }

  static CourseInfo info(Course c) {
    User teacher = c.getTeacher();
    return new CourseInfo(
        c.getId(),
        c.getTitle(),
        c.getDescription(),
        category(c.getCategory()),
        new Label(teacher.getId(), teacher.getName()),
        c.getTags().stream().map(Mapping::tag).sorted(Comparator.comparing(Label::name)).toList());
  }

  static ClassInfo lesson(Lesson l) {
    return new ClassInfo(
        l.getId(),
        l.getModule().getId(),
        l.getTitle(),
        l.getContent(),
        l.getStartsAt(),
        l.getMaterials().stream().map(Mapping::link).toList(),
        l.getAssignments().stream().map(Mapping::task).toList());
  }

  static Link link(Material m) {
    return new Link(m.getId(), m.getLesson().getId(), m.getTitle(), m.getUrl());
  }

  static Task task(Assignment a) {
    return new Task(
        a.getId(),
        a.getLesson().getId(),
        a.getTitle(),
        a.getDescription(),
        a.getDueDate(),
        a.getMaxScore());
  }

  static Solution solution(Submission s) {
    return new Solution(
        s.getId(),
        s.getStudent().getId(),
        s.getAssignment().getId(),
        s.getContent(),
        s.getSubmittedAt(),
        s.getScore(),
        s.getFeedback());
  }

  static Comment comment(CourseReview r) {
    return new Comment(
        r.getId(),
        r.getCourse().getId(),
        r.getStudent().getId(),
        r.getRating(),
        r.getComment(),
        r.getCreatedAt());
  }

  static TestInfo test(Quiz q) {
    return new TestInfo(
        q.getId(),
        q.getModule().getId(),
        q.getTitle(),
        q.getQuestions().stream()
            .map(
                question ->
                    new Prompt(
                        question.getId(),
                        question.getText(),
                        question.getOptions().stream()
                            .map(o -> new Choice(o.getId(), o.getText()))
                            .toList()))
            .toList());
  }

  static Result result(QuizSubmission s) {
    return new Result(
        s.getId(),
        s.getQuiz().getId(),
        s.getStudent().getId(),
        s.getScore(),
        s.getTotal(),
        s.getTakenAt());
  }
}
