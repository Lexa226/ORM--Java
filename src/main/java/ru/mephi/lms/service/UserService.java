package ru.mephi.lms.service;

import org.springframework.stereotype.Service;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.dto.Views.*;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Service
public class UserService extends CrudService<User, Account, Person> {

  public UserService(UserRepository repo) {
    super(repo, User::new, "Пользователь");
  }

  @Override
  protected void apply(User e, Account data) {
    if (e.getId() != null && data.role() != e.getRole()) {
      throw Problem.conflict("Роль пользователя нельзя изменить");
    }
    e.setName(data.name().strip());
    e.setEmail(data.email().strip().toLowerCase(java.util.Locale.ROOT));
    e.setRole(data.role());
  }

  @Override
  protected Person view(User e) {
    return Mapping.person(e);
  }
}
