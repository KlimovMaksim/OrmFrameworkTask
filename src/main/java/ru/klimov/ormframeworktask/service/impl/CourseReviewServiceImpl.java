package ru.klimov.ormframeworktask.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.klimov.ormframeworktask.dto.CourseReviewDto;
import ru.klimov.ormframeworktask.enitty.CourseReview;
import ru.klimov.ormframeworktask.mapper.CourseReviewMapper;
import ru.klimov.ormframeworktask.payload.CourseReviewPayload;
import ru.klimov.ormframeworktask.repository.CourseRepository;
import ru.klimov.ormframeworktask.repository.CourseReviewRepository;
import ru.klimov.ormframeworktask.repository.UserRepository;
import ru.klimov.ormframeworktask.service.CourseReviewService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseReviewServiceImpl implements CourseReviewService {

    private final CourseReviewRepository repository;
    private final CourseReviewMapper courseReviewMapper;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Override
    public List<CourseReviewDto> getAll() {
        return repository.findAll().stream()
                .map(courseReviewMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public CourseReviewDto create(CourseReviewPayload payload) {
        CourseReview courseReview = courseReviewMapper.toEntity(payload);

        courseReview.setUser(userRepository.findById(payload.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + payload.getUserId())));
        courseReview.setCourse(courseRepository.findById(payload.getCourseId())
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + payload.getCourseId())));
        courseReview.setCreatedAt(LocalDate.now());

        return courseReviewMapper.toDto(repository.save(courseReview));
    }

    @Override
    public CourseReviewDto getById(String id) {
        return repository.findById(UUID.fromString(id))
                .map(courseReviewMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("CourseReview not found with id: " + id));
    }

    @Override
    @Transactional
    public CourseReviewDto update(String id, CourseReviewPayload payload) {
        CourseReview courseReview = repository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("CourseReview not found with id: " + id));

        courseReviewMapper.updateEntityFromPayload(payload, courseReview);

        courseReview.setCreatedAt(LocalDate.now());
        courseReview.setUser(userRepository.findById(payload.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + payload.getUserId())));
        courseReview.setCourse(courseRepository.findById(payload.getCourseId())
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + payload.getCourseId())));

        return courseReviewMapper.toDto(repository.save(courseReview));
    }

    @Override
    @Transactional
    public void delete(String id) {
        if (!repository.existsById(UUID.fromString(id))) {
            throw new EntityNotFoundException("CourseReview not found with id: " + id);
        }
        repository.deleteById(UUID.fromString(id));
    }
}
