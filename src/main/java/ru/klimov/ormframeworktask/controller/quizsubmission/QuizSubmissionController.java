package ru.klimov.ormframeworktask.controller.quizsubmission;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.klimov.ormframeworktask.dto.QuizSubmissionDto;
import ru.klimov.ormframeworktask.payload.QuizSubmissionPayload;
import ru.klimov.ormframeworktask.service.QuizSubmissionService;

@RestController
@RequestMapping("/api/quiz-submissions/{id}")
@RequiredArgsConstructor
public class QuizSubmissionController {

    private final QuizSubmissionService service;

    @GetMapping
    public ResponseEntity<QuizSubmissionDto> getById(@PathVariable("id") String id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping
    public ResponseEntity<QuizSubmissionDto> update(@PathVariable("id") String id,
                                                    @RequestBody @Valid QuizSubmissionPayload payload,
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
