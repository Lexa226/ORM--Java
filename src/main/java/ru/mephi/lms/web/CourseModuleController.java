package ru.mephi.lms.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.lms.dto.Requests.ModuleData;
import ru.mephi.lms.dto.Views.Section;
import ru.mephi.lms.service.CourseModuleService;

@RestController
@RequestMapping("/api/modules")
public class CourseModuleController extends CrudController<ModuleData, Section> {
  public CourseModuleController(CourseModuleService service) {
    super(service);
  }
}
