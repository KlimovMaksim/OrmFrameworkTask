package ru.klimov.ormframeworktask.controller.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.klimov.ormframeworktask.dto.UserDto;
import ru.klimov.ormframeworktask.payload.UserPayload;
import ru.klimov.ormframeworktask.service.UserService;

import java.util.UUID;

@RestController
@RequestMapping("/api/users/{id}")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<UserDto> getUserById(@PathVariable("id") String id) {
        return ResponseEntity.ok(userService.findUserById(UUID.fromString(id)));
    }

    @PutMapping
    public ResponseEntity<UserDto> updateUser(@PathVariable("id") String id,
                                              @RequestBody @Valid UserPayload payload,
                                              BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(userService.updateUser(id, payload));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteUser(@PathVariable("id") String id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
