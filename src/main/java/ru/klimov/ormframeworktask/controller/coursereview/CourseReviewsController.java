package ru.klimov.ormframeworktask.controller.coursereview;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.klimov.ormframeworktask.dto.CourseReviewDto;
import ru.klimov.ormframeworktask.payload.CourseReviewPayload;
import ru.klimov.ormframeworktask.service.CourseReviewService;

import java.util.List;

@RestController
@RequestMapping("/api/course-reviews")
@RequiredArgsConstructor
public class CourseReviewsController {

    private final CourseReviewService service;

    @GetMapping
    public ResponseEntity<List<CourseReviewDto>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PostMapping
    public ResponseEntity<CourseReviewDto> create(@RequestBody @Valid CourseReviewPayload payload,
                                                  BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(service.create(payload));
    }
}
