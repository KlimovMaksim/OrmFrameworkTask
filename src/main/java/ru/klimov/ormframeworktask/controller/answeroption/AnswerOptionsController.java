package ru.klimov.ormframeworktask.controller.answeroption;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.klimov.ormframeworktask.dto.AnswerOptionDto;
import ru.klimov.ormframeworktask.payload.AnswerOptionPayload;
import ru.klimov.ormframeworktask.service.AnswerOptionService;

import java.util.List;

@RestController
@RequestMapping("/api/answer-options")
@RequiredArgsConstructor
public class AnswerOptionsController {

    private final AnswerOptionService service;

    @GetMapping
    public ResponseEntity<List<AnswerOptionDto>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PostMapping
    public ResponseEntity<AnswerOptionDto> create(@RequestBody @Valid AnswerOptionPayload payload,
                                                  BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(service.create(payload));
    }
}
