package ru.mephi.lms.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.lms.dto.Requests.Name;
import ru.mephi.lms.dto.Views.Label;
import ru.mephi.lms.service.TagService;

@RestController
@RequestMapping("/api/tags")
public class TagController extends CrudController<Name, Label> {
  public TagController(TagService service) {
    super(service);
  }
}
