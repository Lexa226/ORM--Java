package ru.mephi.lms.service;

import static ru.mephi.lms.service.Access.require;

import org.springframework.stereotype.Service;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.dto.Views.*;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Service
public class QuizService extends CrudService<Quiz, QuizData, TestInfo> {
  private final CourseModuleRepository modules;
  private final QuizSubmissionRepository results;

  public QuizService(
      QuizRepository repo, CourseModuleRepository modules, QuizSubmissionRepository results) {
    super(repo, Quiz::new, "Тест");
    this.modules = modules;
    this.results = results;
  }

  @Override
  protected void apply(Quiz e, QuizData data) {
    fixedParent(e, e.getModule(), data.moduleId());
    CourseModule module = require(modules, data.moduleId(), "Модуль");
    Access.owner(module.getCourse(), data.teacherId());
    if (e.getId() != null && results.existsByQuizId(e.getId())) {
      throw Problem.conflict("Нельзя изменить тест с результатами");
    }
    e.setModule(module);
    e.setTitle(data.title().strip());
    e.getQuestions().clear();
    for (var item : data.questions()) {
      if (item.options().stream().filter(OptionData::correct).count() != 1) {
        throw Problem.invalid("У каждого вопроса должен быть один правильный ответ");
      }
      Question question = new Question();
      question.setQuiz(e);
      question.setText(item.text());
      for (var input : item.options()) {
        AnswerOption option = new AnswerOption();
        option.setQuestion(question);
        option.setText(input.text());
        option.setCorrect(input.correct());
        question.getOptions().add(option);
      }
      e.getQuestions().add(question);
    }
  }

  @Override
  protected TestInfo view(Quiz e) {
    return Mapping.test(e);
  }
}
