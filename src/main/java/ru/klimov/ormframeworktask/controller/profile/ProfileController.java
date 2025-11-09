package ru.klimov.ormframeworktask.controller.profile;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.klimov.ormframeworktask.dto.ProfileDto;
import ru.klimov.ormframeworktask.payload.ProfilePayload;
import ru.klimov.ormframeworktask.service.ProfileService;

@RestController
@RequestMapping("/api/profiles/{id}")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService service;

    @GetMapping
    public ResponseEntity<ProfileDto> getById(@PathVariable("id") String id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping
    public ResponseEntity<ProfileDto> update(@PathVariable("id") String id,
                                             @RequestBody @Valid ProfilePayload payload,
                                             BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(service.update(id, payload));
    }

    @DeleteMapping
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
