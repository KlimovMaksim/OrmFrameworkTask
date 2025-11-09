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

import java.util.List;

@RestController
@RequestMapping("/api/quiz-submissions")
@RequiredArgsConstructor
public class QuizSubmissionsController {

    private final QuizSubmissionService service;

    @GetMapping
    public ResponseEntity<List<QuizSubmissionDto>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PostMapping
    public ResponseEntity<QuizSubmissionDto> create(@RequestBody @Valid QuizSubmissionPayload payload,
                                                    BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(service.create(payload));
    }
}
