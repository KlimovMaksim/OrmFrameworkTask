package ru.klimov.ormframeworktask.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.klimov.ormframeworktask.dto.SubmissionDto;
import ru.klimov.ormframeworktask.enitty.Assignment;
import ru.klimov.ormframeworktask.enitty.Submission;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.mapper.SubmissionMapper;
import ru.klimov.ormframeworktask.payload.GradePayload;
import ru.klimov.ormframeworktask.payload.SubmissionPayload;
import ru.klimov.ormframeworktask.repository.AssignmentRepository;
import ru.klimov.ormframeworktask.repository.SubmissionRepository;
import ru.klimov.ormframeworktask.repository.UserRepository;
import ru.klimov.ormframeworktask.service.SubmissionService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final SubmissionMapper submissionMapper;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionDto> getAll() {
        return submissionRepository.findAll().stream().map(submissionMapper::toDto).toList();
    }

    @Override
    @Transactional
    public SubmissionDto create(SubmissionPayload payload) {
        Assignment assignment = assignmentRepository.findById(payload.getAssignmentId()).orElseThrow(() -> new EntityNotFoundException("Assignment not found with id: " + payload.getAssignmentId()));

        User user = userRepository.findById(payload.getUserId()).orElseThrow(() -> new EntityNotFoundException("User not found with id: " + payload.getUserId()));

        Submission submission = submissionMapper.toEntity(payload, assignment, user);
        return submissionMapper.toDto(submissionRepository.save(submission));
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissionDto getById(String id) {
        return submissionRepository.findById(UUID.fromString(id)).map(submissionMapper::toDto).orElseThrow(() -> new IllegalArgumentException("Submission not found with id: " + id));
    }

    @Override
    @Transactional
    public SubmissionDto update(String id, SubmissionPayload payload) {
        Submission submission = submissionRepository.findById(UUID.fromString(id)).orElseThrow(() -> new EntityNotFoundException("Submission not found with id: " + id));

        Assignment assignment = assignmentRepository.findById(payload.getAssignmentId()).orElseThrow(() -> new EntityNotFoundException("Assignment not found with id: " + payload.getAssignmentId()));

        User user = userRepository.findById(payload.getUserId()).orElseThrow(() -> new EntityNotFoundException("User not found with id: " + payload.getUserId()));

        submission.setContent(payload.getContent());
        submission.setAssignment(assignment);
        submission.setUser(user);

        return submissionMapper.toDto(submissionRepository.save(submission));
    }

    @Override
    @Transactional
    public void delete(String id) {
        UUID submissionId = UUID.fromString(id);
        if (!submissionRepository.existsById(submissionId)) {
            throw new EntityNotFoundException("Submission not found with id: " + id);
        }
        submissionRepository.deleteById(submissionId);
    }

    @Override
    public SubmissionDto grade(String id, GradePayload payload) {
        Submission submission = submissionRepository.findById(UUID.fromString(id)).orElseThrow(() -> new EntityNotFoundException("Submission not found with id: " + id));

        submission.setScore(payload.getScore());
        submission.setFeedback(payload.getFeedback());

        return submissionMapper.toDto(submissionRepository.save(submission));
    }
}
