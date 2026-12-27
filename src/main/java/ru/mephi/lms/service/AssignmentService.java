package ru.mephi.lms.service;

import static ru.mephi.lms.service.Access.require;

import org.springframework.stereotype.Service;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.dto.Views.*;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Service
public class AssignmentService extends CrudService<Assignment, Homework, Task> {
  private final LessonRepository lessons;
  private final SubmissionRepository submissions;

  public AssignmentService(
      AssignmentRepository repo, LessonRepository lessons, SubmissionRepository submissions) {
    super(repo, Assignment::new, "Задание");
    this.lessons = lessons;
    this.submissions = submissions;
  }

  @Override
  protected void apply(Assignment e, Homework data) {
    fixedParent(e, e.getLesson(), data.lessonId());
    Lesson lesson = require(lessons, data.lessonId(), "Урок");
    Access.owner(lesson.getModule().getCourse(), data.teacherId());
    if (!data.dueDate().isAfter(lesson.getStartsAt())) {
      throw Problem.invalid("Срок сдачи должен быть позже занятия");
    }
    if (e.getId() != null
        && submissions.findByAssignmentId(e.getId()).stream()
            .anyMatch(s -> s.getScore() != null && s.getScore() > data.maxScore())) {
      throw Problem.conflict("Максимум ниже уже выставленной оценки");
    }
    e.setLesson(lesson);
    e.setTitle(data.title().strip());
    e.setDescription(data.description());
    e.setMaxScore(data.maxScore());
    e.setDueDate(data.dueDate());
  }

  @Override
  protected Task view(Assignment e) {
    return Mapping.task(e);
  }
}
