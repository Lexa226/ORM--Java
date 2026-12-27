package ru.mephi.lms.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.lms.dto.Requests.CourseData;
import ru.mephi.lms.dto.Views.CourseInfo;
import ru.mephi.lms.service.CourseService;

@RestController
@RequestMapping("/api/courses")
public class CourseController extends CrudController<CourseData, CourseInfo> {
  public CourseController(CourseService service) {
    super(service);
  }
}
