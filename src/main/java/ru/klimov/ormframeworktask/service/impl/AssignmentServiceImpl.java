package ru.klimov.ormframeworktask.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.klimov.ormframeworktask.dto.AssignmentDto;
import ru.klimov.ormframeworktask.enitty.Assignment;
import ru.klimov.ormframeworktask.enitty.Lesson;
import ru.klimov.ormframeworktask.enitty.Submission;
import ru.klimov.ormframeworktask.mapper.AssignmentMapper;
import ru.klimov.ormframeworktask.payload.AssignmentPayload;
import ru.klimov.ormframeworktask.repository.AssignmentRepository;
import ru.klimov.ormframeworktask.repository.LessonRepository;
import ru.klimov.ormframeworktask.repository.SubmissionRepository;
import ru.klimov.ormframeworktask.service.AssignmentService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentMapper assignmentMapper;
    private final LessonRepository lessonRepository;
    private final SubmissionRepository submissionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentDto> getAll() {
        return assignmentRepository.findAll().stream()
                .map(assignmentMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public AssignmentDto create(AssignmentPayload payload) {
        Lesson lesson = lessonRepository.findById(payload.getLessonId())
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found with id: " + payload.getLessonId()));

        List<Submission> submissions = null;
        if (payload.getSubmissionIds() != null && !payload.getSubmissionIds().isEmpty()) {
            submissions = payload.getSubmissionIds().stream()
                    .map(submissionId -> submissionRepository.findById(submissionId)
                            .orElseThrow(() -> new EntityNotFoundException("Submission not found with id: " + submissionId)))
                    .toList();
        }

        Assignment assignment = assignmentMapper.toEntity(payload, lesson, submissions);
        return assignmentMapper.toDto(assignmentRepository.save(assignment));
    }

    @Override
    @Transactional(readOnly = true)
    public AssignmentDto getById(String id) {
        Assignment assignment = assignmentRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("Assignment not found with id: " + id));
        return assignmentMapper.toDto(assignment);
    }

    @Override
    @Transactional
    public AssignmentDto update(String id, AssignmentPayload payload) {
        Assignment assignment = assignmentRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("Assignment not found with id: " + id));

        assignment.setTitle(payload.getTitle());
        assignment.setDescription(payload.getDescription());
        assignment.setDueDate(payload.getDueDate());
        assignment.setMaxScore(payload.getMaxScore());

        if (payload.getLessonId() != null) {
            Lesson lesson = lessonRepository.findById(payload.getLessonId())
                    .orElseThrow(() -> new EntityNotFoundException("Lesson not found with id: " + payload.getLessonId()));
            assignment.setLesson(lesson);
        }

        if (payload.getSubmissionIds() != null) {
            List<Submission> submissions = payload.getSubmissionIds().stream()
                    .map(submissionId -> submissionRepository.findById(submissionId)
                            .orElseThrow(() -> new EntityNotFoundException("Submission not found with id: " + submissionId)))
                    .toList();
            assignment.setSubmissions(submissions);
        }

        return assignmentMapper.toDto(assignmentRepository.save(assignment));
    }

    @Override
    @Transactional
    public void delete(String id) {
        UUID assignmentId = UUID.fromString(id);
        if (!assignmentRepository.existsById(assignmentId)) {
            throw new EntityNotFoundException("Assignment not found with id: " + id);
        }
        assignmentRepository.deleteById(assignmentId);
    }
}
