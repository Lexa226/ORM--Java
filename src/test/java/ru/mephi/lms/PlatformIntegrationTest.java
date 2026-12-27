package ru.mephi.lms;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class PlatformIntegrationTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper mapper;
  @Autowired CourseRepository courses;
  @Autowired CourseModuleRepository modules;
  @Autowired LessonRepository lessons;
  @Autowired AssignmentRepository assignments;
  @Autowired TagRepository tags;
  @Autowired QuizSubmissionRepository results;
  @Autowired AnswerOptionRepository options;

  private Long teacher, student, category, course, module, lesson;
  private final Instant start = Instant.now().plus(1, ChronoUnit.DAYS);
  private final Instant due = start.plus(2, ChronoUnit.DAYS);

  private JsonNode send(MockHttpServletRequestBuilder request, Object data, int code)
      throws Exception {
    if (data != null)
      request.contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsBytes(data));
    var response = mvc.perform(request).andExpect(status().is(code)).andReturn().getResponse();
    return mapper.readTree(response.getContentAsByteArray());
  }

  private JsonNode read(String path) throws Exception {
    return send(get("/api/" + path), null, 200);
  }

  private Long create(String path, Object body) throws Exception {
    return send(post("/api/" + path), body, 201).required("id").asLong();
  }

  private Long account(Role role) throws Exception {
    return create("users", new Account("Пользователь", UUID.randomUUID() + "@example.org", role));
  }

  private CourseData courseData(String title, Long owner, Long... tagIds) {
    return new CourseData(title, "Описание", category, owner, Set.of(tagIds));
  }

  @BeforeEach
  void fixture() throws Exception {
    teacher = account(Role.TEACHER);
    student = account(Role.STUDENT);
    category = create("categories", new Name("Java " + UUID.randomUUID()));
    course = create("courses", courseData("Hibernate", teacher));
    module = create("modules", new ModuleData(course, "Введение", 1));
    lesson = create("lessons", new LessonData(module, "Основы", "Текст", start));
  }

  private void enroll() throws Exception {
    send(post("/api/courses/" + course + "/enroll?user=" + student), null, 201);
  }

  private Long homework() throws Exception {
    return create("assignments", new Homework(lesson, teacher, "Задача", "Текст", due, 10));
  }

  private Long submit(Long task) throws Exception {
    return create("assignments/" + task + "/submit", new Work(student, "Решение"));
  }

  private QuizData quizData(boolean secondCorrect) {
    return new QuizData(
        module,
        teacher,
        "JPA",
        List.of(
            new QuestionData(
                "Ключ?",
                List.of(new OptionData("@Id", true), new OptionData("@Entity", secondCorrect)))));
  }

  @Test
  void userCrudAndDuplicateEmail() throws Exception {
    String email = UUID.randomUUID() + "@example.org";
    var data = new Account("Ирина", email, Role.STUDENT);
    Long id = create("users", data);
    assertThat(read("users/" + id).get("name").asText()).isEqualTo("Ирина");
    send(
        post("/api/users"),
        new Account("Дубль", email.toUpperCase(Locale.ROOT), Role.STUDENT),
        409);
    send(put("/api/users/" + id), new Account("Ира", email, Role.STUDENT), 200);
    assertThat(read("users/" + id).get("name").asText()).isEqualTo("Ира");
    send(delete("/api/users/" + id), null, 204);
    send(get("/api/users/" + id), null, 404);
  }

  @Test
  void uniqueProfileAndForeignKey() throws Exception {
    var data = new Details(student, "Текст", null);
    Long id = create("profiles", data);
    send(post("/api/profiles"), data, 409);
    send(delete("/api/users/" + student), null, 409);
    send(delete("/api/profiles/" + id), null, 204);
    send(delete("/api/users/" + student), null, 204);
  }

  @Test
  void replaceCourseTeacherAndTags() throws Exception {
    Long tag = create("tags", new Name(UUID.randomUUID().toString()));
    Long next = account(Role.TEACHER);
    send(put("/api/courses/" + course), courseData("JPA", next, tag), 200);
    var saved = read("courses/" + course);
    assertThat(saved.get("title").asText()).isEqualTo("JPA");
    assertThat(saved.at("/teacher/id").asLong()).isEqualTo(next);
    assertThat(saved.at("/tags/0/id").asLong()).isEqualTo(tag);
    send(delete("/api/courses/" + course), null, 204);
    assertThat(tags.existsById(tag)).isTrue();
  }

  @Test
  void materialCrudAndOutline() throws Exception {
    var data = new Resource(lesson, "Справка", "https://example.org/docs");
    Long id = create("materials", data);
    send(put("/api/materials/" + id), new Resource(lesson, "Документация", data.url()), 200);
    assertThat(
            read("courses/" + course + "/outline")
                .at("/modules/0/lessons/0/materials/0/title")
                .asText())
        .isEqualTo("Документация");
    send(delete("/api/materials/" + id), null, 204);
    send(get("/api/materials/" + id), null, 404);
  }

  @Test
  void duplicateOrderInCourse() throws Exception {
    send(post("/api/modules"), new ModuleData(course, "Ещё", 1), 409);
  }

  @Test
  void cascadePersistAndDelete() {
    Course parent = courses.findDetailedById(course).orElseThrow();
    CourseModule next = new CourseModule();
    next.setTitle("Каскад");
    next.setOrderIndex(2);
    next.setCourse(parent);
    parent.getModules().add(next);
    courses.saveAndFlush(parent);
    assertThat(courses.findDetailedById(course).orElseThrow().getModules()).hasSize(2);
    courses.deleteById(course);
    assertThat(modules.existsById(module)).isFalse();
    assertThat(lessons.existsById(lesson)).isFalse();
  }

  @Test
  void lazyCollectionAndEntityGraph() {
    Course detached = courses.findById(course).orElseThrow();
    assertThatThrownBy(() -> detached.getModules().size())
        .isInstanceOf(LazyInitializationException.class);
    Course loaded = courses.findDetailedById(course).orElseThrow();
    assertThat(loaded.getModules()).extracting(CourseModule::getId).containsExactly(module);
  }

  @Test
  void roleChecks() throws Exception {
    send(post("/api/courses"), courseData("JPA", student), 403);
    send(post("/api/courses/" + course + "/enroll?user=" + teacher), null, 403);
    send(
        post("/api/assignments"), new Homework(lesson, student, "Название", "Текст", due, 10), 403);
  }

  @Test
  void enrollmentBothDirectionsAndWithdrawal() throws Exception {
    enroll();
    send(post("/api/courses/" + course + "/enroll?user=" + student), null, 409);
    assertThat(read("courses/" + course + "/students").at("/0/id").asLong()).isEqualTo(student);
    assertThat(read("users/" + student + "/courses").at("/0/id").asLong()).isEqualTo(course);
    send(delete("/api/courses/" + course), null, 409);
    send(delete("/api/courses/" + course + "/enroll?user=" + student), null, 204);
    assertThat(read("courses/" + course + "/students").size()).isZero();
    send(delete("/api/courses/" + course), null, 204);
  }

  @Test
  void cannotSubmitWithoutEnrollment() throws Exception {
    send(post("/api/assignments/" + homework() + "/submit"), new Work(student, "Ответ"), 403);
  }

  @Test
  void completeHomeworkLifecycle() throws Exception {
    enroll();
    Long task = homework();
    assertThat(read("users/" + student + "/assignments").at("/0/id").asLong()).isEqualTo(task);
    Long id = submit(task);
    send(post("/api/assignments/" + task + "/submit"), new Work(student, "Дубликат"), 409);
    send(put("/api/submissions/" + id + "/grade"), new Grade(teacher, 9, "Верно"), 200);
    assertThat(read("users/" + student + "/submissions").at("/0/score").asInt()).isEqualTo(9);
    assertThat(read("assignments/" + task + "/submissions").at("/0/feedback").asText())
        .isEqualTo("Верно");
    send(delete("/api/assignments/" + task), null, 409);
    assertThat(assignments.existsById(task)).isTrue();
  }

  @Test
  void gradeLimitsAndCourseOwner() throws Exception {
    enroll();
    Long task = homework();
    Long id = submit(task);
    String url = "/api/submissions/" + id + "/grade";
    send(put(url), new Grade(teacher, 11, null), 400);
    send(put(url), new Grade(account(Role.TEACHER), 8, null), 403);
    assertThat(read("submissions/" + id).get("score").isNull()).isTrue();
  }

  @Test
  void expiredAssignment() throws Exception {
    enroll();
    var task = assignments.findById(homework()).orElseThrow();
    task.setDueDate(Instant.EPOCH);
    assignments.saveAndFlush(task);
    send(post("/api/assignments/" + task.getId() + "/submit"), new Work(student, "Поздно"), 409);
  }

  @Test
  void quizHidesKeyAndSavesResult() throws Exception {
    enroll();
    Long id = create("quizzes", quizData(false));
    var quiz = read("quizzes/" + id);
    assertThat(quiz.toString()).doesNotContain("correct");
    var question = quiz.at("/questions/0");
    var body =
        new Attempt(
            student, Map.of(question.get("id").asLong(), question.at("/options/0/id").asLong()));
    Long result = create("quizzes/" + id + "/attempts", body);
    assertThat(read("results/" + result).get("score").asInt()).isEqualTo(1);
    assertThat(read("users/" + student + "/results").at("/0/id").asLong()).isEqualTo(result);
    assertThat(read("quizzes/" + id + "/results").at("/0/studentId").asLong()).isEqualTo(student);
    send(put("/api/quizzes/" + id), quizData(false), 409);
    send(delete("/api/quizzes/" + id), null, 409);
  }

  @Test
  void editThenRemoveUnusedQuiz() throws Exception {
    Long id = create("quizzes", quizData(false));
    long oldOption = read("quizzes/" + id).at("/questions/0/options/0/id").asLong();
    send(put("/api/quizzes/" + id), quizData(false), 200);
    assertThat(options.existsById(oldOption)).isFalse();
    send(delete("/api/quizzes/" + id), null, 204);
    send(get("/api/quizzes/" + id), null, 404);
  }

  @Test
  void rejectInvalidQuizAndForgedAnswer() throws Exception {
    enroll();
    send(post("/api/quizzes"), quizData(true), 400);
    Long id = create("quizzes", quizData(false));
    send(post("/api/quizzes/" + id + "/attempts"), new Attempt(student, Map.of(777L, 999L)), 400);
    assertThat(results.findByQuizId(id)).isEmpty();
  }

  @Test
  void invalidRequestsAreReported() throws Exception {
    send(post("/api/users"), new Account(" ", "bad", Role.STUDENT), 400);
    send(post("/api/assignments"), new Homework(lesson, teacher, "T", "D", Instant.EPOCH, 1), 400);
    send(post("/api/courses"), courseData("Курс", 999999L), 404);
    send(post("/api/quizzes"), Map.of("moduleId", module, "wrongKey", true), 400);
  }

  @Test
  void oneReviewPerEnrollmentPair() throws Exception {
    var data = new Review(course, student, 5, "Полезно");
    send(post("/api/reviews"), data, 403);
    enroll();
    Long id = create("reviews", data);
    send(post("/api/reviews"), data, 409);
    assertThat(read("courses/" + course + "/reviews").at("/0/rating").asInt()).isEqualTo(5);
    send(delete("/api/reviews/" + id), null, 204);
  }

  @Test
  void updateScheduleAndRemoveContent() throws Exception {
    send(put("/api/modules/" + module), new ModuleData(course, "Практика", 3), 200);
    send(
        put("/api/lessons/" + lesson),
        new LessonData(module, "SQL", "Практика", start.plusSeconds(60)),
        200);
    Long task = homework();
    send(
        put("/api/assignments/" + task),
        new Homework(lesson, teacher, "Запрос", "SQL", due, 12),
        200);
    var outline = read("courses/" + course + "/outline");
    assertThat(outline.at("/modules/0/orderIndex").asInt()).isEqualTo(3);
    assertThat(outline.at("/modules/0/lessons/0/title").asText()).isEqualTo("SQL");
    assertThat(outline.at("/modules/0/lessons/0/assignments/0/maxScore").asInt()).isEqualTo(12);
    send(delete("/api/assignments/" + task), null, 204);
    send(delete("/api/lessons/" + lesson), null, 204);
    send(delete("/api/modules/" + module), null, 204);
    assertThat(read("courses/" + course + "/outline").get("modules").size()).isZero();
  }

  @Test
  void cannotRescheduleLessonPastDeadline() throws Exception {
    homework();
    send(
        put("/api/lessons/" + lesson),
        new LessonData(module, "SQL", "Практика", due.plusSeconds(60)),
        409);
    assertThat(read("lessons/" + lesson).get("title").asText()).isEqualTo("Основы");
  }

  @Test
  void leavingDoesNotEraseSubmittedWork() throws Exception {
    enroll();
    Long task = homework();
    Long id = submit(task);
    send(delete("/api/courses/" + course + "/enroll?user=" + student), null, 204);
    assertThat(read("users/" + student + "/submissions").at("/0/id").asLong()).isEqualTo(id);
    enroll();
    send(post("/api/assignments/" + task + "/submit"), new Work(student, "Снова"), 409);
  }
}
