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

@RestController
@RequestMapping("/api/enrollment")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @GetMapping
    public ResponseEntity<EnrollmentDto> getEnrollment(@RequestBody @Valid EnrollmentPayload payload,
                                                       BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(enrollmentService.getEnrollment(payload));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteEnrollment(@RequestBody @Valid EnrollmentPayload payload,
                                                 BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        enrollmentService.deleteEnrollment(payload);
        return ResponseEntity.noContent().build();
    }
}
