package ru.mephi.lms.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.Lesson;

public interface LessonRepository extends JpaRepository<Lesson, Long> {}
