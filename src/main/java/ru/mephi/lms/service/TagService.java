package ru.mephi.lms.service;

import org.springframework.stereotype.Service;
import ru.mephi.lms.dto.Requests.*;
import ru.mephi.lms.dto.Views.*;
import ru.mephi.lms.model.*;
import ru.mephi.lms.repo.*;

@Service
public class TagService extends CrudService<Tag, Name, Label> {

  public TagService(TagRepository repo) {
    super(repo, Tag::new, "Тег");
  }

  @Override
  protected void apply(Tag e, Name data) {
    e.setName(data.name().strip());
  }

  @Override
  protected Label view(Tag e) {
    return Mapping.tag(e);
  }
}
