package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.klimov.ormframeworktask.dto.QuizSubmissionDto;
import ru.klimov.ormframeworktask.enitty.Quiz;
import ru.klimov.ormframeworktask.enitty.QuizSubmission;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.mapper.QuizSubmissionMapper;
import ru.klimov.ormframeworktask.payload.QuizSubmissionPayload;
import ru.klimov.ormframeworktask.repository.QuizRepository;
import ru.klimov.ormframeworktask.repository.QuizSubmissionRepository;
import ru.klimov.ormframeworktask.repository.UserRepository;
import ru.klimov.ormframeworktask.service.impl.QuizSubmissionServiceImpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizSubmissionServiceImplTest {

    @Mock
    private QuizSubmissionRepository quizSubmissionRepository;
    @Mock
    private QuizRepository quizRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private QuizSubmissionMapper quizSubmissionMapper;

    @InjectMocks
    private QuizSubmissionServiceImpl quizSubmissionService;

    @Test
    void getAll_returnsListOfQuizSubmissionDto() {
        // given
        QuizSubmission submission = new QuizSubmission();
        QuizSubmissionDto dto = new QuizSubmissionDto();
        when(quizSubmissionRepository.findAll()).thenReturn(List.of(submission));
        when(quizSubmissionMapper.toDto(submission)).thenReturn(dto);

        // when
        List<QuizSubmissionDto> result = quizSubmissionService.getAll();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(dto, result.get(0));
        verify(quizSubmissionRepository).findAll();
        verify(quizSubmissionMapper).toDto(submission);
    }

    @Test
    void create_validPayload_returnsQuizSubmissionDto() {
        // given
        UUID quizId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        QuizSubmissionPayload payload = QuizSubmissionPayload.builder()
                .quizId(quizId)
                .userId(userId)
                .score(100)
                .build();

        Quiz quiz = new Quiz();
        User user = new User();
        QuizSubmission submission = new QuizSubmission();
        QuizSubmission savedSubmission = new QuizSubmission();
        QuizSubmissionDto expectedDto = new QuizSubmissionDto();

        when(quizRepository.findById(quizId)).thenReturn(Optional.of(quiz));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(quizSubmissionMapper.toEntity(payload, quiz, user)).thenReturn(submission);
        when(quizSubmissionRepository.save(submission)).thenReturn(savedSubmission);
        when(quizSubmissionMapper.toDto(savedSubmission)).thenReturn(expectedDto);

        // when
        QuizSubmissionDto result = quizSubmissionService.create(payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(quizRepository).findById(quizId);
        verify(userRepository).findById(userId);
        verify(quizSubmissionRepository).save(submission);
    }

    @Test
    void create_quizNotFound_throwsEntityNotFoundException() {
        // given
        UUID quizId = UUID.randomUUID();
        QuizSubmissionPayload payload = QuizSubmissionPayload.builder()
                .quizId(quizId)
                .build();

        when(quizRepository.findById(quizId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizSubmissionService.create(payload));
        verify(quizRepository).findById(quizId);
        verifyNoInteractions(userRepository, quizSubmissionMapper, quizSubmissionRepository);
    }

    @Test
    void create_userNotFound_throwsEntityNotFoundException() {
        // given
        UUID quizId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        QuizSubmissionPayload payload = QuizSubmissionPayload.builder()
                .quizId(quizId)
                .userId(userId)
                .build();

        Quiz quiz = new Quiz();
        when(quizRepository.findById(quizId)).thenReturn(Optional.of(quiz));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizSubmissionService.create(payload));
        verify(quizRepository).findById(quizId);
        verify(userRepository).findById(userId);
        verifyNoInteractions(quizSubmissionMapper, quizSubmissionRepository);
    }

    @Test
    void getById_exists_returnsDto() {
        // given
        UUID id = UUID.randomUUID();
        QuizSubmission submission = new QuizSubmission();
        QuizSubmissionDto dto = new QuizSubmissionDto();

        when(quizSubmissionRepository.findById(id)).thenReturn(Optional.of(submission));
        when(quizSubmissionMapper.toDto(submission)).thenReturn(dto);

        // when
        QuizSubmissionDto result = quizSubmissionService.getById(id.toString());

        // then
        assertNotNull(result);
        assertEquals(dto, result);
        verify(quizSubmissionRepository).findById(id);
    }

    @Test
    void getById_notFound_throwsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(quizSubmissionRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizSubmissionService.getById(id.toString()));
        verify(quizSubmissionRepository).findById(id);
    }

    @Test
    void update_validPayload_returnsUpdatedDto() {
        // given
        UUID id = UUID.randomUUID();
        UUID quizId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        QuizSubmissionPayload payload = QuizSubmissionPayload.builder()
                .quizId(quizId)
                .userId(userId)
                .score(80)
                .build();

        QuizSubmission submission = new QuizSubmission();
        Quiz quiz = new Quiz();
        User user = new User();
        QuizSubmission savedSubmission = new QuizSubmission();
        QuizSubmissionDto expectedDto = new QuizSubmissionDto();

        when(quizSubmissionRepository.findById(id)).thenReturn(Optional.of(submission));
        when(quizRepository.findById(quizId)).thenReturn(Optional.of(quiz));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(quizSubmissionRepository.save(submission)).thenReturn(savedSubmission);
        when(quizSubmissionMapper.toDto(savedSubmission)).thenReturn(expectedDto);

        // when
        QuizSubmissionDto result = quizSubmissionService.update(id.toString(), payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        assertEquals(80, submission.getScore());
        assertEquals(quiz, submission.getQuiz());
        assertEquals(user, submission.getUser());
        verify(quizSubmissionRepository).findById(id);
        verify(quizRepository).findById(quizId);
        verify(userRepository).findById(userId);
        verify(quizSubmissionRepository).save(submission);
    }

    @Test
    void update_submissionNotFound_throwsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        QuizSubmissionPayload payload = new QuizSubmissionPayload();
        when(quizSubmissionRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizSubmissionService.update(id.toString(), payload));
    }

    @Test
    void update_quizNotFound_throwsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        UUID quizId = UUID.randomUUID();
        QuizSubmissionPayload payload = QuizSubmissionPayload.builder().quizId(quizId).build();
        QuizSubmission submission = new QuizSubmission();

        when(quizSubmissionRepository.findById(id)).thenReturn(Optional.of(submission));
        when(quizRepository.findById(quizId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizSubmissionService.update(id.toString(), payload));
    }

    @Test
    void update_userNotFound_throwsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        UUID quizId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        QuizSubmissionPayload payload = QuizSubmissionPayload.builder().quizId(quizId).userId(userId).build();
        QuizSubmission submission = new QuizSubmission();
        Quiz quiz = new Quiz();

        when(quizSubmissionRepository.findById(id)).thenReturn(Optional.of(submission));
        when(quizRepository.findById(quizId)).thenReturn(Optional.of(quiz));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizSubmissionService.update(id.toString(), payload));
    }

    @Test
    void delete_exists_deletes() {
        // given
        UUID id = UUID.randomUUID();
        when(quizSubmissionRepository.existsById(id)).thenReturn(true);

        // when
        quizSubmissionService.delete(id.toString());

        // then
        verify(quizSubmissionRepository).existsById(id);
        verify(quizSubmissionRepository).deleteById(id);
    }

    @Test
    void delete_notFound_throwsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(quizSubmissionRepository.existsById(id)).thenReturn(false);

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizSubmissionService.delete(id.toString()));
        verify(quizSubmissionRepository).existsById(id);
        verify(quizSubmissionRepository, never()).deleteById(any());
    }
}
