package ru.mephi.lms.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.lms.dto.Requests.Review;
import ru.mephi.lms.dto.Views.Comment;
import ru.mephi.lms.service.CourseReviewService;

@RestController
@RequestMapping("/api/reviews")
public class CourseReviewController extends CrudController<Review, Comment> {
  public CourseReviewController(CourseReviewService service) {
    super(service);
  }
}
