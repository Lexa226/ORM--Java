package ru.mephi.lms.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.Question;

public interface QuestionRepository extends JpaRepository<Question, Long> {}
