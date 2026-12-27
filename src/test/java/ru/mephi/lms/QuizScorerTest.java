package ru.mephi.lms;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import ru.mephi.lms.model.*;
import ru.mephi.lms.service.*;

class QuizScorerTest {
  private final List<Question> questions = List.of(question(1L, 10L), question(2L, 20L));

  private Question question(long id, long answer) {
    var question = mock(Question.class);
    var correct = mock(AnswerOption.class);
    var wrong = mock(AnswerOption.class);
    when(question.getId()).thenReturn(id);
    when(correct.getId()).thenReturn(answer);
    when(correct.isCorrect()).thenReturn(true);
    when(wrong.getId()).thenReturn(answer + 1);
    when(question.getOptions()).thenReturn(List.of(correct, wrong));
    return question;
  }

  @Test
  void perfectScore() {
    assertThat(QuizScorer.score(questions, Map.of(1L, 10L, 2L, 20L))).isEqualTo(2);
  }

  @Test
  void partialScore() {
    assertThat(QuizScorer.score(questions, Map.of(1L, 11L, 2L, 20L))).isEqualTo(1);
  }

  @Test
  void noCorrectAnswers() {
    assertThat(QuizScorer.score(questions, Map.of(1L, 11L, 2L, 21L))).isZero();
  }

  @Test
  void incompleteAttempt() {
    assertThatThrownBy(() -> QuizScorer.score(questions, Map.of(1L, 10L)))
        .isInstanceOf(Problem.class);
  }

  @Test
  void answerBelongsToAnotherQuestion() {
    assertThatThrownBy(() -> QuizScorer.score(questions, Map.of(1L, 20L, 2L, 10L)))
        .isInstanceOf(Problem.class);
  }

  @Test
  void unknownQuestion() {
    assertThatThrownBy(() -> QuizScorer.score(questions, Map.of(3L, 10L, 2L, 20L)))
        .isInstanceOf(Problem.class);
  }
}
