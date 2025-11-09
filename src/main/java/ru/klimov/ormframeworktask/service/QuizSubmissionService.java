package ru.klimov.ormframeworktask.service;


import jakarta.validation.Valid;
import ru.klimov.ormframeworktask.dto.QuizSubmissionDto;
import ru.klimov.ormframeworktask.payload.QuizSubmissionPayload;

import java.util.List;

public interface QuizSubmissionService {
    List<QuizSubmissionDto> getAll();

    QuizSubmissionDto create(@Valid QuizSubmissionPayload payload);

    QuizSubmissionDto getById(String id);

    QuizSubmissionDto update(String id, @Valid QuizSubmissionPayload payload);

    void delete(String id);
}
