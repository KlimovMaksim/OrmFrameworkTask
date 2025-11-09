package ru.klimov.ormframeworktask.service;

import jakarta.validation.Valid;
import ru.klimov.ormframeworktask.dto.QuizDto;
import ru.klimov.ormframeworktask.payload.QuizPayload;

import java.util.List;

public interface QuizService {

    List<QuizDto> getAll();

    QuizDto create(@Valid QuizPayload payload);

    QuizDto getById(String id);

    QuizDto update(String id, @Valid QuizPayload payload);

    void delete(String id);
}
