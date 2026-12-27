package ru.mephi.lms.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.lms.dto.Requests.Details;
import ru.mephi.lms.dto.Views.Bio;
import ru.mephi.lms.service.ProfileService;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController extends CrudController<Details, Bio> {
  public ProfileController(ProfileService service) {
    super(service);
  }
}
