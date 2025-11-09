package ru.klimov.ormframeworktask.service;

import jakarta.validation.Valid;
import ru.klimov.ormframeworktask.dto.EnrollmentDto;
import ru.klimov.ormframeworktask.payload.EnrollmentPayload;

import java.util.List;

public interface EnrollmentService {

    List<EnrollmentDto> getAllEnrollment();

    EnrollmentDto createEnrollment(@Valid EnrollmentPayload payload);

    EnrollmentDto getEnrollment(@Valid EnrollmentPayload payload);

    void deleteEnrollment(@Valid EnrollmentPayload payload);
}
