package ru.klimov.ormframeworktask.service;

import jakarta.validation.Valid;
import ru.klimov.ormframeworktask.dto.CategoryDto;
import ru.klimov.ormframeworktask.enitty.Category;
import ru.klimov.ormframeworktask.payload.CategoryPayload;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryService {

    Category findById(UUID categoryId);

    List<CategoryDto> getAll();

    CategoryDto create(@Valid CategoryPayload payload);

    CategoryDto getById(String id);

    CategoryDto update(String id, @Valid CategoryPayload payload);

    void delete(String id);
}
