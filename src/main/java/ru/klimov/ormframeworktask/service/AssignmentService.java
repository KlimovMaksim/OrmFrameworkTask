package ru.klimov.ormframeworktask.service;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import ru.klimov.ormframeworktask.dto.AssignmentDto;
import ru.klimov.ormframeworktask.payload.AssignmentPayload;

import java.util.List;

public interface AssignmentService {

    List<AssignmentDto> getAll();

    AssignmentDto create(@Valid AssignmentPayload payload);

    AssignmentDto getById(String id);

    AssignmentDto update(String id, @Valid AssignmentPayload assignmentPayload);

    void delete(String id);
}
