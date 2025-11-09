package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.klimov.ormframeworktask.dto.UserDto;
import ru.klimov.ormframeworktask.enitty.Profile;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.enitty.enums.Role;
import ru.klimov.ormframeworktask.mapper.UserMapper;
import ru.klimov.ormframeworktask.payload.UserPayload;
import ru.klimov.ormframeworktask.repository.ProfileRepository;
import ru.klimov.ormframeworktask.repository.UserRepository;
import ru.klimov.ormframeworktask.service.impl.UserServiceImpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private ProfileRepository profileRepository;

    @Test
    void findById_userExists_returnsUser() {
        // given
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // when
        User result = userService.findById(userId);

        // then
        assertEquals(user, result);
        verify(userRepository).findById(userId);
    }

    @Test
    void findById_userNotFound_throwsEntityNotFoundException() {
        // given
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> userService.findById(userId));
        verify(userRepository).findById(userId);
    }

    @Test
    void getAllUsers_returnsListOfUserDto() {
        // given
        User user = new User();
        UserDto userDto = new UserDto();
        when(userRepository.findAll()).thenReturn(List.of(user));
        when(userMapper.toDto(user)).thenReturn(userDto);

        // when
        List<UserDto> result = userService.getAllUsers();

        // then
        assertEquals(1, result.size());
        assertEquals(userDto, result.get(0));
        verify(userRepository).findAll();
        verify(userMapper).toDto(user);
    }

    @Test
    void createUser_withoutProfile_returnsUserDto() {
        // given
        UserPayload payload = new UserPayload("Name", "email@test.com", "STUDENT", null);
        User user = new User();
        User savedUser = new User();
        UserDto userDto = new UserDto();

        when(userMapper.toEntity(payload, null)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(savedUser);
        when(userMapper.toDto(savedUser)).thenReturn(userDto);

        // when
        UserDto result = userService.createUser(payload);

        // then
        assertEquals(userDto, result);
        verify(userMapper).toEntity(payload, null);
        verify(userRepository).save(user);
        verify(userMapper).toDto(savedUser);
        verifyNoInteractions(profileRepository);
    }

    @Test
    void createUser_withProfile_returnsUserDto() {
        // given
        UUID profileId = UUID.randomUUID();
        UserPayload payload = new UserPayload("Name", "email@test.com", "STUDENT", profileId);
        Profile profile = new Profile();
        User user = new User();
        User savedUser = new User();
        UserDto userDto = new UserDto();

        when(profileRepository.findById(profileId)).thenReturn(Optional.of(profile));
        when(userMapper.toEntity(payload, profile)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(savedUser);
        when(userMapper.toDto(savedUser)).thenReturn(userDto);

        // when
        UserDto result = userService.createUser(payload);

        // then
        assertEquals(userDto, result);
        verify(profileRepository).findById(profileId);
        verify(userMapper).toEntity(payload, profile);
        verify(userRepository).save(user);
        verify(userMapper).toDto(savedUser);
    }

    @Test
    void createUser_profileNotFound_throwsIllegalArgumentException() {
        // given
        UUID profileId = UUID.randomUUID();
        UserPayload payload = new UserPayload("Name", "email@test.com", "STUDENT", profileId);
        when(profileRepository.findById(profileId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(IllegalArgumentException.class, () -> userService.createUser(payload));
        verify(profileRepository).findById(profileId);
        verifyNoInteractions(userMapper);
        verifyNoInteractions(userRepository);
    }

    @Test
    void findUserById_userExists_returnsUserDto() {
        // given
        UUID userId = UUID.randomUUID();
        User user = new User();
        UserDto userDto = new UserDto();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(userDto);

        // when
        UserDto result = userService.findUserById(userId);

        // then
        assertEquals(userDto, result);
        verify(userRepository).findById(userId);
        verify(userMapper).toDto(user);
    }

    @Test
    void updateUser_withoutProfile_returnsUserDto() {
        // given
        UUID userId = UUID.randomUUID();
        UserPayload payload = new UserPayload("New Name", "new@email.com", "TEACHER", null);
        User user = new User();
        User savedUser = new User();
        UserDto userDto = new UserDto();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(savedUser);
        when(userMapper.toDto(savedUser)).thenReturn(userDto);

        // when
        UserDto result = userService.updateUser(userId.toString(), payload);

        // then
        assertEquals(userDto, result);
        assertEquals("New Name", user.getName());
        assertEquals("new@email.com", user.getEmail());
        assertEquals(Role.TEACHER, user.getRole());
        verify(userRepository).findById(userId);
        verify(userRepository).save(user);
        verify(userMapper).toDto(savedUser);
        verifyNoInteractions(profileRepository);
    }

    @Test
    void updateUser_withProfile_returnsUserDto() {
        // given
        UUID userId = UUID.randomUUID();
        UUID profileId = UUID.randomUUID();
        UserPayload payload = new UserPayload("New Name", "new@email.com", "TEACHER", profileId);
        User user = new User();
        Profile profile = new Profile();
        User savedUser = new User();
        UserDto userDto = new UserDto();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(profileRepository.findById(profileId)).thenReturn(Optional.of(profile));
        when(userRepository.save(user)).thenReturn(savedUser);
        when(userMapper.toDto(savedUser)).thenReturn(userDto);

        // when
        UserDto result = userService.updateUser(userId.toString(), payload);

        // then
        assertEquals(userDto, result);
        assertEquals(profile, user.getProfile());
        verify(userRepository).findById(userId);
        verify(profileRepository).findById(profileId);
        verify(userRepository).save(user);
        verify(userMapper).toDto(savedUser);
    }

    @Test
    void updateUser_userNotFound_throwsIllegalArgumentException() {
        // given
        UUID userId = UUID.randomUUID();
        UserPayload payload = new UserPayload("New Name", "new@email.com", "TEACHER", null);
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(userId.toString(), payload));
        verify(userRepository).findById(userId);
    }

    @Test
    void updateUser_profileNotFound_throwsIllegalArgumentException() {
        // given
        UUID userId = UUID.randomUUID();
        UUID profileId = UUID.randomUUID();
        UserPayload payload = new UserPayload("New Name", "new@email.com", "TEACHER", profileId);
        User user = new User();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(profileRepository.findById(profileId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(userId.toString(), payload));
        verify(userRepository).findById(userId);
        verify(profileRepository).findById(profileId);
    }

    @Test
    void deleteUser_userExists_deletesUser() {
        // given
        UUID userId = UUID.randomUUID();
        when(userRepository.existsById(userId)).thenReturn(true);

        // when
        userService.deleteUser(userId.toString());

        // then
        verify(userRepository).existsById(userId);
        verify(userRepository).deleteById(userId);
    }

    @Test
    void deleteUser_userNotFound_throwsEntityNotFoundException() {
        // given
        UUID userId = UUID.randomUUID();
        when(userRepository.existsById(userId)).thenReturn(false);

        // when & then
        assertThrows(EntityNotFoundException.class, () -> userService.deleteUser(userId.toString()));
        verify(userRepository).existsById(userId);
        verify(userRepository, never()).deleteById(any());
    }
}
