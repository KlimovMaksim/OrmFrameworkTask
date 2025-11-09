package ru.klimov.ormframeworktask.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.klimov.ormframeworktask.dto.LessonDto;
import ru.klimov.ormframeworktask.enitty.Assignment;
import ru.klimov.ormframeworktask.enitty.Lesson;
import ru.klimov.ormframeworktask.enitty.Module;
import ru.klimov.ormframeworktask.mapper.LessonMapper;
import ru.klimov.ormframeworktask.payload.LessonPayload;
import ru.klimov.ormframeworktask.repository.AssignmentRepository;
import ru.klimov.ormframeworktask.repository.LessonRepository;
import ru.klimov.ormframeworktask.repository.ModuleRepository;
import ru.klimov.ormframeworktask.service.LessonService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LessonServiceImpl implements LessonService {

    private final LessonRepository lessonRepository;
    private final LessonMapper lessonMapper;
    private final ModuleRepository moduleRepository;
    private final AssignmentRepository assignmentRepository;

    @Override
    public List<LessonDto> getAllLessons() {
        return lessonRepository.findAll().stream()
                .map(lessonMapper::toDto)
                .toList();
    }

    @Override
    public LessonDto createLesson(LessonPayload payload) {
        Module module = moduleRepository.findById(payload.getModuleId())
                .orElseThrow(() -> new EntityNotFoundException("Module not found with id: " + payload.getModuleId()));

        List<Assignment> assignments = null;
        if (payload.getAssignmentIds() != null && !payload.getAssignmentIds().isEmpty()) {
            assignments = payload.getAssignmentIds().stream()
                    .map(assignmentId -> assignmentRepository.findById(assignmentId)
                            .orElseThrow(() -> new EntityNotFoundException("Assignment not found with id: " + assignmentId)))
                    .toList();
        }

        Lesson lesson = lessonMapper.toEntity(payload, module, assignments);
        return lessonMapper.toDto(lessonRepository.save(lesson));
    }

    @Override
    public LessonDto getById(String id) {
        Lesson lesson = lessonRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found with id: " + id));
        return lessonMapper.toDto(lesson);
    }

    @Override
    public LessonDto updateLesson(String id, LessonPayload payload) {
        Lesson lesson = lessonRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found with id: " + id));

        lesson.setTitle(payload.getTitle());
        lesson.setContent(payload.getContent());

        if (payload.getModuleId() != null) {
            Module module = moduleRepository.findById(payload.getModuleId())
                    .orElseThrow(() -> new EntityNotFoundException("Module not found with id: " + payload.getModuleId()));
            lesson.setModule(module);
        }

        if (payload.getAssignmentIds() != null && !payload.getAssignmentIds().isEmpty()) {
            List<Assignment> assignments = payload.getAssignmentIds().stream()
                    .map(assignmentId -> assignmentRepository.findById(assignmentId)
                            .orElseThrow(() -> new EntityNotFoundException("Assignment not found with id: " + assignmentId)))
                    .toList();
            lesson.setAssignments(assignments);
        }

        return lessonMapper.toDto(lessonRepository.save(lesson));
    }

    @Override
    public void deleteLesson(String id) {
        UUID lessonId = UUID.fromString(id);
        if (!lessonRepository.existsById(lessonId)) {
            throw new EntityNotFoundException("Lesson not found with id: " + id);
        }
        lessonRepository.deleteById(UUID.fromString(id));
    }
}
