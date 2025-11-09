package ru.klimov.ormframeworktask.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.klimov.ormframeworktask.dto.ProfileDto;
import ru.klimov.ormframeworktask.enitty.Profile;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.mapper.ProfileMapper;
import ru.klimov.ormframeworktask.payload.ProfilePayload;
import ru.klimov.ormframeworktask.repository.ProfileRepository;
import ru.klimov.ormframeworktask.repository.UserRepository;
import ru.klimov.ormframeworktask.service.ProfileService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final ProfileMapper profileMapper;

    @Override
    public List<ProfileDto> getAll() {
        return profileRepository.findAll().stream()
                .map(profileMapper::toDto)
                .toList();
    }

    @Override
    public ProfileDto create(ProfilePayload payload) {
        User user = userRepository.findById(payload.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + payload.getUserId()));
        Profile profile = profileMapper.toEntity(payload, user);
        return profileMapper.toDto(profileRepository.save(profile));
    }

    @Override
    public ProfileDto getById(String id) {
        return profileRepository.findById(UUID.fromString(id))
                .map(profileMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Profile not found with id: " + id));
    }

    @Override
    public ProfileDto update(String id, ProfilePayload payload) {
        Profile profile = profileRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("Profile not found with id: " + id));

        User user = userRepository.findById(payload.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + payload.getUserId()));

        profile.setUser(user);
        profile.setBio(payload.getBio());
        profile.setAvatarUrl(payload.getAvatarUrl());

        return profileMapper.toDto(profileRepository.save(profile));
    }

    @Override
    public void delete(String id) {
        profileRepository.deleteById(UUID.fromString(id));
    }
}
