package ru.klimov.ormframeworktask.service.impl;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.klimov.ormframeworktask.dto.QuizSubmissionDto;
import ru.klimov.ormframeworktask.enitty.Quiz;
import ru.klimov.ormframeworktask.enitty.QuizSubmission;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.mapper.QuizSubmissionMapper;
import ru.klimov.ormframeworktask.payload.QuizSubmissionPayload;
import ru.klimov.ormframeworktask.repository.QuizRepository;
import ru.klimov.ormframeworktask.repository.QuizSubmissionRepository;
import ru.klimov.ormframeworktask.repository.UserRepository;
import ru.klimov.ormframeworktask.service.QuizSubmissionService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuizSubmissionServiceImpl implements QuizSubmissionService {

    private final QuizSubmissionRepository quizSubmissionRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final QuizSubmissionMapper quizSubmissionMapper;

    @Override
    public List<QuizSubmissionDto> getAll() {
        return quizSubmissionRepository.findAll().stream()
                .map(quizSubmissionMapper::toDto)
                .toList();
    }

    @Override
    public QuizSubmissionDto create(QuizSubmissionPayload payload) {
        Quiz quiz = quizRepository.findById(payload.getQuizId())
                .orElseThrow(() -> new EntityNotFoundException("Quiz not found with id: " + payload.getQuizId()));
        User user = userRepository.findById(payload.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + payload.getUserId()));

        QuizSubmission quizSubmission = quizSubmissionMapper.toEntity(payload, quiz, user);
        return quizSubmissionMapper.toDto(quizSubmissionRepository.save(quizSubmission));
    }

    @Override
    public QuizSubmissionDto getById(String id) {
        return quizSubmissionRepository.findById(UUID.fromString(id))
                .map(quizSubmissionMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("QuizSubmission not found with id: " + id));
    }

    @Override
    public QuizSubmissionDto update(String id, QuizSubmissionPayload payload) {
        QuizSubmission quizSubmission = quizSubmissionRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("QuizSubmission not found with id: " + id));

        Quiz quiz = quizRepository.findById(payload.getQuizId())
                .orElseThrow(() -> new EntityNotFoundException("Quiz not found with id: " + payload.getQuizId()));
        User user = userRepository.findById(payload.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + payload.getUserId()));

        quizSubmission.setScore(payload.getScore());
        quizSubmission.setQuiz(quiz);
        quizSubmission.setUser(user);

        return quizSubmissionMapper.toDto(quizSubmissionRepository.save(quizSubmission));
    }

    @Override
    public void delete(String id) {
        UUID uuid = UUID.fromString(id);
        if (!quizSubmissionRepository.existsById(uuid)) {
            throw new EntityNotFoundException("QuizSubmission not found with id: " + id);
        }
        quizSubmissionRepository.deleteById(uuid);
    }
}
