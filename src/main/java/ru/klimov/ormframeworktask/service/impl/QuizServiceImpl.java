package ru.klimov.ormframeworktask.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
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
import ru.klimov.ormframeworktask.service.QuizService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuizServiceImpl implements QuizService {

    private final QuizRepository quizRepository;
    private final ModuleRepository moduleRepository;
    private final QuestionRepository questionRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;
    private final QuizMapper quizMapper;

    @Override
    public List<QuizDto> getAll() {
        return quizRepository.findAll().stream()
                .map(quizMapper::toDto)
                .toList();
    }

    @Override
    public QuizDto create(QuizPayload payload) {
        Module module = moduleRepository.findById(payload.getModuleId())
                .orElseThrow(() -> new EntityNotFoundException("Module not found with id: " + payload.getModuleId()));

        List<Question> questions = null;
        if (payload.getQuestionIds() != null && !payload.getQuestionIds().isEmpty()) {
            questions = payload.getQuestionIds().stream()
                    .map(id -> questionRepository.findById(id)
                            .orElseThrow(() -> new EntityNotFoundException("Question not found with id: " + id)))
                    .toList();
        }

        List<QuizSubmission> submissions = null;
        if (payload.getSubmissionIds() != null && !payload.getSubmissionIds().isEmpty()) {
            submissions = payload.getSubmissionIds().stream()
                    .map(id -> quizSubmissionRepository.findById(id)
                            .orElseThrow(() -> new EntityNotFoundException("QuizSubmission not found with id: " + id)))
                    .toList();
        }

        Quiz quiz = quizMapper.toEntity(payload, module, questions, submissions);
        return quizMapper.toDto(quizRepository.save(quiz));
    }

    @Override
    public QuizDto getById(String id) {
        Quiz quiz = quizRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("Quiz not found with id: " + id));
        return quizMapper.toDto(quiz);
    }

    @Override
    public QuizDto update(String id, QuizPayload payload) {
        Quiz quiz = quizRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("Quiz not found with id: " + id));

        Module module = moduleRepository.findById(payload.getModuleId())
                .orElseThrow(() -> new EntityNotFoundException("Module not found with id: " + payload.getModuleId()));

        if (payload.getQuestionIds() != null && !payload.getQuestionIds().isEmpty()) {
            List<Question> questions = payload.getQuestionIds().stream()
                    .map(questionId -> questionRepository.findById(questionId)
                            .orElseThrow(() -> new EntityNotFoundException("Question not found with id: " + questionId)))
                    .toList();
            quiz.setQuestions(questions);
        }

        if (payload.getSubmissionIds() != null && !payload.getSubmissionIds().isEmpty()) {
            List<QuizSubmission> submissions = payload.getSubmissionIds().stream()
                    .map(submissionId -> quizSubmissionRepository.findById(submissionId)
                            .orElseThrow(() -> new EntityNotFoundException("QuizSubmission not found with id: " + submissionId)))
                    .toList();
            quiz.setSubmissions(submissions);
        }

        quiz.setTitle(payload.getTitle());
        quiz.setTimeLimit(payload.getTimeLimit());
        quiz.setModule(module);

        return quizMapper.toDto(quizRepository.save(quiz));
    }

    @Override
    public void delete(String id) {
        UUID quizId = UUID.fromString(id);
        if (!quizRepository.existsById(quizId)) {
            throw new EntityNotFoundException("Quiz not found with id: " + id);
        }
        quizRepository.deleteById(quizId);
    }
}
