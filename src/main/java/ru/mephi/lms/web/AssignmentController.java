package ru.mephi.lms.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.lms.dto.Requests.Homework;
import ru.mephi.lms.dto.Views.Task;
import ru.mephi.lms.service.AssignmentService;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController extends CrudController<Homework, Task> {
  public AssignmentController(AssignmentService service) {
    super(service);
  }
}
