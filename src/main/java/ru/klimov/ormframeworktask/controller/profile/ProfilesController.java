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

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfilesController {

    private final ProfileService service;

    @GetMapping
    public ResponseEntity<List<ProfileDto>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PostMapping
    public ResponseEntity<ProfileDto> create(@RequestBody @Valid ProfilePayload payload,
                                             BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(service.create(payload));
    }
}
