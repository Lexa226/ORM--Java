package ru.mephi.lms.service;

import static ru.mephi.lms.service.Access.require;

import org.springframework.stereotype.Service;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.dto.Views.*;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Service
public class MaterialService extends CrudService<Material, Resource, Link> {
  private final LessonRepository lessons;

  public MaterialService(MaterialRepository repo, LessonRepository lessons) {
    super(repo, Material::new, "Материал");
    this.lessons = lessons;
  }

  @Override
  protected void apply(Material e, Resource data) {
    fixedParent(e, e.getLesson(), data.lessonId());
    e.setLesson(require(lessons, data.lessonId(), "Урок"));
    e.setTitle(data.title().strip());
    e.setUrl(data.url());
  }

  @Override
  protected Link view(Material e) {
    return Mapping.link(e);
  }
}
