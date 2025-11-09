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

@RestController
@RequestMapping("/api/tags/{id}")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping
    public ResponseEntity<TagDto> getModuleById(@PathVariable("id") String id) {
        return ResponseEntity.ok(tagService.getById(id));
    }

    @PutMapping
    public ResponseEntity<TagDto> updateModule(@PathVariable("id") String id,
                                               @RequestBody @Valid TagPayload modulePayload,
                                               BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(tagService.update(id, modulePayload));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteModule(@PathVariable("id") String id) {
        tagService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
