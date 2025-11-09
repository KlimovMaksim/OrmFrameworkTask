package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.klimov.ormframeworktask.dto.QuestionDto;
import ru.klimov.ormframeworktask.enitty.AnswerOption;
import ru.klimov.ormframeworktask.enitty.Question;
import ru.klimov.ormframeworktask.enitty.Quiz;
import ru.klimov.ormframeworktask.mapper.QuestionMapper;
import ru.klimov.ormframeworktask.payload.QuestionPayload;
import ru.klimov.ormframeworktask.repository.AnswerOptionRepository;
import ru.klimov.ormframeworktask.repository.QuestionRepository;
import ru.klimov.ormframeworktask.repository.QuizRepository;
import ru.klimov.ormframeworktask.service.impl.QuestionServiceImpl;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuestionServiceImplTest {

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private QuestionMapper questionMapper;

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private AnswerOptionRepository answerOptionRepository;

    @InjectMocks
    private QuestionServiceImpl questionService;

    @Test
    void getAll_ReturnsListOfQuestionDto() {
        // given
        Question question = new Question();
        QuestionDto questionDto = new QuestionDto();
        when(questionRepository.findAll()).thenReturn(List.of(question));
        when(questionMapper.toDto(question)).thenReturn(questionDto);

        // when
        List<QuestionDto> result = questionService.getAll();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(questionDto, result.get(0));
        verify(questionRepository).findAll();
        verify(questionMapper).toDto(question);
    }

    @Test
    void create_ValidPayloadWithAnswerOptions_ReturnsQuestionDto() {
        // given
        UUID quizId = UUID.randomUUID();
        UUID answerOptionId = UUID.randomUUID();
        QuestionPayload payload = QuestionPayload.builder()
                .quizId(quizId)
                .answerOptionIds(List.of(answerOptionId))
                .build();

        Quiz quiz = new Quiz();
        quiz.setId(quizId);

        AnswerOption answerOption = new AnswerOption();
        answerOption.setId(answerOptionId);

        Question question = new Question();
        Question savedQuestion = new Question();
        QuestionDto questionDto = new QuestionDto();

        when(quizRepository.findById(quizId)).thenReturn(Optional.of(quiz));
        when(questionMapper.toEntity(payload)).thenReturn(question);
        when(answerOptionRepository.findById(answerOptionId)).thenReturn(Optional.of(answerOption));
        when(questionRepository.save(question)).thenReturn(savedQuestion);
        when(questionMapper.toDto(savedQuestion)).thenReturn(questionDto);

        // when
        QuestionDto result = questionService.create(payload);

        // then
        assertNotNull(result);
        assertEquals(questionDto, result);
        assertEquals(quiz, question.getQuiz());
        assertEquals(List.of(answerOption), question.getAnswerOptions());
        verify(quizRepository).findById(quizId);
        verify(answerOptionRepository).findById(answerOptionId);
        verify(questionRepository).save(question);
    }

    @Test
    void create_QuizNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID quizId = UUID.randomUUID();
        QuestionPayload payload = QuestionPayload.builder().quizId(quizId).build();
        when(quizRepository.findById(quizId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> questionService.create(payload));
        verify(quizRepository).findById(quizId);
        verifyNoInteractions(questionMapper, questionRepository, answerOptionRepository);
    }

    @Test
    void create_AnswerOptionNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID quizId = UUID.randomUUID();
        UUID answerOptionId = UUID.randomUUID();
        QuestionPayload payload = QuestionPayload.builder()
                .quizId(quizId)
                .answerOptionIds(List.of(answerOptionId))
                .build();

        Quiz quiz = new Quiz();
        when(quizRepository.findById(quizId)).thenReturn(Optional.of(quiz));
        when(questionMapper.toEntity(payload)).thenReturn(new Question());
        when(answerOptionRepository.findById(answerOptionId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> questionService.create(payload));
    }

    @Test
    void getById_ExistingId_ReturnsQuestionDto() {
        // given
        UUID id = UUID.randomUUID();
        Question question = new Question();
        QuestionDto questionDto = new QuestionDto();
        when(questionRepository.findById(id)).thenReturn(Optional.of(question));
        when(questionMapper.toDto(question)).thenReturn(questionDto);

        // when
        QuestionDto result = questionService.getById(id.toString());

        // then
        assertNotNull(result);
        assertEquals(questionDto, result);
        verify(questionRepository).findById(id);
    }

    @Test
    void getById_NonExistingId_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(questionRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> questionService.getById(id.toString()));
    }

    @Test
    void update_ExistingQuestion_ReturnsUpdatedQuestionDto() {
        // given
        UUID id = UUID.randomUUID();
        UUID quizId = UUID.randomUUID();
        UUID answerOptionId = UUID.randomUUID();
        QuestionPayload payload = QuestionPayload.builder()
                .quizId(quizId)
                .answerOptionIds(List.of(answerOptionId))
                .build();

        Question question = new Question();
        Quiz quiz = new Quiz();
        AnswerOption answerOption = new AnswerOption();
        Question savedQuestion = new Question();
        QuestionDto questionDto = new QuestionDto();

        when(questionRepository.findById(id)).thenReturn(Optional.of(question));
        when(quizRepository.findById(quizId)).thenReturn(Optional.of(quiz));
        when(answerOptionRepository.findById(answerOptionId)).thenReturn(Optional.of(answerOption));
        when(questionRepository.save(question)).thenReturn(savedQuestion);
        when(questionMapper.toDto(savedQuestion)).thenReturn(questionDto);

        // when
        QuestionDto result = questionService.update(id.toString(), payload);

        // then
        assertNotNull(result);
        assertEquals(questionDto, result);
        verify(questionMapper).updateEntity(payload, question);
        assertEquals(quiz, question.getQuiz());
        assertEquals(List.of(answerOption), question.getAnswerOptions());
    }

    @Test
    void update_QuestionNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        QuestionPayload payload = new QuestionPayload();
        when(questionRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> questionService.update(id.toString(), payload));
    }

    @Test
    void create_ValidPayloadWithoutAnswerOptions_ReturnsQuestionDto() {
        // given
        UUID quizId = UUID.randomUUID();
        QuestionPayload payload = QuestionPayload.builder()
                .quizId(quizId)
                .answerOptionIds(Collections.emptyList())
                .build();

        Quiz quiz = new Quiz();
        quiz.setId(quizId);

        Question question = new Question();
        Question savedQuestion = new Question();
        QuestionDto questionDto = new QuestionDto();

        when(quizRepository.findById(quizId)).thenReturn(Optional.of(quiz));
        when(questionMapper.toEntity(payload)).thenReturn(question);
        when(questionRepository.save(question)).thenReturn(savedQuestion);
        when(questionMapper.toDto(savedQuestion)).thenReturn(questionDto);

        // when
        QuestionDto result = questionService.create(payload);

        // then
        assertNotNull(result);
        assertEquals(questionDto, result);
        assertEquals(quiz, question.getQuiz());
        assertNull(question.getAnswerOptions());
        verify(quizRepository).findById(quizId);
        verifyNoInteractions(answerOptionRepository);
    }

    @Test
    void update_QuizNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        UUID quizId = UUID.randomUUID();
        QuestionPayload payload = QuestionPayload.builder().quizId(quizId).build();
        when(questionRepository.findById(id)).thenReturn(Optional.of(new Question()));
        when(quizRepository.findById(quizId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> questionService.update(id.toString(), payload));
    }

    @Test
    void update_AnswerOptionNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        UUID quizId = UUID.randomUUID();
        UUID answerOptionId = UUID.randomUUID();
        QuestionPayload payload = QuestionPayload.builder()
                .quizId(quizId)
                .answerOptionIds(List.of(answerOptionId))
                .build();

        when(questionRepository.findById(id)).thenReturn(Optional.of(new Question()));
        when(quizRepository.findById(quizId)).thenReturn(Optional.of(new Quiz()));
        when(answerOptionRepository.findById(answerOptionId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> questionService.update(id.toString(), payload));
    }

    @Test
    void delete_ExistingQuestion_DeletesQuestion() {
        // given
        UUID id = UUID.randomUUID();
        when(questionRepository.existsById(id)).thenReturn(true);

        // when
        questionService.delete(id.toString());

        // then
        verify(questionRepository).deleteById(id);
    }

    @Test
    void delete_NonExistingQuestion_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(questionRepository.existsById(id)).thenReturn(false);

        // when & then
        assertThrows(EntityNotFoundException.class, () -> questionService.delete(id.toString()));
        verify(questionRepository, never()).deleteById(any());
    }
}
