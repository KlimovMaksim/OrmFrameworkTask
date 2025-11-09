package ru.klimov.ormframeworktask.controller.lessons;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.klimov.ormframeworktask.dto.LessonDto;
import ru.klimov.ormframeworktask.payload.LessonPayload;
import ru.klimov.ormframeworktask.service.LessonService;

@RestController
@RequestMapping("/api/lessons/{id}")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;

    @GetMapping
    public ResponseEntity<LessonDto> getLessonById(@PathVariable("id") String id) {
        return ResponseEntity.ok(lessonService.getById(id));
    }

    @PutMapping
    public ResponseEntity<LessonDto> updateLesson(@PathVariable("id") String id,
                                                  @RequestBody @Valid LessonPayload payload,
                                                  BindingResult bindingResult) {
        return ResponseEntity.ok(lessonService.updateLesson(id, payload));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteLesson(@PathVariable("id") String id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }
}
