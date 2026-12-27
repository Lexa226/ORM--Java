package ru.mephi.lms.service;

import static ru.mephi.lms.service.Access.require;

import java.time.Clock;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.lms.dto.Requests.Attempt;
import ru.mephi.lms.dto.Views.Result;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ResultService {
  private final QuizRepository quizzes;
  private final QuizSubmissionRepository results;
  private final Access access;
  private final Clock clock;

  @Transactional
  public Result take(Long id, Attempt data) {
    Quiz quiz = require(quizzes, id, "Тест");
    User student = access.member(quiz.getModule().getCourse(), data.studentId());
    QuizSubmission result = new QuizSubmission();
    result.setStudent(student);
    result.setQuiz(quiz);
    result.setScore(QuizScorer.score(quiz.getQuestions(), data.answers()));
    result.setTotal(quiz.getQuestions().size());
    result.setTakenAt(clock.instant());
    return Mapping.result(results.saveAndFlush(result));
  }

  public Result get(Long id) {
    return Mapping.result(require(results, id, "Результат"));
  }

  public List<Result> byQuiz(Long id) {
    require(quizzes, id, "Тест");
    return results.findByQuizId(id).stream().map(Mapping::result).toList();
  }

  public List<Result> byStudent(Long id) {
    access.user(id, Role.STUDENT);
    return results.findByStudentId(id).stream().map(Mapping::result).toList();
  }
}
