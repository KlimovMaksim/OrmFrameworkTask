package ru.klimov.ormframeworktask.service;

import jakarta.validation.Valid;
import ru.klimov.ormframeworktask.dto.TagDto;
import ru.klimov.ormframeworktask.enitty.Tag;
import ru.klimov.ormframeworktask.payload.TagPayload;

import java.util.List;
import java.util.UUID;

public interface TagService {

    Tag findById(UUID id);

    TagDto getById(String id);

    TagDto update(String id, @Valid TagPayload modulePayload);

    void delete(String id);

    List<TagDto> getAll();

    TagDto create(@Valid TagPayload modulePayload);
}
