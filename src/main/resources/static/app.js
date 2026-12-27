"use strict";

const $ = (selector) => document.querySelector(selector);
const view = $("#view"),
  dialog = $("dialog"),
  catalog = $("#catalog"),
  user = $("#user");
const state = { tab: "plan" };
const paths = {
  lesson: "M12 6C8 3 4 4 2 5v14c3-1 6-1 10 1 4-2 7-2 10-1V5c-2-1-6-2-10 1v14",
  quiz: "M5 3h14v18H5z M9 9l2 2 4-4M9 16h6",
  task: "M7 3h10v4H7z M7 5H4v16h16V5h-3M8 12h8m-8 4h5",
};
const icons = (type) =>
  '<span class="icon"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round" stroke-linecap="round" aria-hidden="true"><path d="' +
  paths[type] +
  '"/></svg></span>';
const escapeText = (text) =>
  String(text)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
const date = (value) =>
  new Date(value).toLocaleString("ru-RU", {
    day: "numeric",
    month: "short",
    hour: "2-digit",
    minute: "2-digit",
    timeZone: "Europe/Moscow",
  });
const solution = (task) =>
  state.work.find((item) => item.assignmentId === task.id);
let timer;

async function api(path, method = "GET", body) {
  const response = await fetch("/api/" + path, {
    method,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  if (response.status === 204) return;
  const data = await response.json();
  if (!response.ok)
    throw new Error(data.message || "Ошибка сервера " + response.status);
  return data;
}

function notify(message) {
  clearTimeout(timer);
  $("#notice").textContent = message;
  $("#notice").hidden = false;
  timer = setTimeout(() => ($("#notice").hidden = true), 4000);
}

function showError(error) {
  if (dialog.open) $(".error").textContent = error.message;
  else notify(error.message);
}

function row(type, id, title, caption) {
  return `<button class="row ${type}" data-kind="${type}" data-id="${id}">
    ${icons(type)}<div><b>${escapeText(title)}</b><small>${escapeText(caption)}</small></div>
    <span class="arrow" aria-hidden="true">›</span></button>`;
}

function taskRow(task) {
  const answer = solution(task);
  const caption = answer
    ? answer.score === null
      ? "На проверке"
      : answer.score + " из " + task.maxScore + " баллов"
    : "До " + date(task.dueDate);
  return row("task", task.id, task.title, caption);
}

function plan() {
  const cards = state.modules
    .map(
      (m) => `
    <section class="card">
      <div class="eyebrow">Модуль ${String(m.orderIndex).padStart(2, "0")}</div>
      <h3>${escapeText(m.title)}</h3>
      ${m.lessons.map((l) => row("lesson", l.id, l.title, date(l.startsAt) + " МСК")).join("")}
      ${m.quizId ? row("quiz", m.quizId, state.quizzes.get(m.quizId).title, "Тест по модулю") : ""}
    </section>`,
    )
    .join("");
  return (
    "<h2>Программа курса</h2>" +
    (cards || '<p class="card">Занятия пока не добавлены.</p>')
  );
}

function scores() {
  const records = state.results
    .filter((r) => state.quizzes.has(r.quizId))
    .sort((a, b) => b.id - a.id)
    .map((r) =>
      row(
        "quiz",
        r.quizId,
        state.quizzes.get(r.quizId).title,
        date(r.takenAt) + " · Верно " + r.score + " из " + r.total,
      ),
    );
  const graded = state.tasks.filter(solution).map(taskRow);
  return (
    '<h2>Результаты</h2><section class="card">' +
    ([...graded, ...records].join("") ||
      "Здесь появятся отправленные работы и результаты тестов.") +
    "</section>"
  );
}

function render() {
  document
    .querySelectorAll("nav button")
    .forEach((button) =>
      button.setAttribute(
        "aria-current",
        String(state.tab === button.dataset.tab),
      ),
    );
  const c = state.course;
  const content =
    state.tab === "plan"
      ? plan()
      : state.tab === "scores"
        ? scores()
        : '<h2>Все задания</h2><section class="card">' +
          (state.tasks.map(taskRow).join("") || "Заданий пока нет.") +
          "</section>";
  const pending = state.tasks.filter((t) => !solution(t));
  const next = state.lessons
    .filter((l) => Date.parse(l.startsAt) > Date.now())
    .sort((a, b) => Date.parse(a.startsAt) - Date.parse(b.startsAt))[0];
  const sidebar =
    state.tab === "plan"
      ? `<section class="card">
    <h2>Задания</h2>${pending.map(taskRow).join("") || "Нет несданных работ"}
    <button class="secondary" data-tab="tasks">Все задания</button></section>`
      : next
        ? `<section class="card"><h3>Ближайшее занятие</h3>${row("lesson", next.id, next.title, date(next.startsAt) + " МСК")}</section>`
        : "";
  view.innerHTML = `
    <section class="hero"><div>
      <div class="eyebrow">${escapeText(c.category.name)}</div>
      <h1>${escapeText(c.title)}</h1><p>${escapeText(c.description)}</p>
      <div class="meta"><span>${escapeText(c.teacher.name)}</span><span>Модулей · ${state.modules.length}</span><span>Уроков · ${state.lessons.length}</span></div>
    </div></section>
    <div class="grid"><div>${content}</div><aside>
      ${state.member ? sidebar : ""}
      <section class="card">
        <h3>${state.member ? "Вы записаны на курс" : "Запись на курс"}</h3>
        <small>${state.member ? "Дата и время указаны по Москве." : "Запишитесь, чтобы сдавать задания и проходить тесты."}</small>
        <button id="enroll" class="${state.member ? "secondary" : "primary"}">${state.member ? "Отписаться" : "Записаться"}</button>
      </section>
    </aside></div>`;
}

let version = 0;
async function load() {
  const current = ++version,
    id = Number(user.value);
  const [outline, enrolled, work, results] = await Promise.all([
    api("courses/" + catalog.value + "/outline"),
    api("users/" + id + "/courses"),
    api("users/" + id + "/submissions"),
    api("users/" + id + "/results"),
  ]);
  const quizzes = await Promise.all(
    outline.modules
      .filter((m) => m.quizId)
      .map((m) => api("quizzes/" + m.quizId)),
  );
  if (current !== version) return;
  const lessons = outline.modules.flatMap((m) => m.lessons);
  const tasks = lessons
    .flatMap((l) => l.assignments)
    .sort((a, b) => Date.parse(a.dueDate) - Date.parse(b.dueDate));
  Object.assign(state, outline, {
    work,
    results,
    lessons,
    tasks,
    id,
    quizzes: new Map(quizzes.map((q) => [q.id, q])),
    member: enrolled.some((c) => c.id === outline.course.id),
  });
  $("#avatar").textContent = user.selectedOptions[0].textContent
    .split(" ")
    .slice(0, 2)
    .map((s) => s[0])
    .join("");
  render();
}

function open(title, html) {
  $("article").innerHTML =
    '<h2 id="heading">' +
    escapeText(title) +
    "</h2>" +
    html +
    '<p class="error" role="alert"></p>';
  if (!dialog.open) dialog.showModal();
}

function showLesson(id) {
  const lesson = state.lessons.find((l) => l.id === id);
  open(
    lesson.title,
    `<small>${date(lesson.startsAt)} МСК</small><p>${escapeText(lesson.content)}</p>
    ${lesson.materials.map((m) => `<p><a href="${escapeText(m.url)}" target="_blank" rel="noopener noreferrer">${escapeText(m.title)} ↗</a></p>`).join("")}
    ${lesson.assignments.map(taskRow).join("")}`,
  );
}

function showTask(id) {
  const task = state.tasks.find((t) => t.id === id);
  const saved = solution(task);
  let body = `<small>До ${date(task.dueDate)} МСК · Максимум ${task.maxScore} баллов</small><p>${escapeText(task.description)}</p>`;
  if (saved)
    body += `<b>Ваше решение</b><p>${escapeText(saved.content)}</p>
    <b>${saved.score === null ? "На проверке" : "Оценка · " + saved.score + " из " + task.maxScore}</b>
    <p>${escapeText(saved.feedback || "")}</p>`;
  else if (!state.member) body += "Сначала запишитесь на курс.";
  else if (Date.now() >= Date.parse(task.dueDate)) body += "Срок сдачи истёк.";
  else
    body += `<form data-task="${id}"><small>Отправить решение можно один раз.</small>
    <textarea name="content" aria-label="Ваше решение" placeholder="Ваше решение" required maxlength="50000"></textarea>
    <button class="primary">Отправить решение</button></form>`;
  open(task.title, body);
}

function showQuiz(id) {
  const quiz = state.quizzes.get(id);
  open(
    quiz.title,
    state.member
      ? `<form data-quiz="${id}">
    ${quiz.questions
      .map(
        (q) => `<fieldset><legend>${escapeText(q.text)}</legend>
      ${q.options.map((o) => `<label><input type="radio" name="${q.id}" value="${o.id}" required> ${escapeText(o.text)}</label>`).join("")}
    </fieldset>`,
      )
      .join("")}<button class="primary">Завершить тест</button></form>`
      : "<p>Сначала запишитесь на курс.</p>",
  );
}

document.addEventListener("click", async (event) => {
  const button = event.target.closest("button");
  if (!button) return;
  try {
    if (button.id === "close") dialog.close();
    if (button.dataset.tab && state.course) {
      state.tab = button.dataset.tab;
      render();
    }
    if (button.id === "enroll") {
      button.disabled = true;
      await api(
        "courses/" + state.course.id + "/enroll?user=" + state.id,
        state.member ? "DELETE" : "POST",
      );
      await load();
    }
    const { kind, id } = button.dataset;
    if (kind)
      ({ lesson: showLesson, task: showTask, quiz: showQuiz })[kind](
        Number(id),
      );
  } catch (error) {
    button.disabled = false;
    showError(error);
  }
});

dialog.addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.target,
    data = new FormData(form),
    studentId = state.id;
  const { task, quiz } = form.dataset;
  const submit = form.querySelector("button");
  submit.disabled = true;
  try {
    if (task) {
      await api("assignments/" + task + "/submit", "POST", {
        studentId,
        content: data.get("content"),
      });
      dialog.close();
      notify("Решение отправлено на проверку");
    } else {
      const answers = Object.fromEntries(
        [...data].map(([key, value]) => [key, Number(value)]),
      );
      const result = await api("quizzes/" + quiz + "/attempts", "POST", {
        studentId,
        answers,
      });
      open(
        "Тест завершён",
        `<p>Правильных ответов · ${result.score} из ${result.total}</p>`,
      );
    }
    await load();
  } catch (error) {
    submit.disabled = false;
    showError(error);
  }
});

async function init() {
  const [courses, users] = await Promise.all([api("courses"), api("users")]);
  for (const c of courses) catalog.add(new Option(c.title, c.id));
  for (const u of users.filter((u) => u.role === "STUDENT"))
    user.add(new Option(u.name, u.id));
  catalog.hidden = courses.length < 2;
  if (!catalog.value || !user.value) {
    view.textContent =
      "Добавьте курс и студента через API или включите демо-данные при первом запуске.";
    return;
  }
  user.onchange = catalog.onchange = () => load().catch(showError);
  await load();
}
init().catch((error) => {
  view.textContent = error.message;
});
