package ru.klimov.ormframeworktask.controller.courses;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.klimov.ormframeworktask.dto.CourseDto;
import ru.klimov.ormframeworktask.service.CourseService;

@RestController
@RequestMapping("/api/courses/{id}")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    public ResponseEntity<CourseDto> getCourseById(@PathVariable("id") String id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    @PutMapping
    public ResponseEntity<CourseDto> updateCourse(@PathVariable("id") String id,
                                                  @RequestBody @Valid CourseDto courseDto,
                                                  BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(courseService.updateCourse(id, courseDto));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteCourse(@PathVariable("id") String id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
}
