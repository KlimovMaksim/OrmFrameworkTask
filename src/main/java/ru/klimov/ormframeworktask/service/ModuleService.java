package ru.klimov.ormframeworktask.service;

import jakarta.validation.Valid;
import ru.klimov.ormframeworktask.dto.ModuleDto;
import ru.klimov.ormframeworktask.payload.ModulePayload;

import java.util.List;

public interface ModuleService {

    List<ModuleDto> getAllModules();

    ModuleDto createModule(@Valid ModulePayload modulePayload);

    ModuleDto getModuleById(String id);

    ModuleDto updateModule(String id, @Valid ModulePayload modulePayload);

    void deleteModule(String id);
}
