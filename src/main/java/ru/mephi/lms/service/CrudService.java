package ru.mephi.lms.service;

import java.util.List;
import java.util.function.Supplier;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.lms.model.BaseEntity;

@Transactional
public abstract class CrudService<E extends BaseEntity, I, O> {
  private final JpaRepository<E, Long> repository;
  private final Supplier<E> factory;
  private final String label;

  protected CrudService(JpaRepository<E, Long> repository, Supplier<E> factory, String label) {
    this.repository = repository;
    this.factory = factory;
    this.label = label;
  }

  protected abstract void apply(E entity, I input);

  protected abstract O view(E entity);

  @Transactional(readOnly = true)
  public List<O> list() {
    return repository.findAll(Sort.by("id")).stream().map(this::view).toList();
  }

  @Transactional(readOnly = true)
  public O get(Long id) {
    return view(Access.require(repository, id, label));
  }

  public O create(I input) {
    E entity = factory.get();
    apply(entity, input);
    return view(repository.saveAndFlush(entity));
  }

  public O update(Long id, I input) {
    E entity = Access.require(repository, id, label);
    apply(entity, input);
    repository.flush();
    return view(entity);
  }

  public void delete(Long id) {
    repository.delete(Access.require(repository, id, label));
    repository.flush();
  }

  protected static void fixedParent(BaseEntity entity, BaseEntity parent, Long newParentId) {
    if (entity.getId() != null && !parent.getId().equals(newParentId)) {
      throw Problem.conflict("Нельзя переместить существующую запись к другому родителю");
    }
  }
}
