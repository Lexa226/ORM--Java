package ru.mephi.lms.dto;

import java.time.Instant;
import java.util.List;
import ru.mephi.lms.model.Role;

public final class Views {
  private Views() {}

  public record Person(Long id, String name, String email, Role role) {}

  public record Bio(Long id, Long userId, String bio, String avatarUrl) {}

  public record Label(Long id, String name) {}

  public record CourseInfo(
      Long id, String title, String description, Label category, Label teacher, List<Label> tags) {}

  public record Outline(CourseInfo course, List<Section> modules) {}

  public record Section(
      Long id, Long courseId, String title, int orderIndex, List<ClassInfo> lessons, Long quizId) {}

  public record ClassInfo(
      Long id,
      Long moduleId,
      String title,
      String content,
      Instant startsAt,
      List<Link> materials,
      List<Task> assignments) {}

  public record Link(Long id, Long lessonId, String title, String url) {}

  public record Task(
      Long id, Long lessonId, String title, String description, Instant dueDate, int maxScore) {}

  public record Registration(Long id, Long studentId, Long courseId, Instant enrolledAt) {}

  public record Solution(
      Long id,
      Long studentId,
      Long assignmentId,
      String content,
      Instant submittedAt,
      Integer score,
      String feedback) {}

  public record Comment(
      Long id, Long courseId, Long studentId, int rating, String comment, Instant createdAt) {}

  public record TestInfo(Long id, Long moduleId, String title, List<Prompt> questions) {}

  public record Prompt(Long id, String text, List<Choice> options) {}

  public record Choice(Long id, String text) {}

  public record Result(
      Long id, Long quizId, Long studentId, int score, int total, Instant takenAt) {}
}
