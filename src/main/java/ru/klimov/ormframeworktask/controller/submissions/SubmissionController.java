package ru.klimov.ormframeworktask.controller.submissions;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.klimov.ormframeworktask.dto.SubmissionDto;
import ru.klimov.ormframeworktask.payload.GradePayload;
import ru.klimov.ormframeworktask.payload.SubmissionPayload;
import ru.klimov.ormframeworktask.service.SubmissionService;

@RestController
@RequestMapping("/api/submissions/{id}")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @GetMapping
    public ResponseEntity<SubmissionDto> getById(@PathVariable("id") String id) {
        return ResponseEntity.ok(submissionService.getById(id));
    }

    @PutMapping
    public ResponseEntity<SubmissionDto> update(@PathVariable("id") String id,
                                                @RequestBody @Valid SubmissionPayload payload,
                                                BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(submissionService.update(id, payload));
    }

    @DeleteMapping
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        submissionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/grade")
    public ResponseEntity<SubmissionDto> grade(@PathVariable("id") String id,
                                               @RequestBody @Valid GradePayload payload,
                                               BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(submissionService.grade(id, payload));
    }
}
