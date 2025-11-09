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

@RestController
@RequestMapping("/api/course-reviews/{id}")
@RequiredArgsConstructor
public class CourseReviewController {

    private final CourseReviewService service;

    @GetMapping
    public ResponseEntity<CourseReviewDto> getById(@PathVariable("id") String id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping
    public ResponseEntity<CourseReviewDto> update(@PathVariable("id") String id,
                                                  @RequestBody @Valid CourseReviewPayload payload,
                                                  BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(service.update(id, payload));
    }

    @DeleteMapping
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
