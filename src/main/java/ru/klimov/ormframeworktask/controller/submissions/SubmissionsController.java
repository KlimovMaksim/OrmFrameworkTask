package ru.klimov.ormframeworktask.controller.submissions;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.klimov.ormframeworktask.dto.SubmissionDto;
import ru.klimov.ormframeworktask.payload.SubmissionPayload;
import ru.klimov.ormframeworktask.service.SubmissionService;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionsController {

    private final SubmissionService submissionService;

    @GetMapping
    public ResponseEntity<List<SubmissionDto>> getAll() {
        return ResponseEntity.ok(submissionService.getAll());
    }

    @PostMapping
    public ResponseEntity<SubmissionDto> create(@RequestBody @Valid SubmissionPayload payload,
                                                BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(submissionService.create(payload));
    }
}
