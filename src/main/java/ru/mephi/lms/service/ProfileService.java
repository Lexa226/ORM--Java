package ru.mephi.lms.service;

import static ru.mephi.lms.service.Access.require;

import org.springframework.stereotype.Service;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.dto.Views.*;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Service
public class ProfileService extends CrudService<Profile, Details, Bio> {
  private final UserRepository users;

  public ProfileService(ProfileRepository repo, UserRepository users) {
    super(repo, Profile::new, "Профиль");
    this.users = users;
  }

  @Override
  protected void apply(Profile e, Details data) {
    fixedParent(e, e.getUser(), data.userId());
    e.setUser(require(users, data.userId(), "Пользователь"));
    e.setBio(data.bio());
    e.setAvatarUrl(data.avatarUrl());
  }

  @Override
  protected Bio view(Profile e) {
    return Mapping.bio(e);
  }
}
