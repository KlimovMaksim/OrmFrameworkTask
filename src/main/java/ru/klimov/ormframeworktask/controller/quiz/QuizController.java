package ru.klimov.ormframeworktask.controller.quiz;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.klimov.ormframeworktask.dto.QuizDto;
import ru.klimov.ormframeworktask.payload.QuizPayload;
import ru.klimov.ormframeworktask.service.QuizService;

@RestController
@RequestMapping("/api/quizzes/{id}")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService service;

    @GetMapping
    public ResponseEntity<QuizDto> getById(@PathVariable("id") String id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping
    public ResponseEntity<QuizDto> update(@PathVariable("id") String id,
                                          @RequestBody @Valid QuizPayload payload,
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
