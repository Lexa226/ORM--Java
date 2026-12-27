# Кампус · ORM и Hibernate

[![Проверка проекта](https://github.com/Lexa226/ORM--Java/actions/workflows/ci.yml/badge.svg)](https://github.com/Lexa226/ORM--Java/actions/workflows/ci.yml)

Итоговый проект НИЯУ МИФИ по дисциплине «ORM-фреймворки для Java». Преподаватель формирует курс, назначает занятия, выдаёт задания и оценивает решения через REST API. Студент открывает программу в браузере, записывается на курс, сдаёт работы и проходит тесты. Сервер хранит историю в PostgreSQL.

**Стек** · Java 21, Spring Boot 3.5.12, Spring Data JPA, Hibernate, PostgreSQL 16, Maven. Студенческий интерфейс использует HTML, CSS и JavaScript без отдельного сервера или сборщика.

[Запросы REST API](docs/api.md) · [Модель и связи](docs/model.md) · [Проверка проекта](docs/testing.md)

## Запуск через Docker Compose

Нужны Git, Docker с Compose v2 и доступ к сети для первой сборки. На macOS и Linux в терминале выполните

```bash
git clone https://github.com/Lexa226/ORM--Java.git
cd ORM--Java
printf 'DB_PASSWORD=%s\n' "$(openssl rand -hex 24)" > .env
docker compose up --build -d
docker compose logs -f app
```

Сгенерируйте `.env` **только при первом запуске**. Можно создать его вручную одной строкой `DB_PASSWORD=` со своим паролем после знака равенства. Файл исключён из Git и контекста сборки. При повторном запуске используйте тот же пароль для сохранённого тома PostgreSQL.

После старта откройте [Кампус](http://localhost:8080/) или [список курсов в JSON](http://localhost:8080/api/courses). Сборка запускает тесты, затем Compose поднимает PostgreSQL и приложение. Если порт занят, добавьте строку `APP_PORT=8081` в `.env`. Чтобы выйти из просмотра логов, нажмите Ctrl+C. Команда `docker compose down` останавливает сервисы, том с данными сохраняется.

## Сценарий проверки за несколько минут

При первом запуске на пустой базе `DemoData` создаёт преподавателя Анну Крылову и двух студентов, курс «ORM и Hibernate», два модуля, четыре занятия, два задания, тест и примеры результатов. Расписание отсчитывается от даты заполнения. В интерфейсе время указано по Москве.

1. Выберите Алексея Соколова в правом верхнем углу. В первом модуле откройте «От таблицы к объекту», прочитайте материал и перейдите к заданию «Сущность Book».
2. Отправьте текст решения. Откройте «Результаты» и проверьте статус «На проверке». Вторую работу по тому же заданию сервер отклоняет.
3. В «Программе» откройте «Основы JPA», выберите по одному варианту и завершите тест. Каждая попытка появляется в результатах отдельно.
4. Переключитесь на Марию Орлову. Для неё уже есть проверенная работа и результат теста. Откройте работу, чтобы увидеть комментарий преподавателя.
5. Для проверки API посмотрите список решений и выставьте оценку по [пошаговому примеру](docs/api.md#проверка-работы). Обновите страницу студента.

**Граница демо-режима.** Учетная запись выбирается без пароля. Сервисы проверяют роль переданного пользователя, преподавателя курса и факт записи студента. Аутентификации нет. Для демонстрации используйте локальную среду и вымышленные данные. Операции преподавателя и управление справочниками доступны через REST API.

## Запуск без Docker

Установите JDK 21, Maven 3.9 и PostgreSQL 16. Проверьте `java -version` и `mvn -version`. Maven загрузит зависимости из `pom.xml`, включая JDBC-драйвер, Lombok и тестовые библиотеки. В IDE включите обработку аннотаций Lombok.

Выполните от имени администратора PostgreSQL, если роль и база ещё не созданы

```bash
createuser --pwprompt campus
createdb --owner=campus campus
```

В корне проекта в Bash задайте тот же пароль и запустите приложение

```bash
export DB_USER=campus
export DB_URL=jdbc:postgresql://localhost:5432/campus
read -rs -p "Пароль PostgreSQL " DB_PASSWORD
export DB_PASSWORD
mvn clean verify
java -jar target/lms-1.0.0.jar
```

Для разработки также подходит `mvn spring-boot:run`. Локальный запуск Maven не читает `.env` автоматически.

| Переменная | Назначение | По умолчанию |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | Профиль приложения | `dev` |
| `DB_URL` | JDBC-адрес PostgreSQL | `jdbc:postgresql://localhost:5432/campus`, в Compose хост `db` |
| `DB_USER` / `DB_PASSWORD` | Роль и пароль | `campus`, пароль обязателен |
| `DDL_AUTO` | Создание и обновление таблиц Hibernate | `update` |
| `DEMO_DATA` | Начальное заполнение, когда таблица пользователей пуста | `true` |
| `PORT` / `APP_PORT` | Порт процесса Java / внешний порт Compose | `8080` |

## REST API

Общий префикс `/api`. Для ресурсов `users`, `profiles`, `categories`, `tags`, `courses`, `modules`, `lessons`, `materials`, `assignments`, `quizzes`, `reviews` доступны `GET` и `POST` коллекции, а также `GET`, `PUT` и `DELETE` по идентификатору.

| Действие | Запрос |
| --- | --- |
| Получить программу с расписанием | `GET /courses/{id}/outline` |
| Записаться или отписаться | `POST` или `DELETE /courses/{id}/enroll?user={studentId}` |
| Посмотреть группу или курсы студента | `GET /courses/{id}/students`, `GET /users/{id}/courses` |
| Сдать задание | `POST /assignments/{id}/submit` |
| Оценить решение | `PUT /submissions/{id}/grade` |
| Пройти тест | `POST /quizzes/{id}/attempts` |
| Посмотреть работы и попытки | `GET /users/{id}/submissions`, `GET /users/{id}/results` |

[Полный перечень маршрутов, JSON и ответы при ошибках](docs/api.md)

## Устройство проекта

| Путь внутри `src/main` | Ответственность |
| --- | --- |
| `java/ru/mephi/lms/model` | 16 сущностей JPA, первичные ключи, ограничения и связи |
| `java/ru/mephi/lms/repo` | 16 интерфейсов Spring Data JPA и выборки по связям |
| `java/ru/mephi/lms/service` | Транзакции, правила записи, проверка ролей, расчёт баллов, преобразование в DTO |
| `java/ru/mephi/lms/dto` | Входные модели с Bean Validation и отдельные модели ответа |
| `java/ru/mephi/lms/web` | REST-контроллеры и единая обработка ошибок |
| `java/ru/mephi/lms/DemoData.java` | Начальное заполнение через сервисы в одной транзакции |
| `resources/static` | Веб-интерфейс студента |
| `resources/application*.yml` | Настройки профиля разработки и Hibernate |

## Тестирование и автоматизация

```bash
mvn -B -ntp spotless:check verify
```

Команда проверяет оформление кода, выполняет тесты и собирает JAR. Для обычного прогона `mvn test` достаточно JDK и Maven. Тестовый профиль использует H2 в режиме PostgreSQL. Отчёты находятся в `target/surefire-reports`.

[GitHub Actions](.github/workflows/ci.yml) при push и pull request выполняет проверку Spotless, прогон на H2 и PostgreSQL, сборку контейнеров и проверку демо-курса через HTTP. Готовый JAR доступен как артефакт `campus` в успешном запуске. [Тестовые сценарии и команды для PostgreSQL](docs/testing.md).
