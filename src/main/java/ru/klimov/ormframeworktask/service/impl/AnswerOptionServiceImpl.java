package ru.klimov.ormframeworktask.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.klimov.ormframeworktask.dto.AnswerOptionDto;
import ru.klimov.ormframeworktask.enitty.AnswerOption;
import ru.klimov.ormframeworktask.enitty.Question;
import ru.klimov.ormframeworktask.mapper.AnswerOptionMapper;
import ru.klimov.ormframeworktask.payload.AnswerOptionPayload;
import ru.klimov.ormframeworktask.repository.AnswerOptionRepository;
import ru.klimov.ormframeworktask.repository.QuestionRepository;
import ru.klimov.ormframeworktask.service.AnswerOptionService;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnswerOptionServiceImpl implements AnswerOptionService {

    private final AnswerOptionRepository answerOptionRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionMapper answerOptionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AnswerOptionDto> getAll() {
        return answerOptionRepository.findAll().stream()
                .map(answerOptionMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AnswerOptionDto create(AnswerOptionPayload payload) {
        Question question = questionRepository.findById(payload.getQuestionId())
                .orElseThrow(() -> new EntityNotFoundException("Question not found with id: " + payload.getQuestionId()));
        AnswerOption answerOption = answerOptionMapper.toEntity(payload, question);
        return answerOptionMapper.toDto(answerOptionRepository.save(answerOption));
    }

    @Override
    @Transactional(readOnly = true)
    public AnswerOptionDto getById(String id) {
        return answerOptionRepository.findById(UUID.fromString(id))
                .map(answerOptionMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("AnswerOption not found with id: " + id));
    }

    @Override
    @Transactional
    public AnswerOptionDto update(String id, AnswerOptionPayload payload) {
        AnswerOption answerOption = answerOptionRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("AnswerOption not found with id: " + id));
        Question question = questionRepository.findById(payload.getQuestionId())
                .orElseThrow(() -> new EntityNotFoundException("Question not found with id: " + payload.getQuestionId()));
        answerOptionMapper.updateEntity(payload, question, answerOption);
        return answerOptionMapper.toDto(answerOptionRepository.save(answerOption));
    }

    @Override
    @Transactional
    public void delete(String id) {
        UUID uuid = UUID.fromString(id);
        if (!answerOptionRepository.existsById(uuid)) {
            throw new EntityNotFoundException("AnswerOption not found with id: " + id);
        }
        answerOptionRepository.deleteById(uuid);
    }
}
