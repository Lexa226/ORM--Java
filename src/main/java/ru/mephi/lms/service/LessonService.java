package ru.mephi.lms.service;

import static ru.mephi.lms.service.Access.require;

import org.springframework.stereotype.Service;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.dto.Views.*;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Service
public class LessonService extends CrudService<Lesson, LessonData, ClassInfo> {
  private final CourseModuleRepository modules;

  public LessonService(LessonRepository repo, CourseModuleRepository modules) {
    super(repo, Lesson::new, "Урок");
    this.modules = modules;
  }

  @Override
  protected void apply(Lesson e, LessonData data) {
    fixedParent(e, e.getModule(), data.moduleId());
    if (e.getAssignments().stream().anyMatch(a -> !a.getDueDate().isAfter(data.startsAt()))) {
      throw Problem.conflict("Занятие должно быть раньше срока сдачи заданий");
    }
    e.setModule(require(modules, data.moduleId(), "Модуль"));
    e.setTitle(data.title().strip());
    e.setContent(data.content());
    e.setStartsAt(data.startsAt());
  }

  @Override
  protected ClassInfo view(Lesson e) {
    return Mapping.lesson(e);
  }
}
