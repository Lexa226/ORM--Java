package ru.mephi.lms.web;

import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import ru.mephi.lms.service.Problem;

@RestControllerAdvice
public class ApiErrors {
  @ExceptionHandler(Problem.class)
  ResponseEntity<Map<String, String>> domain(Problem problem) {
    return ResponseEntity.status(problem.getStatus()).body(Map.of("message", problem.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  Map<String, String> validation(MethodArgumentNotValidException ex) {
    return Map.of(
        "message",
        ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + " — " + error.getDefaultMessage())
            .collect(Collectors.joining(", ")));
  }

  @ExceptionHandler({
    HttpMessageNotReadableException.class,
    MethodArgumentTypeMismatchException.class,
    MissingServletRequestParameterException.class
  })
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  Map<String, String> malformed() {
    return Map.of("message", "Проверьте параметры, имена полей и типы значений JSON");
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  Map<String, String> integrity() {
    return Map.of("message", "Запись уже существует или на неё ссылаются другие данные");
  }
}
