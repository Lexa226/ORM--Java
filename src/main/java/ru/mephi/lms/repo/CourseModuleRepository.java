package ru.mephi.lms.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.CourseModule;

public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {}
