package ru.klimov.ormframeworktask.service;

import jakarta.validation.Valid;
import ru.klimov.ormframeworktask.dto.SubmissionDto;
import ru.klimov.ormframeworktask.payload.GradePayload;
import ru.klimov.ormframeworktask.payload.SubmissionPayload;

import java.util.List;

public interface SubmissionService {
    List<SubmissionDto> getAll();

    SubmissionDto create(@Valid SubmissionPayload payload);

    SubmissionDto getById(String id);

    SubmissionDto update(String id, @Valid SubmissionPayload payload);

    void delete(String id);

    SubmissionDto grade(String id, @Valid GradePayload payload);
}
