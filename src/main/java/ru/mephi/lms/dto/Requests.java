package ru.mephi.lms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.hibernate.validator.constraints.URL;
import ru.mephi.lms.model.Role;

public final class Requests {
  private Requests() {}

  public record Account(
      @NotBlank @Size(max = 120) String name,
      @NotBlank @Email @Size(max = 254) String email,
      @NotNull Role role) {}

  public record Details(
      @NotNull @Positive Long userId,
      @Size(max = 4000) String bio,
      @URL @Pattern(regexp = "https?://.+") @Size(max = 1000) String avatarUrl) {}

  public record Name(@NotBlank @Size(max = 100) String name) {}

  public record CourseData(
      @NotBlank @Size(max = 180) String title,
      @NotBlank @Size(max = 10000) String description,
      @NotNull @Positive Long categoryId,
      @NotNull @Positive Long teacherId,
      Set<@NotNull @Positive Long> tagIds) {}

  public record ModuleData(
      @NotNull @Positive Long courseId,
      @NotBlank @Size(max = 180) String title,
      @NotNull @Positive Integer orderIndex) {}

  public record LessonData(
      @NotNull @Positive Long moduleId,
      @NotBlank @Size(max = 180) String title,
      @NotBlank @Size(max = 50000) String content,
      @NotNull Instant startsAt) {}

  public record Resource(
      @NotNull @Positive Long lessonId,
      @NotBlank @Size(max = 180) String title,
      @NotBlank @URL @Pattern(regexp = "https?://.+") @Size(max = 1000) String url) {}

  public record Homework(
      @NotNull @Positive Long lessonId,
      @NotNull @Positive Long teacherId,
      @NotBlank @Size(max = 180) String title,
      @NotBlank @Size(max = 10000) String description,
      @NotNull @Future Instant dueDate,
      @NotNull @Positive Integer maxScore) {}

  public record Work(
      @NotNull @Positive Long studentId, @NotBlank @Size(max = 50000) String content) {}

  public record Grade(
      @NotNull @Positive Long teacherId,
      @NotNull @PositiveOrZero Integer score,
      @Size(max = 5000) String feedback) {}

  public record Review(
      @NotNull @Positive Long courseId,
      @NotNull @Positive Long studentId,
      @NotNull @Min(1) @Max(5) Integer rating,
      @NotBlank @Size(max = 4000) String comment) {}

  public record OptionData(@NotBlank @Size(max = 1000) String text, @NotNull Boolean correct) {}

  public record QuestionData(
      @NotBlank @Size(max = 3000) String text,
      @NotNull @Size(min = 2, max = 10) List<@NotNull @Valid OptionData> options) {}

  public record QuizData(
      @NotNull @Positive Long moduleId,
      @NotNull @Positive Long teacherId,
      @NotBlank @Size(max = 180) String title,
      @NotNull @Size(min = 1, max = 100) List<@NotNull @Valid QuestionData> questions) {}

  public record Attempt(
      @NotNull @Positive Long studentId,
      @NotEmpty Map<@NotNull @Positive Long, @NotNull @Positive Long> answers) {}
}
