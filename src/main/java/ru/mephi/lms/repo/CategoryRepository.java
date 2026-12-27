package ru.mephi.lms.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {}
