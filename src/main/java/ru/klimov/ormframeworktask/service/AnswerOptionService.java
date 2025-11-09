package ru.klimov.ormframeworktask.service;

import jakarta.validation.Valid;
import ru.klimov.ormframeworktask.dto.AnswerOptionDto;
import ru.klimov.ormframeworktask.payload.AnswerOptionPayload;

import java.util.List;

public interface AnswerOptionService {
    List<AnswerOptionDto> getAll();

    AnswerOptionDto create(@Valid AnswerOptionPayload payload);

    AnswerOptionDto getById(String id);

    AnswerOptionDto update(String id, @Valid AnswerOptionPayload payload);

    void delete(String id);
}
