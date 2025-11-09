package ru.klimov.ormframeworktask.controller.tags;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.klimov.ormframeworktask.dto.TagDto;
import ru.klimov.ormframeworktask.payload.TagPayload;
import ru.klimov.ormframeworktask.service.TagService;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagsController {

    private final TagService service;

    @GetMapping
    public ResponseEntity<List<TagDto>> getAllModules() {
        return ResponseEntity.ok(service.getAll());
    }

    @PostMapping
    public ResponseEntity<TagDto> createModule(@RequestBody @Valid TagPayload modulePayload,
                                               BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(service.create(modulePayload));
    }
}