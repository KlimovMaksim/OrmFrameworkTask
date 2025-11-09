package ru.klimov.ormframeworktask.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.klimov.ormframeworktask.dto.UserDto;
import ru.klimov.ormframeworktask.enitty.*;
import ru.klimov.ormframeworktask.enitty.enums.Role;
import ru.klimov.ormframeworktask.mapper.UserMapper;
import ru.klimov.ormframeworktask.payload.UserPayload;
import ru.klimov.ormframeworktask.repository.*;
import ru.klimov.ormframeworktask.service.UserService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final ProfileRepository profileRepository;

    @Override
    public User findById(UUID teacherId) {
        return userRepository.findById(teacherId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + teacherId));
    }

    @Override
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .toList();
    }

    @Override
    public UserDto createUser(UserPayload payload) {

        Profile profile = null;
        if (payload.getProfileId() != null) {
            profile = profileRepository.findById(payload.getProfileId())
                    .orElseThrow(() -> new IllegalArgumentException("Profile not found with id: " + payload.getProfileId()));
        }

        User user = userMapper.toEntity(payload, profile);
        User savedUser = userRepository.save(user);

        return userMapper.toDto(savedUser);
    }

    @Override
    public UserDto findUserById(UUID id) {
        return userMapper.toDto(findById(id));
    }

    @Override
    public UserDto updateUser(String id, UserPayload payload) {
        User user = userRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        user.setName(payload.getName());
        user.setEmail(payload.getEmail());
        user.setRole(Role.valueOf(payload.getRole()));

        if (payload.getProfileId() != null) {
            Profile profile = profileRepository.findById(payload.getProfileId())
                    .orElseThrow(() -> new IllegalArgumentException("Profile not found with id: " + payload.getProfileId()));
            user.setProfile(profile);
        }

        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public void deleteUser(String id) {
        UUID userId = UUID.fromString(id);
        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(userId);
    }
}