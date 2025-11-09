package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.klimov.ormframeworktask.dto.AnswerOptionDto;
import ru.klimov.ormframeworktask.enitty.AnswerOption;
import ru.klimov.ormframeworktask.enitty.Question;
import ru.klimov.ormframeworktask.mapper.AnswerOptionMapper;
import ru.klimov.ormframeworktask.payload.AnswerOptionPayload;
import ru.klimov.ormframeworktask.repository.AnswerOptionRepository;
import ru.klimov.ormframeworktask.repository.QuestionRepository;
import ru.klimov.ormframeworktask.service.impl.AnswerOptionServiceImpl;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnswerOptionServiceImplTest {

    @Mock
    private AnswerOptionRepository answerOptionRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private AnswerOptionMapper answerOptionMapper;

    @InjectMocks
    private AnswerOptionServiceImpl answerOptionService;

    @Test
    void getAll_ReturnsListOfDtos() {
        // given
        AnswerOption answerOption = new AnswerOption();
        AnswerOptionDto dto = new AnswerOptionDto();
        when(answerOptionRepository.findAll()).thenReturn(List.of(answerOption));
        when(answerOptionMapper.toDto(answerOption)).thenReturn(dto);

        // when
        List<AnswerOptionDto> result = answerOptionService.getAll();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(answerOptionRepository).findAll();
        verify(answerOptionMapper).toDto(answerOption);
    }

    @Test
    void create_ValidPayload_ReturnsDto() {
        // given
        UUID questionId = UUID.randomUUID();
        AnswerOptionPayload payload = new AnswerOptionPayload("Option Text", true, questionId);
        Question question = new Question();
        AnswerOption answerOption = new AnswerOption();
        AnswerOption savedAnswerOption = new AnswerOption();
        AnswerOptionDto expectedDto = new AnswerOptionDto();

        when(questionRepository.findById(questionId)).thenReturn(Optional.of(question));
        when(answerOptionMapper.toEntity(payload, question)).thenReturn(answerOption);
        when(answerOptionRepository.save(answerOption)).thenReturn(savedAnswerOption);
        when(answerOptionMapper.toDto(savedAnswerOption)).thenReturn(expectedDto);

        // when
        AnswerOptionDto result = answerOptionService.create(payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(questionRepository).findById(questionId);
        verify(answerOptionRepository).save(answerOption);
    }

    @Test
    void create_QuestionNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID questionId = UUID.randomUUID();
        AnswerOptionPayload payload = new AnswerOptionPayload("Option Text", true, questionId);
        when(questionRepository.findById(questionId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> answerOptionService.create(payload));
        verify(questionRepository).findById(questionId);
        verifyNoInteractions(answerOptionMapper);
        verifyNoInteractions(answerOptionRepository);
    }

    @Test
    void getById_ValidId_ReturnsDto() {
        // given
        UUID id = UUID.randomUUID();
        AnswerOption answerOption = new AnswerOption();
        AnswerOptionDto expectedDto = new AnswerOptionDto();
        when(answerOptionRepository.findById(id)).thenReturn(Optional.of(answerOption));
        when(answerOptionMapper.toDto(answerOption)).thenReturn(expectedDto);

        // when
        AnswerOptionDto result = answerOptionService.getById(id.toString());

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(answerOptionRepository).findById(id);
    }

    @Test
    void getById_InvalidId_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(answerOptionRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> answerOptionService.getById(id.toString()));
        verify(answerOptionRepository).findById(id);
    }

    @Test
    void update_ValidIdAndPayload_ReturnsDto() {
        // given
        UUID id = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        AnswerOptionPayload payload = new AnswerOptionPayload("Updated Text", false, questionId);
        AnswerOption answerOption = new AnswerOption();
        Question question = new Question();
        AnswerOption savedAnswerOption = new AnswerOption();
        AnswerOptionDto expectedDto = new AnswerOptionDto();

        when(answerOptionRepository.findById(id)).thenReturn(Optional.of(answerOption));
        when(questionRepository.findById(questionId)).thenReturn(Optional.of(question));
        when(answerOptionRepository.save(answerOption)).thenReturn(savedAnswerOption);
        when(answerOptionMapper.toDto(savedAnswerOption)).thenReturn(expectedDto);

        // when
        AnswerOptionDto result = answerOptionService.update(id.toString(), payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(answerOptionMapper).updateEntity(payload, question, answerOption);
        verify(answerOptionRepository).save(answerOption);
    }

    @Test
    void update_AnswerOptionNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        AnswerOptionPayload payload = new AnswerOptionPayload();
        when(answerOptionRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> answerOptionService.update(id.toString(), payload));
        verify(answerOptionRepository).findById(id);
        verifyNoInteractions(questionRepository);
    }

    @Test
    void update_QuestionNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        AnswerOptionPayload payload = new AnswerOptionPayload("Text", true, questionId);
        AnswerOption answerOption = new AnswerOption();

        when(answerOptionRepository.findById(id)).thenReturn(Optional.of(answerOption));
        when(questionRepository.findById(questionId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> answerOptionService.update(id.toString(), payload));
        verify(answerOptionRepository).findById(id);
        verify(questionRepository).findById(questionId);
    }

    @Test
    void delete_ValidId_DeletesOption() {
        // given
        UUID id = UUID.randomUUID();
        when(answerOptionRepository.existsById(id)).thenReturn(true);

        // when
        answerOptionService.delete(id.toString());

        // then
        verify(answerOptionRepository).existsById(id);
        verify(answerOptionRepository).deleteById(id);
    }

    @Test
    void delete_InvalidId_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(answerOptionRepository.existsById(id)).thenReturn(false);

        // when & then
        assertThrows(EntityNotFoundException.class, () -> answerOptionService.delete(id.toString()));
        verify(answerOptionRepository).existsById(id);
        verify(answerOptionRepository, never()).deleteById(any());
    }
}
