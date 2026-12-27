package ru.mephi.lms.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.lms.dto.Requests.LessonData;
import ru.mephi.lms.dto.Views.ClassInfo;
import ru.mephi.lms.service.LessonService;

@RestController
@RequestMapping("/api/lessons")
public class LessonController extends CrudController<LessonData, ClassInfo> {
  public LessonController(LessonService service) {
    super(service);
  }
}
