package ru.mephi.lms.web;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.mephi.lms.service.CrudService;

public abstract class CrudController<I, O> {
  private final CrudService<?, I, O> service;

  protected CrudController(CrudService<?, I, O> service) {
    this.service = service;
  }

  @GetMapping
  public List<O> list() {
    return service.list();
  }

  @GetMapping("/{id}")
  public O get(@PathVariable Long id) {
    return service.get(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public O create(@Valid @RequestBody I input) {
    return service.create(input);
  }

  @PutMapping("/{id}")
  public O update(@PathVariable Long id, @Valid @RequestBody I input) {
    return service.update(id, input);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    service.delete(id);
  }
}
