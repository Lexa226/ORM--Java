package ru.mephi.lms.service;

import java.util.List;
import java.util.Map;
import ru.mephi.lms.model.AnswerOption;
import ru.mephi.lms.model.Question;

public final class QuizScorer {
  private QuizScorer() {}

  public static int score(List<Question> questions, Map<Long, Long> answers) {
    if (questions.isEmpty() || answers.size() != questions.size()) {
      throw Problem.invalid("Нужен ответ на каждый вопрос");
    }
    int score = 0;
    for (Question question : questions) {
      Long choice = answers.get(question.getId());
      AnswerOption selected =
          question.getOptions().stream()
              .filter(option -> option.getId().equals(choice))
              .findFirst()
              .orElseThrow(
                  () -> Problem.invalid("Неизвестный ответ на вопрос " + question.getId()));
      if (selected.isCorrect()) {
        score++;
      }
    }
    return score;
  }
}
