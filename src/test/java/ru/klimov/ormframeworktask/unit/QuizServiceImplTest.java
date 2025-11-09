package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.klimov.ormframeworktask.dto.QuizDto;
import ru.klimov.ormframeworktask.enitty.Module;
import ru.klimov.ormframeworktask.enitty.Question;
import ru.klimov.ormframeworktask.enitty.Quiz;
import ru.klimov.ormframeworktask.enitty.QuizSubmission;
import ru.klimov.ormframeworktask.mapper.QuizMapper;
import ru.klimov.ormframeworktask.payload.QuizPayload;
import ru.klimov.ormframeworktask.repository.ModuleRepository;
import ru.klimov.ormframeworktask.repository.QuestionRepository;
import ru.klimov.ormframeworktask.repository.QuizRepository;
import ru.klimov.ormframeworktask.repository.QuizSubmissionRepository;
import ru.klimov.ormframeworktask.service.impl.QuizServiceImpl;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizServiceImplTest {

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private QuizSubmissionRepository quizSubmissionRepository;

    @Mock
    private QuizMapper quizMapper;

    @InjectMocks
    private QuizServiceImpl quizService;

    @Test
    void getAll_ReturnsListOfQuizDto() {
        // given
        Quiz quiz = new Quiz();
        QuizDto quizDto = new QuizDto();
        when(quizRepository.findAll()).thenReturn(List.of(quiz));
        when(quizMapper.toDto(quiz)).thenReturn(quizDto);

        // when
        List<QuizDto> result = quizService.getAll();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(quizDto, result.get(0));
        verify(quizRepository).findAll();
        verify(quizMapper).toDto(quiz);
    }

    @Test
    void create_ValidPayload_ReturnsQuizDto() {
        // given
        UUID moduleId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        UUID submissionId = UUID.randomUUID();
        QuizPayload payload = QuizPayload.builder()
                .moduleId(moduleId)
                .title("Test Quiz")
                .timeLimit(30)
                .questionIds(List.of(questionId))
                .submissionIds(List.of(submissionId))
                .build();

        Module module = new Module();
        Question question = new Question();
        QuizSubmission submission = new QuizSubmission();
        Quiz quiz = new Quiz();
        Quiz savedQuiz = new Quiz();
        QuizDto quizDto = new QuizDto();

        when(moduleRepository.findById(moduleId)).thenReturn(Optional.of(module));
        when(questionRepository.findById(questionId)).thenReturn(Optional.of(question));
        when(quizSubmissionRepository.findById(submissionId)).thenReturn(Optional.of(submission));
        when(quizMapper.toEntity(eq(payload), eq(module), anyList(), anyList())).thenReturn(quiz);
        when(quizRepository.save(quiz)).thenReturn(savedQuiz);
        when(quizMapper.toDto(savedQuiz)).thenReturn(quizDto);

        // when
        QuizDto result = quizService.create(payload);

        // then
        assertNotNull(result);
        assertEquals(quizDto, result);
        verify(moduleRepository).findById(moduleId);
        verify(questionRepository).findById(questionId);
        verify(quizSubmissionRepository).findById(submissionId);
        verify(quizRepository).save(quiz);
    }

    @Test
    void create_ModuleNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID moduleId = UUID.randomUUID();
        QuizPayload payload = QuizPayload.builder().moduleId(moduleId).build();
        when(moduleRepository.findById(moduleId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizService.create(payload));
        verify(moduleRepository).findById(moduleId);
        verifyNoInteractions(questionRepository, quizSubmissionRepository, quizRepository, quizMapper);
    }

    @Test
    void create_QuestionNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID moduleId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        QuizPayload payload = QuizPayload.builder()
                .moduleId(moduleId)
                .questionIds(List.of(questionId))
                .build();

        when(moduleRepository.findById(moduleId)).thenReturn(Optional.of(new Module()));
        when(questionRepository.findById(questionId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizService.create(payload));
    }

    @Test
    void create_SubmissionNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID moduleId = UUID.randomUUID();
        UUID submissionId = UUID.randomUUID();
        QuizPayload payload = QuizPayload.builder()
                .moduleId(moduleId)
                .submissionIds(List.of(submissionId))
                .build();

        when(moduleRepository.findById(moduleId)).thenReturn(Optional.of(new Module()));
        when(quizSubmissionRepository.findById(submissionId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizService.create(payload));
    }

    @Test
    void getById_ExistingId_ReturnsQuizDto() {
        // given
        UUID quizId = UUID.randomUUID();
        Quiz quiz = new Quiz();
        QuizDto quizDto = new QuizDto();
        when(quizRepository.findById(quizId)).thenReturn(Optional.of(quiz));
        when(quizMapper.toDto(quiz)).thenReturn(quizDto);

        // when
        QuizDto result = quizService.getById(quizId.toString());

        // then
        assertNotNull(result);
        assertEquals(quizDto, result);
        verify(quizRepository).findById(quizId);
    }

    @Test
    void getById_NonExistingId_ThrowsEntityNotFoundException() {
        // given
        UUID quizId = UUID.randomUUID();
        when(quizRepository.findById(quizId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizService.getById(quizId.toString()));
    }

    @Test
    void update_ExistingQuiz_ReturnsUpdatedQuizDto() {
        // given
        UUID quizId = UUID.randomUUID();
        UUID moduleId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        UUID submissionId = UUID.randomUUID();
        QuizPayload payload = QuizPayload.builder()
                .moduleId(moduleId)
                .title("Updated Title")
                .timeLimit(45)
                .questionIds(List.of(questionId))
                .submissionIds(List.of(submissionId))
                .build();

        Quiz quiz = spy(new Quiz());
        Module module = new Module();
        Question question = new Question();
        QuizSubmission submission = new QuizSubmission();
        Quiz savedQuiz = new Quiz();
        QuizDto quizDto = new QuizDto();

        when(quizRepository.findById(quizId)).thenReturn(Optional.of(quiz));
        when(moduleRepository.findById(moduleId)).thenReturn(Optional.of(module));
        when(questionRepository.findById(questionId)).thenReturn(Optional.of(question));
        when(quizSubmissionRepository.findById(submissionId)).thenReturn(Optional.of(submission));
        when(quizRepository.save(quiz)).thenReturn(savedQuiz);
        when(quizMapper.toDto(savedQuiz)).thenReturn(quizDto);

        // when
        QuizDto result = quizService.update(quizId.toString(), payload);

        // then
        assertNotNull(result);
        assertEquals(quizDto, result);
        verify(quiz).setTitle("Updated Title");
        verify(quiz).setTimeLimit(45);
        verify(quiz).setModule(module);
        verify(quiz).setQuestions(anyList());
        verify(quiz).setSubmissions(anyList());
        verify(quizRepository).save(quiz);
    }

    @Test
    void update_ModuleNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID quizId = UUID.randomUUID();
        UUID moduleId = UUID.randomUUID();
        QuizPayload payload = QuizPayload.builder().moduleId(moduleId).build();

        when(quizRepository.findById(quizId)).thenReturn(Optional.of(new Quiz()));
        when(moduleRepository.findById(moduleId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizService.update(quizId.toString(), payload));
    }

    @Test
    void update_QuestionNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID quizId = UUID.randomUUID();
        UUID moduleId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        QuizPayload payload = QuizPayload.builder()
                .moduleId(moduleId)
                .questionIds(List.of(questionId))
                .build();

        when(quizRepository.findById(quizId)).thenReturn(Optional.of(new Quiz()));
        when(moduleRepository.findById(moduleId)).thenReturn(Optional.of(new Module()));
        when(questionRepository.findById(questionId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizService.update(quizId.toString(), payload));
    }

    @Test
    void update_SubmissionNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID quizId = UUID.randomUUID();
        UUID moduleId = UUID.randomUUID();
        UUID submissionId = UUID.randomUUID();
        QuizPayload payload = QuizPayload.builder()
                .moduleId(moduleId)
                .submissionIds(List.of(submissionId))
                .build();

        when(quizRepository.findById(quizId)).thenReturn(Optional.of(new Quiz()));
        when(moduleRepository.findById(moduleId)).thenReturn(Optional.of(new Module()));
        when(quizSubmissionRepository.findById(submissionId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizService.update(quizId.toString(), payload));
    }

    @Test
    void update_QuizNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID quizId = UUID.randomUUID();
        QuizPayload payload = new QuizPayload();
        when(quizRepository.findById(quizId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizService.update(quizId.toString(), payload));
    }

    @Test
    void delete_ExistingId_DeletesQuiz() {
        // given
        UUID quizId = UUID.randomUUID();
        when(quizRepository.existsById(quizId)).thenReturn(true);

        // when
        quizService.delete(quizId.toString());

        // then
        verify(quizRepository).existsById(quizId);
        verify(quizRepository).deleteById(quizId);
    }

    @Test
    void delete_NonExistingId_ThrowsEntityNotFoundException() {
        // given
        UUID quizId = UUID.randomUUID();
        when(quizRepository.existsById(quizId)).thenReturn(false);

        // when & then
        assertThrows(EntityNotFoundException.class, () -> quizService.delete(quizId.toString()));
        verify(quizRepository, never()).deleteById(any());
    }
}
