package ru.klimov.ormframeworktask.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.klimov.ormframeworktask.dto.QuestionDto;
import ru.klimov.ormframeworktask.enitty.AnswerOption;
import ru.klimov.ormframeworktask.enitty.Question;
import ru.klimov.ormframeworktask.enitty.Quiz;
import ru.klimov.ormframeworktask.mapper.QuestionMapper;
import ru.klimov.ormframeworktask.payload.QuestionPayload;
import ru.klimov.ormframeworktask.repository.AnswerOptionRepository;
import ru.klimov.ormframeworktask.repository.QuestionRepository;
import ru.klimov.ormframeworktask.repository.QuizRepository;
import ru.klimov.ormframeworktask.service.QuestionService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;
    private final QuestionMapper questionMapper;
    private final QuizRepository quizRepository;
    private final AnswerOptionRepository answerOptionRepository;

    @Override
    public List<QuestionDto> getAll() {
        return questionRepository.findAll().stream()
                .map(questionMapper::toDto)
                .toList();
    }

    @Override
    public QuestionDto create(QuestionPayload payload) {
        Quiz quiz = quizRepository.findById(payload.getQuizId())
                .orElseThrow(() -> new EntityNotFoundException("Quiz not found with id: " + payload.getQuizId()));

        Question question = questionMapper.toEntity(payload);
        question.setQuiz(quiz);

        if (payload.getAnswerOptionIds() != null && !payload.getAnswerOptionIds().isEmpty()) {
            List<AnswerOption> answerOptions = payload.getAnswerOptionIds().stream()
                    .map(id -> answerOptionRepository.findById(id)
                            .orElseThrow(() -> new EntityNotFoundException("AnswerOption not found with id: " + id)))
                    .toList();
            question.setAnswerOptions(answerOptions);
        }

        return questionMapper.toDto(questionRepository.save(question));
    }

    @Override
    public QuestionDto getById(String id) {
        return questionRepository.findById(UUID.fromString(id))
                .map(questionMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Question not found with id: " + id));
    }

    @Override
    public QuestionDto update(String id, QuestionPayload payload) {
        Question question = questionRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("Question not found with id: " + id));

        Quiz quiz = quizRepository.findById(payload.getQuizId())
                .orElseThrow(() -> new EntityNotFoundException("Quiz not found with id: " + payload.getQuizId()));

        questionMapper.updateEntity(payload, question);
        question.setQuiz(quiz);

        if (payload.getAnswerOptionIds() != null) {
            List<AnswerOption> answerOptions = payload.getAnswerOptionIds().stream()
                    .map(optionId -> answerOptionRepository.findById(optionId)
                            .orElseThrow(() -> new EntityNotFoundException("AnswerOption not found with id: " + optionId)))
                    .toList();
            question.setAnswerOptions(answerOptions);
        }

        return questionMapper.toDto(questionRepository.save(question));
    }

    @Override
    public void delete(String id) {
        if (!questionRepository.existsById(UUID.fromString(id))) {
            throw new EntityNotFoundException("Question not found with id: " + id);
        }
        questionRepository.deleteById(UUID.fromString(id));
    }
}
