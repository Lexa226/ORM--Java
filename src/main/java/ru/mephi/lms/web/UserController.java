package ru.mephi.lms.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.lms.dto.Requests.Account;
import ru.mephi.lms.dto.Views.Person;
import ru.mephi.lms.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController extends CrudController<Account, Person> {
  public UserController(UserService service) {
    super(service);
  }
}
