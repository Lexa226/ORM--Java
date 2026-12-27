package ru.mephi.lms.model;

import jakarta.persistence.*;
import java.util.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "course_modules",
    uniqueConstraints = @UniqueConstraint(columnNames = {"course_id", "order_index"}))
@Getter
@Setter
public class CourseModule extends BaseEntity {
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "course_id", nullable = false)
  private Course course;

  @Column(nullable = false, length = 180)
  private String title;

  @Column(nullable = false)
  private Integer orderIndex;

  @OneToMany(
      mappedBy = "module",
      fetch = FetchType.LAZY,
      cascade = CascadeType.ALL,
      orphanRemoval = true)
  @OrderBy("startsAt ASC")
  private List<Lesson> lessons = new ArrayList<>();
}
