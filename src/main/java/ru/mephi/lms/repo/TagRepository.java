package ru.mephi.lms.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.Tag;

public interface TagRepository extends JpaRepository<Tag, Long> {}
