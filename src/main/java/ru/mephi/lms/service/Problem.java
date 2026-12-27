package ru.mephi.lms.service;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class Problem extends RuntimeException {
  private final HttpStatus status;

  public Problem(HttpStatus status, String message) {
    super(message);
    this.status = status;
  }

  public static Problem missing(String item) {
    return new Problem(HttpStatus.NOT_FOUND, item + " не найден(а)");
  }

  public static Problem invalid(String message) {
    return new Problem(HttpStatus.BAD_REQUEST, message);
  }

  public static Problem conflict(String message) {
    return new Problem(HttpStatus.CONFLICT, message);
  }

  public static Problem forbidden(String message) {
    return new Problem(HttpStatus.FORBIDDEN, message);
  }
}
