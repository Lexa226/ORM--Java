package ru.mephi.lms.web;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.dto.Views.*;
import ru.mephi.lms.service.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class LearningController {
  private final CourseModuleService modules;
  private final EnrollmentService enrollment;
  private final SubmissionService submissions;
  private final ResultService results;

  @GetMapping("/courses/{id}/outline")
  public Outline outline(@PathVariable Long id) {
    return modules.outline(id);
  }

  @PostMapping("/courses/{id}/enroll")
  @ResponseStatus(HttpStatus.CREATED)
  public Registration enroll(@PathVariable Long id, @RequestParam Long user) {
    return enrollment.enroll(id, user);
  }

  @DeleteMapping("/courses/{id}/enroll")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void leave(@PathVariable Long id, @RequestParam Long user) {
    enrollment.leave(id, user);
  }

  @GetMapping("/courses/{id}/students")
  public List<Person> students(@PathVariable Long id) {
    return enrollment.students(id);
  }

  @GetMapping("/courses/{id}/reviews")
  public List<Comment> reviews(@PathVariable Long id) {
    return enrollment.reviews(id);
  }

  @GetMapping("/users/{id}/courses")
  public List<CourseInfo> courses(@PathVariable Long id) {
    return enrollment.courses(id);
  }

  @GetMapping("/users/{id}/assignments")
  public List<Task> tasks(@PathVariable Long id) {
    return enrollment.tasks(id);
  }

  @PostMapping("/assignments/{id}/submit")
  @ResponseStatus(HttpStatus.CREATED)
  public Solution submit(@PathVariable Long id, @Valid @RequestBody Work work) {
    return submissions.submit(id, work);
  }

  @PutMapping("/submissions/{id}/grade")
  public Solution grade(@PathVariable Long id, @Valid @RequestBody Grade grade) {
    return submissions.grade(id, grade);
  }

  @GetMapping("/submissions/{id}")
  public Solution solution(@PathVariable Long id) {
    return submissions.get(id);
  }

  @GetMapping("/assignments/{id}/submissions")
  public List<Solution> byAssignment(@PathVariable Long id) {
    return submissions.byAssignment(id);
  }

  @GetMapping("/users/{id}/submissions")
  public List<Solution> work(@PathVariable Long id) {
    return submissions.byStudent(id);
  }

  @PostMapping("/quizzes/{id}/attempts")
  @ResponseStatus(HttpStatus.CREATED)
  public Result attempt(@PathVariable Long id, @Valid @RequestBody Attempt data) {
    return results.take(id, data);
  }

  @GetMapping("/quizzes/{id}/results")
  public List<Result> byQuiz(@PathVariable Long id) {
    return results.byQuiz(id);
  }

  @GetMapping("/users/{id}/results")
  public List<Result> byStudent(@PathVariable Long id) {
    return results.byStudent(id);
  }

  @GetMapping("/results/{id}")
  public Result result(@PathVariable Long id) {
    return results.get(id);
  }
}
