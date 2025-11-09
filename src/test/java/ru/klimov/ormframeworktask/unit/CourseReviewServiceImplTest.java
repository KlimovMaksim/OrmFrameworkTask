package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.klimov.ormframeworktask.dto.CourseReviewDto;
import ru.klimov.ormframeworktask.enitty.Course;
import ru.klimov.ormframeworktask.enitty.CourseReview;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.mapper.CourseReviewMapper;
import ru.klimov.ormframeworktask.payload.CourseReviewPayload;
import ru.klimov.ormframeworktask.repository.CourseRepository;
import ru.klimov.ormframeworktask.repository.CourseReviewRepository;
import ru.klimov.ormframeworktask.repository.UserRepository;
import ru.klimov.ormframeworktask.service.impl.CourseReviewServiceImpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseReviewServiceImplTest {

    @Mock
    private CourseReviewRepository repository;

    @Mock
    private CourseReviewMapper courseReviewMapper;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseReviewServiceImpl courseReviewService;

    @Test
    void getAll_ReturnsListOfDtos() {
        // given
        CourseReview review = new CourseReview();
        CourseReviewDto dto = new CourseReviewDto();
        when(repository.findAll()).thenReturn(List.of(review));
        when(courseReviewMapper.toDto(review)).thenReturn(dto);

        // when
        List<CourseReviewDto> result = courseReviewService.getAll();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(dto, result.get(0));
        verify(repository).findAll();
        verify(courseReviewMapper).toDto(review);
    }

    @Test
    void create_ValidPayload_ReturnsDto() {
        // given
        UUID userId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        CourseReviewPayload payload = CourseReviewPayload.builder()
                .rating(5)
                .comment("Great!")
                .userId(userId)
                .courseId(courseId)
                .build();

        CourseReview courseReview = new CourseReview();
        User user = new User();
        Course course = new Course();
        CourseReview savedReview = new CourseReview();
        CourseReviewDto expectedDto = new CourseReviewDto();

        when(courseReviewMapper.toEntity(payload)).thenReturn(courseReview);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(repository.save(courseReview)).thenReturn(savedReview);
        when(courseReviewMapper.toDto(savedReview)).thenReturn(expectedDto);

        // when
        CourseReviewDto result = courseReviewService.create(payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(courseReviewMapper).toEntity(payload);
        verify(userRepository).findById(userId);
        verify(courseRepository).findById(courseId);
        verify(repository).save(courseReview);
        verify(courseReviewMapper).toDto(savedReview);
    }

    @Test
    void create_UserNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID userId = UUID.randomUUID();
        CourseReviewPayload payload = CourseReviewPayload.builder()
                .userId(userId)
                .build();
        when(courseReviewMapper.toEntity(payload)).thenReturn(new CourseReview());
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> courseReviewService.create(payload));
        verify(userRepository).findById(userId);
        verify(repository, never()).save(any());
    }

    @Test
    void create_CourseNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID userId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        CourseReviewPayload payload = CourseReviewPayload.builder()
                .userId(userId)
                .courseId(courseId)
                .build();
        when(courseReviewMapper.toEntity(payload)).thenReturn(new CourseReview());
        when(userRepository.findById(userId)).thenReturn(Optional.of(new User()));
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> courseReviewService.create(payload));
        verify(courseRepository).findById(courseId);
        verify(repository, never()).save(any());
    }

    @Test
    void getById_ValidId_ReturnsDto() {
        // given
        UUID id = UUID.randomUUID();
        CourseReview review = new CourseReview();
        CourseReviewDto dto = new CourseReviewDto();
        when(repository.findById(id)).thenReturn(Optional.of(review));
        when(courseReviewMapper.toDto(review)).thenReturn(dto);

        // when
        CourseReviewDto result = courseReviewService.getById(id.toString());

        // then
        assertNotNull(result);
        assertEquals(dto, result);
        verify(repository).findById(id);
    }

    @Test
    void getById_NotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> courseReviewService.getById(id.toString()));
        verify(repository).findById(id);
    }

    @Test
    void update_ValidIdAndPayload_ReturnsDto() {
        // given
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        CourseReviewPayload payload = CourseReviewPayload.builder()
                .userId(userId)
                .courseId(courseId)
                .build();

        CourseReview review = new CourseReview();
        User user = new User();
        Course course = new Course();
        CourseReview savedReview = new CourseReview();
        CourseReviewDto expectedDto = new CourseReviewDto();

        when(repository.findById(id)).thenReturn(Optional.of(review));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(repository.save(review)).thenReturn(savedReview);
        when(courseReviewMapper.toDto(savedReview)).thenReturn(expectedDto);

        // when
        CourseReviewDto result = courseReviewService.update(id.toString(), payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(repository).findById(id);
        verify(courseReviewMapper).updateEntityFromPayload(payload, review);
        verify(userRepository).findById(userId);
        verify(courseRepository).findById(courseId);
        verify(repository).save(review);
    }

    @Test
    void update_ReviewNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        CourseReviewPayload payload = new CourseReviewPayload();
        when(repository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> courseReviewService.update(id.toString(), payload));
        verify(repository).findById(id);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_ValidId_DeletesReview() {
        // given
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(true);

        // when
        courseReviewService.delete(id.toString());

        // then
        verify(repository).existsById(id);
        verify(repository).deleteById(id);
    }

    @Test
    void delete_NotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(false);

        // when & then
        assertThrows(EntityNotFoundException.class, () -> courseReviewService.delete(id.toString()));
        verify(repository).existsById(id);
        verify(repository, never()).deleteById(any());
    }
}
