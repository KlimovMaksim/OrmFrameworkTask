package ru.klimov.ormframeworktask.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.klimov.ormframeworktask.dto.EnrollmentDto;
import ru.klimov.ormframeworktask.enitty.Course;
import ru.klimov.ormframeworktask.enitty.Enrollment;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.enitty.keys.EnrollmentId;
import ru.klimov.ormframeworktask.mapper.EnrollmentMapper;
import ru.klimov.ormframeworktask.payload.EnrollmentPayload;
import ru.klimov.ormframeworktask.repository.CourseRepository;
import ru.klimov.ormframeworktask.repository.EnrollmentRepository;
import ru.klimov.ormframeworktask.repository.UserRepository;
import ru.klimov.ormframeworktask.service.EnrollmentService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentMapper enrollmentMapper;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Override
    public List<EnrollmentDto> getAllEnrollment() {
        return enrollmentRepository.findAll().stream()
                .map(enrollmentMapper::toDto)
                .toList();
    }

    @Override
    public EnrollmentDto createEnrollment(EnrollmentPayload payload) {
        Course course = courseRepository.findById(UUID.fromString(payload.getCourseId()))
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + payload.getCourseId()));

        User user = userRepository.findById(UUID.fromString(payload.getUserId()))
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + payload.getUserId()));

        EnrollmentId enrollmentId = new EnrollmentId();
        enrollmentId.setCourseId(course.getId());
        enrollmentId.setUserId(user.getId());

        Enrollment enrollment = new Enrollment();
        enrollment.setCourse(course);
        enrollment.setUser(user);
        enrollment.setId(enrollmentId);

        return enrollmentMapper.toDto(enrollmentRepository.save(enrollment));
    }

    @Override
    public EnrollmentDto getEnrollment(EnrollmentPayload payload) {
        Enrollment enrollment = enrollmentRepository.findByCourseIdAndUserId(UUID.fromString(payload.getCourseId()),
                        UUID.fromString(payload.getUserId()))
                .orElseThrow(() -> new EntityNotFoundException("Enrollment not found with courseId: " + payload.getCourseId()
                        + " and userId: " + payload.getUserId()));
        return enrollmentMapper.toDto(enrollment);
    }

    @Override
    public void deleteEnrollment(EnrollmentPayload payload) {
        enrollmentRepository.deleteByCourseIdAndUserId(UUID.fromString(payload.getCourseId()),
                UUID.fromString(payload.getUserId()));
    }
}
