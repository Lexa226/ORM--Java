package ru.mephi.lms.service;

import static ru.mephi.lms.service.Access.require;

import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.dto.Views.*;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Service
public class CourseModuleService extends CrudService<CourseModule, ModuleData, Section> {
  private final CourseRepository courses;
  private final QuizRepository quizzes;

  public CourseModuleService(
      CourseModuleRepository repo, CourseRepository courses, QuizRepository quizzes) {
    super(repo, CourseModule::new, "Модуль");
    this.courses = courses;
    this.quizzes = quizzes;
  }

  @Override
  protected void apply(CourseModule e, ModuleData data) {
    fixedParent(e, e.getCourse(), data.courseId());
    e.setCourse(require(courses, data.courseId(), "Курс"));
    e.setTitle(data.title().strip());
    e.setOrderIndex(data.orderIndex());
  }

  @Override
  protected Section view(CourseModule e) {
    return section(e, quizzes.findByModuleId(e.getId()).map(Quiz::getId).orElse(null));
  }

  private Section section(CourseModule module, Long quizId) {
    return new Section(
        module.getId(),
        module.getCourse().getId(),
        module.getTitle(),
        module.getOrderIndex(),
        module.getLessons().stream().map(Mapping::lesson).toList(),
        quizId);
  }

  @Transactional(readOnly = true)
  public Outline outline(Long id) {
    Course course = courses.findDetailedById(id).orElseThrow(() -> Problem.missing("Курс"));
    var quizIds =
        quizzes.findByModuleCourseId(id).stream()
            .collect(Collectors.toMap(q -> q.getModule().getId(), Quiz::getId));
    return new Outline(
        Mapping.info(course),
        course.getModules().stream().map(m -> section(m, quizIds.get(m.getId()))).toList());
  }
}
