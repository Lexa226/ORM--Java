package ru.mephi.lms.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.lms.dto.Requests.QuizData;
import ru.mephi.lms.dto.Views.TestInfo;
import ru.mephi.lms.service.QuizService;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController extends CrudController<QuizData, TestInfo> {
  public QuizController(QuizService service) {
    super(service);
  }
}
