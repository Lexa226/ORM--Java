package ru.mephi.lms.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "categories")
@Getter
@Setter
public class Category extends BaseEntity {
  @Column(nullable = false, length = 100, unique = true)
  private String name;
}
