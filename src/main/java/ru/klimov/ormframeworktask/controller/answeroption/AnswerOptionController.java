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

@RestController
@RequestMapping("/api/answer-options/{id}")
@RequiredArgsConstructor
public class AnswerOptionController {

    private final AnswerOptionService service;

    @GetMapping
    public ResponseEntity<AnswerOptionDto> getById(@PathVariable("id") String id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping
    public ResponseEntity<AnswerOptionDto> update(@PathVariable("id") String id,
                                                  @RequestBody @Valid AnswerOptionPayload payload,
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
