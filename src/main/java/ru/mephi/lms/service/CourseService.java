package ru.mephi.lms.service;

import static ru.mephi.lms.service.Access.require;

import org.springframework.stereotype.Service;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.dto.Views.*;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Service
public class CourseService extends CrudService<Course, CourseData, CourseInfo> {
  private final Access access;
  private final CategoryRepository categories;
  private final TagRepository tags;

  public CourseService(
      CourseRepository repo, Access access, CategoryRepository categories, TagRepository tags) {
    super(repo, Course::new, "Курс");
    this.access = access;
    this.categories = categories;
    this.tags = tags;
  }

  @Override
  protected void apply(Course e, CourseData data) {
    e.setTitle(data.title().strip());
    e.setDescription(data.description());
    e.setTeacher(access.user(data.teacherId(), Role.TEACHER));
    e.setCategory(require(categories, data.categoryId(), "Категория"));
    e.getTags().clear();
    if (data.tagIds() != null) {
      var selected = tags.findAllById(data.tagIds());
      if (selected.size() != data.tagIds().size()) {
        throw Problem.missing("Тег");
      }
      e.getTags().addAll(selected);
    }
  }

  @Override
  protected CourseInfo view(Course e) {
    return Mapping.info(e);
  }
}
