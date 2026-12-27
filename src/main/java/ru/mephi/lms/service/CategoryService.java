package ru.mephi.lms.service;

import org.springframework.stereotype.Service;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.dto.Views.*;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Service
public class CategoryService extends CrudService<Category, Name, Label> {

  public CategoryService(CategoryRepository repo) {
    super(repo, Category::new, "Категория");
  }

  @Override
  protected void apply(Category e, Name data) {
    e.setName(data.name().strip());
  }

  @Override
  protected Label view(Category e) {
    return Mapping.category(e);
  }
}
