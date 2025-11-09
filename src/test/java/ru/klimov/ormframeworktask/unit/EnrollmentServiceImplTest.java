package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.klimov.ormframeworktask.dto.EnrollmentDto;
import ru.klimov.ormframeworktask.enitty.Course;
import ru.klimov.ormframeworktask.enitty.Enrollment;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.mapper.EnrollmentMapper;
import ru.klimov.ormframeworktask.payload.EnrollmentPayload;
import ru.klimov.ormframeworktask.repository.CourseRepository;
import ru.klimov.ormframeworktask.repository.EnrollmentRepository;
import ru.klimov.ormframeworktask.repository.UserRepository;
import ru.klimov.ormframeworktask.service.impl.EnrollmentServiceImpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceImplTest {

    @InjectMocks
    private EnrollmentServiceImpl enrollmentService;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private EnrollmentMapper enrollmentMapper;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseRepository courseRepository;

    @Test
    void getAllEnrollment_returnsListOfEnrollmentDto() {
        // given
        Enrollment enrollment = new Enrollment();
        EnrollmentDto dto = new EnrollmentDto();
        when(enrollmentRepository.findAll()).thenReturn(List.of(enrollment));
        when(enrollmentMapper.toDto(enrollment)).thenReturn(dto);

        // when
        List<EnrollmentDto> result = enrollmentService.getAllEnrollment();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(dto, result.get(0));
        verify(enrollmentRepository, times(1)).findAll();
        verify(enrollmentMapper, times(1)).toDto(enrollment);
    }

    @Test
    void createEnrollment_validPayload_returnsEnrollmentDto() {
        // given
        UUID courseId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        EnrollmentPayload payload = new EnrollmentPayload(courseId.toString(), userId.toString());

        Course course = new Course();
        course.setId(courseId);

        User user = new User();
        user.setId(userId);

        Enrollment enrollment = new Enrollment();
        enrollment.setCourse(course);
        enrollment.setUser(user);

        Enrollment savedEnrollment = new Enrollment();
        savedEnrollment.setCourse(course);
        savedEnrollment.setUser(user);

        EnrollmentDto expectedDto = new EnrollmentDto(courseId, userId);

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(savedEnrollment);
        when(enrollmentMapper.toDto(savedEnrollment)).thenReturn(expectedDto);

        // when
        EnrollmentDto result = enrollmentService.createEnrollment(payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(courseRepository, times(1)).findById(courseId);
        verify(userRepository, times(1)).findById(userId);
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
    }

    @Test
    void createEnrollment_courseNotFound_throwsEntityNotFoundException() {
        // given
        UUID courseId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        EnrollmentPayload payload = new EnrollmentPayload(courseId.toString(), userId.toString());

        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> enrollmentService.createEnrollment(payload));
        assertEquals("Course not found with id: " + courseId, exception.getMessage());
        verify(courseRepository, times(1)).findById(courseId);
    }

    @Test
    void createEnrollment_userNotFound_throwsEntityNotFoundException() {
        // given
        UUID courseId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        EnrollmentPayload payload = new EnrollmentPayload(courseId.toString(), userId.toString());

        Course course = new Course();
        course.setId(courseId);

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> enrollmentService.createEnrollment(payload));
        assertEquals("User not found with id: " + userId, exception.getMessage());
        verify(userRepository, times(1)).findById(userId);
    }

    @Test
    void getEnrollment_enrollmentExists_returnsEnrollmentDto() {
        // given
        UUID courseId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        EnrollmentPayload payload = new EnrollmentPayload(courseId.toString(), userId.toString());

        Enrollment enrollment = new Enrollment();
        EnrollmentDto expectedDto = new EnrollmentDto(courseId, userId);

        when(enrollmentRepository.findByCourseIdAndUserId(courseId, userId)).thenReturn(Optional.of(enrollment));
        when(enrollmentMapper.toDto(enrollment)).thenReturn(expectedDto);

        // when
        EnrollmentDto result = enrollmentService.getEnrollment(payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(enrollmentRepository, times(1)).findByCourseIdAndUserId(courseId, userId);
    }

    @Test
    void getEnrollment_enrollmentNotFound_throwsEntityNotFoundException() {
        // given
        UUID courseId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        EnrollmentPayload payload = new EnrollmentPayload(courseId.toString(), userId.toString());

        when(enrollmentRepository.findByCourseIdAndUserId(courseId, userId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> enrollmentService.getEnrollment(payload));
        assertEquals("Enrollment not found with courseId: " + courseId + " and userId: " + userId, exception.getMessage());
        verify(enrollmentRepository, times(1)).findByCourseIdAndUserId(courseId, userId);
    }

    @Test
    void deleteEnrollment_callsRepositoryDelete() {
        // given
        UUID courseId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        EnrollmentPayload payload = new EnrollmentPayload(courseId.toString(), userId.toString());

        // when
        enrollmentService.deleteEnrollment(payload);

        // then
        verify(enrollmentRepository, times(1)).deleteByCourseIdAndUserId(courseId, userId);
    }
}
