package ru.mephi.lms;

import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.model.Role;
import ru.mephi.lms.repo.UserRepository;
import ru.mephi.lms.service.*;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "campus.demo", havingValue = "true")
@Slf4j
public class DemoData implements ApplicationRunner {
  private final UserRepository accounts;
  private final UserService users;
  private final ProfileService profiles;
  private final CategoryService categories;
  private final TagService tags;
  private final CourseService courses;
  private final CourseModuleService modules;
  private final LessonService lessons;
  private final MaterialService materials;
  private final AssignmentService assignments;
  private final EnrollmentService enrollment;
  private final SubmissionService submissions;
  private final QuizService quizzes;
  private final ResultService results;
  private final Clock clock;

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    if (accounts.count() > 0) return;
    var teacher = users.create(new Account("Анна Крылова", "anna@example.org", Role.TEACHER));
    var student = users.create(new Account("Алексей Соколов", "alex@example.org", Role.STUDENT));
    var peer = users.create(new Account("Мария Орлова", "maria@example.org", Role.STUDENT));
    profiles.create(new Details(teacher.id(), "Преподаватель Java и баз данных", null));
    var category = categories.create(new Name("Базы данных"));
    var java = tags.create(new Name("Java"));
    var jpa = tags.create(new Name("JPA"));
    var course =
        courses.create(
            new CourseData(
                "ORM и Hibernate",
                "От первой сущности до оптимизации запросов в Spring Data JPA.",
                category.id(),
                teacher.id(),
                Set.of(java.id(), jpa.id())));
    enrollment.enroll(course.id(), student.id());
    enrollment.enroll(course.id(), peer.id());
    var first = modules.create(new ModuleData(course.id(), "Основы ORM", 1));
    var second = modules.create(new ModuleData(course.id(), "Связи и загрузка данных", 2));
    var start =
        clock
            .instant()
            .plus(1, ChronoUnit.DAYS)
            .truncatedTo(ChronoUnit.DAYS)
            .plus(15, ChronoUnit.HOURS);
    var intro =
        lessons.create(
            new LessonData(
                first.id(),
                "От таблицы к объекту",
                "ORM сопоставляет строки таблицы объектам Java. Пометьте класс аннотацией @Entity,"
                    + " а первичный ключ — @Id. Для создания объекта Hibernate нужен конструктор"
                    + " без аргументов.",
                start));
    materials.create(
        new Resource(
            intro.id(), "Руководство Hibernate ORM", "https://hibernate.org/orm/documentation/"));
    lessons.create(
        new LessonData(
            first.id(),
            "Жизненный цикл сущности",
            "После persist объект становится управляемым. При flush Hibernate синхронизирует"
                + " изменения с БД. После clear изменения объекта больше не отслеживаются.",
            start.plus(2, ChronoUnit.DAYS)));
    var relations =
        lessons.create(
            new LessonData(
                second.id(),
                "Связи OneToMany и ManyToOne",
                "Внешний ключ хранит дочерняя строка. Укажите @ManyToOne в классе урока и mappedBy"
                    + " в коллекции модуля. При добавлении урока обновите обе стороны связи.",
                start.plus(4, ChronoUnit.DAYS)));
    lessons.create(
        new LessonData(
            second.id(),
            "Ленивая загрузка и N+1",
            "Коллекция LAZY загружается при первом обращении. Для чтения за границами транзакции"
                + " подготовьте DTO внутри сервиса или заранее загрузите нужную связь через"
                + " EntityGraph.",
            start.plus(6, ChronoUnit.DAYS)));
    var task =
        assignments.create(
            new Homework(
                intro.id(),
                teacher.id(),
                "Сущность Book",
                "Опишите JPA-сущность книги с генерируемым ключом и обязательным названием.",
                start.plus(3, ChronoUnit.DAYS),
                10));
    assignments.create(
        new Homework(
            relations.id(),
            teacher.id(),
            "Автор и книги",
            "Добавьте класс Author и двустороннюю связь с Book. Укажите владельца связи.",
            start.plus(8, ChronoUnit.DAYS),
            20));
    var solution =
        submissions.submit(
            task.id(),
            new Work(
                peer.id(),
                "@Entity public class Book { @Id @GeneratedValue Long id; @Column(nullable=false)"
                    + " String title; }"));
    submissions.grade(
        solution.id(), new Grade(teacher.id(), 10, "Ключ и ограничение указаны верно."));
    var quiz =
        quizzes.create(
            new QuizData(
                first.id(),
                teacher.id(),
                "Основы JPA",
                List.of(
                    new QuestionData(
                        "Какая аннотация задаёт первичный ключ?",
                        List.of(
                            new OptionData("@Column", false),
                            new OptionData("@Id", true),
                            new OptionData("@Table", false))),
                    new QuestionData(
                        "Что делает flush()?",
                        List.of(
                            new OptionData("Синхронизирует изменения с БД", true),
                            new OptionData("Закрывает сессию", false))))));
    var q = quiz.questions();
    results.take(
        quiz.id(),
        new Attempt(
            peer.id(),
            Map.of(
                q.get(0).id(),
                q.get(0).options().get(1).id(),
                q.get(1).id(),
                q.get(1).options().getFirst().id())));
    log.info("Создан демонстрационный курс #{}", course.id());
  }
}
