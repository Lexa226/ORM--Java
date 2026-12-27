package ru.mephi.lms.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.lms.dto.Requests.Name;
import ru.mephi.lms.dto.Views.Label;
import ru.mephi.lms.service.CategoryService;

@RestController
@RequestMapping("/api/categories")
public class CategoryController extends CrudController<Name, Label> {
  public CategoryController(CategoryService service) {
    super(service);
  }
}
