package ru.klimov.ormframeworktask.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import ru.klimov.ormframeworktask.dto.UserDto;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.payload.UserPayload;

import java.util.List;
import java.util.UUID;

public interface UserService {

    User findById(UUID teacherId);

    List<UserDto> getAllUsers();

    UserDto createUser(@Valid UserPayload payload);

    UserDto findUserById(UUID id);

    UserDto updateUser(String id, @Valid UserPayload payload);

    void deleteUser(String id);
}
