package ru.mephi.lms.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mephi.lms.model.User;

public interface UserRepository extends JpaRepository<User, Long> {}
