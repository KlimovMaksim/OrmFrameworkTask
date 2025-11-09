package ru.klimov.ormframeworktask.controller.enrollment;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.klimov.ormframeworktask.dto.EnrollmentDto;
import ru.klimov.ormframeworktask.payload.EnrollmentPayload;
import ru.klimov.ormframeworktask.service.EnrollmentService;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentsController {

    private final EnrollmentService enrollmentService;

    @GetMapping
    public ResponseEntity<List<EnrollmentDto>> getAllEnrollment() {
        return ResponseEntity.ok(enrollmentService.getAllEnrollment());
    }

    @PostMapping
    public ResponseEntity<EnrollmentDto> createEnrollment(@RequestBody @Valid EnrollmentPayload payload,
                                                          BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(enrollmentService.createEnrollment(payload));
    }
}
