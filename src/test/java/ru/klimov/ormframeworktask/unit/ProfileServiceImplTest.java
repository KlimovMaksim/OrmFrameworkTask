package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.klimov.ormframeworktask.dto.ProfileDto;
import ru.klimov.ormframeworktask.enitty.Profile;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.mapper.ProfileMapper;
import ru.klimov.ormframeworktask.payload.ProfilePayload;
import ru.klimov.ormframeworktask.repository.ProfileRepository;
import ru.klimov.ormframeworktask.repository.UserRepository;
import ru.klimov.ormframeworktask.service.impl.ProfileServiceImpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceImplTest {

    @InjectMocks
    private ProfileServiceImpl profileService;

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProfileMapper profileMapper;

    @Test
    void getAll_returnsListOfProfileDto() {
        // given
        Profile profile = new Profile();
        ProfileDto profileDto = new ProfileDto();
        when(profileRepository.findAll()).thenReturn(List.of(profile));
        when(profileMapper.toDto(profile)).thenReturn(profileDto);

        // when
        List<ProfileDto> result = profileService.getAll();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(profileDto, result.get(0));
        verify(profileRepository).findAll();
        verify(profileMapper).toDto(profile);
    }

    @Test
    void create_validPayload_returnsProfileDto() {
        // given
        UUID userId = UUID.randomUUID();
        ProfilePayload payload = ProfilePayload.builder()
                .userId(userId)
                .bio("Bio")
                .avatarUrl("url")
                .build();
        User user = new User();
        user.setId(userId);
        Profile profile = new Profile();
        Profile savedProfile = new Profile();
        ProfileDto profileDto = new ProfileDto();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(profileMapper.toEntity(payload, user)).thenReturn(profile);
        when(profileRepository.save(profile)).thenReturn(savedProfile);
        when(profileMapper.toDto(savedProfile)).thenReturn(profileDto);

        // when
        ProfileDto result = profileService.create(payload);

        // then
        assertNotNull(result);
        assertEquals(profileDto, result);
        verify(userRepository).findById(userId);
        verify(profileRepository).save(profile);
    }

    @Test
    void create_userNotFound_throwsEntityNotFoundException() {
        // given
        UUID userId = UUID.randomUUID();
        ProfilePayload payload = ProfilePayload.builder().userId(userId).build();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> profileService.create(payload));
        verify(userRepository).findById(userId);
        verifyNoInteractions(profileMapper);
        verifyNoInteractions(profileRepository);
    }

    @Test
    void getById_profileExists_returnsProfileDto() {
        // given
        UUID id = UUID.randomUUID();
        Profile profile = new Profile();
        ProfileDto profileDto = new ProfileDto();
        when(profileRepository.findById(id)).thenReturn(Optional.of(profile));
        when(profileMapper.toDto(profile)).thenReturn(profileDto);

        // when
        ProfileDto result = profileService.getById(id.toString());

        // then
        assertNotNull(result);
        assertEquals(profileDto, result);
        verify(profileRepository).findById(id);
    }

    @Test
    void getById_profileNotFound_throwsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(profileRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> profileService.getById(id.toString()));
        verify(profileRepository).findById(id);
    }

    @Test
    void update_profileAndUserExist_returnsProfileDto() {
        // given
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        ProfilePayload payload = ProfilePayload.builder()
                .userId(userId)
                .bio("New Bio")
                .avatarUrl("new url")
                .build();
        Profile profile = new Profile();
        User user = new User();
        user.setId(userId);
        Profile savedProfile = new Profile();
        ProfileDto profileDto = new ProfileDto();

        when(profileRepository.findById(id)).thenReturn(Optional.of(profile));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(profileRepository.save(profile)).thenReturn(savedProfile);
        when(profileMapper.toDto(savedProfile)).thenReturn(profileDto);

        // when
        ProfileDto result = profileService.update(id.toString(), payload);

        // then
        assertNotNull(result);
        assertEquals(profileDto, result);
        assertEquals(user, profile.getUser());
        assertEquals("New Bio", profile.getBio());
        assertEquals("new url", profile.getAvatarUrl());
        verify(profileRepository).findById(id);
        verify(userRepository).findById(userId);
        verify(profileRepository).save(profile);
    }

    @Test
    void update_profileNotFound_throwsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        ProfilePayload payload = ProfilePayload.builder().build();
        when(profileRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> profileService.update(id.toString(), payload));
        verify(profileRepository).findById(id);
        verifyNoInteractions(userRepository);
    }

    @Test
    void update_userNotFound_throwsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        ProfilePayload payload = ProfilePayload.builder().userId(userId).build();
        Profile profile = new Profile();

        when(profileRepository.findById(id)).thenReturn(Optional.of(profile));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> profileService.update(id.toString(), payload));
        verify(profileRepository).findById(id);
        verify(userRepository).findById(userId);
        verify(profileRepository, never()).save(any());
    }

    @Test
    void delete_callsRepository() {
        // given
        UUID id = UUID.randomUUID();

        // when
        profileService.delete(id.toString());

        // then
        verify(profileRepository).deleteById(id);
    }
}
