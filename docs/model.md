# Модель учебной платформы

В проекте 16 классов с `@Entity`. Все наследуют `BaseEntity` с числовым первичным ключом `id` и стратегией `IDENTITY`. Базовый класс отмечен `@MappedSuperclass` и не создаёт таблицу. В PostgreSQL получается 17 предметных таблиц с учётом `course_tag`.

## Пользователи и каталог

```mermaid
erDiagram
    User ||--o| Profile : has
    User ||--o{ Course : teaches
    Category ||--o{ Course : groups
    User ||--o{ Enrollment : joins
    Course ||--o{ Enrollment : accepts
    Course }o--o{ Tag : course_tag
    User ||--o{ CourseReview : writes
    Course ||--o{ CourseReview : receives
```

| Сущность | Таблица | Ключевые поля и ограничения |
| --- | --- | --- |
| User | app_users | name, уникальный email, role как строковый enum |
| Profile | profiles | уникальный user_id, bio, avatar_url |
| Category | categories | уникальное name |
| Course | courses | title, description, teacher_id, category_id |
| Enrollment | enrollments | уникальная пара student_id и course_id, enrolled_at |
| Tag | tags | уникальное name |
| CourseReview | course_reviews | student_id и course_id уникальны в паре, rating, comment, created_at |

Связь студентов с курсами выражена через `Enrollment`, чтобы хранить дату записи. У меток нет дополнительных атрибутов связи, поэтому для них использована `@ManyToMany` с таблицей `course_tag(course_id, tag_id)`. При удалении курса сами теги сохраняются.

## Занятия и домашние работы

```mermaid
erDiagram
    Course ||--o{ CourseModule : contains
    CourseModule ||--o{ Lesson : schedules
    Lesson ||--o{ Material : provides
    Lesson ||--o{ Assignment : assigns
    Assignment ||--o{ Submission : receives
    User ||--o{ Submission : sends
```

| Сущность | Таблица | Ключевые поля и ограничения |
| --- | --- | --- |
| CourseModule | course_modules | course_id, title, order_index уникален в курсе |
| Lesson | lessons | module_id, title, content, starts_at |
| Material | materials | lesson_id, title, url |
| Assignment | assignments | lesson_id, title, description, due_date, max_score |
| Submission | submissions | уникальная пара assignment_id и student_id, submitted_at, content, score, feedback |

Состояние «На проверке» определяется отсутствием оценки. Ноль является выставленной оценкой. Ограничения базы дополняют проверки сервиса, в том числе при одновременных запросах на запись или сдачу.

## Проверка знаний

```mermaid
erDiagram
    CourseModule ||--o| Quiz : assesses
    Quiz ||--|{ Question : contains
    Question ||--|{ AnswerOption : offers
    Quiz ||--o{ QuizSubmission : records
    User ||--o{ QuizSubmission : attempts
```

| Сущность | Таблица | Ключевые поля и ограничения |
| --- | --- | --- |
| Quiz | quizzes | уникальный module_id, title |
| Question | questions | quiz_id, text |
| AnswerOption | answer_options | question_id, text, correct |
| QuizSubmission | quiz_submissions | student_id, quiz_id, score, total, taken_at |

Тест хранится целиком с вопросами и вариантами. При замене состава теста прежние вопросы удаляются с помощью `orphanRemoval`. Если есть попытки, сервис запрещает изменение, а внешний ключ защищает тест от удаления.

## Каскады и сохранность истории

- У курса каскадно сохраняются и удаляются модули, у модуля — уроки, у урока — материалы и задания. У теста каскад действует на вопросы и варианты.
- Студенты, преподаватели и справочники живут отдельно. Для удаления профиля достаточно удалить только профиль. Пользователя с профилем сначала нужно освободить от этой связи.
- Курс с записями, отзывами или тестами и задание с решениями защищены внешними ключами. При конфликте транзакция откатывается целиком, API возвращает 409. Тест без результатов перед удалением модуля можно удалить явно.
- Отписка удаляет только `Enrollment`. Оценки, решения, отзывы и результаты тестов остаются в истории. Повторная запись не открывает вторую сдачу уже выполненного задания.

## Где заканчивается сессия Hibernate

У всех коллекций явно указан `FetchType.LAZY`. Параметр `spring.jpa.open-in-view=false` отключает доступ к сессии из веб-слоя после завершения сервисной транзакции. При обычном `findById` обращение к неинициализированной коллекции модулей вне сессии вызывает `LazyInitializationException`.

`CourseRepository.findDetailedById` загружает модули, категорию и преподавателя через `@EntityGraph`. В `CourseModuleService.outline` открыта транзакция чтения. Сервис запрашивает тесты курса одним запросом, обходит уроки и собирает DTO, которые можно сериализовать после закрытия сессии. Для подгрузки нескольких коллекций включена пакетная загрузка Hibernate по 32 объекта. Тест `lazyCollectionAndEntityGraph` показывает поведение обоих способов получения курса.
