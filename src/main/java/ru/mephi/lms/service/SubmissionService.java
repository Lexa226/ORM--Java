package ru.mephi.lms.service;

import static ru.mephi.lms.service.Access.require;

import java.time.Clock;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.dto.Views.Solution;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubmissionService {
  private final AssignmentRepository assignments;
  private final SubmissionRepository submissions;
  private final Access access;
  private final Clock clock;

  @Transactional
  public Solution submit(Long id, Work data) {
    Assignment task = require(assignments, id, "Задание");
    User student = access.member(task.getLesson().getModule().getCourse(), data.studentId());
    if (submissions.existsByAssignmentIdAndStudentId(id, data.studentId())) {
      throw Problem.conflict("Решение уже отправлено");
    }
    var now = clock.instant();
    if (!now.isBefore(task.getDueDate())) {
      throw Problem.conflict("Срок сдачи истёк");
    }
    Submission submission = new Submission();
    submission.setStudent(student);
    submission.setAssignment(task);
    submission.setContent(data.content());
    submission.setSubmittedAt(now);
    return Mapping.solution(submissions.saveAndFlush(submission));
  }

  @Transactional
  public Solution grade(Long id, Grade data) {
    Submission s = require(submissions, id, "Решение");
    Assignment task = s.getAssignment();
    Access.owner(task.getLesson().getModule().getCourse(), data.teacherId());
    if (data.score() < 0 || data.score() > task.getMaxScore()) {
      throw Problem.invalid("Оценка должна быть от 0 до " + task.getMaxScore());
    }
    s.setScore(data.score());
    s.setFeedback(data.feedback());
    return Mapping.solution(s);
  }

  public Solution get(Long id) {
    return Mapping.solution(require(submissions, id, "Решение"));
  }

  public List<Solution> byAssignment(Long id) {
    require(assignments, id, "Задание");
    return submissions.findByAssignmentId(id).stream().map(Mapping::solution).toList();
  }

  public List<Solution> byStudent(Long id) {
    access.user(id, Role.STUDENT);
    return submissions.findByStudentId(id).stream().map(Mapping::solution).toList();
  }
}
