package ru.klimov.ormframeworktask.service;

import jakarta.validation.Valid;
import ru.klimov.ormframeworktask.dto.ProfileDto;
import ru.klimov.ormframeworktask.payload.ProfilePayload;

import java.util.List;

public interface ProfileService {
    List<ProfileDto> getAll();

    ProfileDto create(@Valid ProfilePayload payload);

    ProfileDto getById(String id);

    ProfileDto update(String id, @Valid ProfilePayload payload);

    void delete(String id);
}
