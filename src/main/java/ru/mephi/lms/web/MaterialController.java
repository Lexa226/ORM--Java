package ru.mephi.lms.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.lms.dto.Requests.Resource;
import ru.mephi.lms.dto.Views.Link;
import ru.mephi.lms.service.MaterialService;

@RestController
@RequestMapping("/api/materials")
public class MaterialController extends CrudController<Resource, Link> {
  public MaterialController(MaterialService service) {
    super(service);
  }
}
