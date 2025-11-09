package ru.klimov.ormframeworktask.service;

import jakarta.validation.Valid;
import ru.klimov.ormframeworktask.dto.QuestionDto;
import ru.klimov.ormframeworktask.payload.QuestionPayload;

import java.util.List;

public interface QuestionService {
    List<QuestionDto> getAll();

    QuestionDto create(@Valid QuestionPayload payload);

    QuestionDto getById(String id);

    QuestionDto update(String id, @Valid QuestionPayload payload);

    void delete(String id);
}
