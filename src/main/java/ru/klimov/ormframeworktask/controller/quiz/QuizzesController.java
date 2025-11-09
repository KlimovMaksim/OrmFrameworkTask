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

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizzesController {

    private final QuizService service;

    @GetMapping
    public ResponseEntity<List<QuizDto>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PostMapping
    public ResponseEntity<QuizDto> create(@RequestBody @Valid QuizPayload payload,
                                          BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(service.create(payload));
    }
}
