package ru.mephi.lms.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.AnswerOption;

public interface AnswerOptionRepository extends JpaRepository<AnswerOption, Long> {}
