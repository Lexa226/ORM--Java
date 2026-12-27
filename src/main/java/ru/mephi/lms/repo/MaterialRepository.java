package ru.mephi.lms.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.Material;

public interface MaterialRepository extends JpaRepository<Material, Long> {}
