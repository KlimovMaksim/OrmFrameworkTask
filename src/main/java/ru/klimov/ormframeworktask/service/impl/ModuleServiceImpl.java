package ru.klimov.ormframeworktask.service.impl;
 
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.klimov.ormframeworktask.dto.ModuleDto;
import ru.klimov.ormframeworktask.enitty.Course;
import ru.klimov.ormframeworktask.enitty.Lesson;
import ru.klimov.ormframeworktask.enitty.Module;
import ru.klimov.ormframeworktask.enitty.Quiz;
import ru.klimov.ormframeworktask.mapper.ModuleMapper;
import ru.klimov.ormframeworktask.payload.ModulePayload;
import ru.klimov.ormframeworktask.repository.CourseRepository;
import ru.klimov.ormframeworktask.repository.LessonRepository;
import ru.klimov.ormframeworktask.repository.ModuleRepository;
import ru.klimov.ormframeworktask.repository.QuizRepository;
import ru.klimov.ormframeworktask.service.ModuleService;
 
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ModuleServiceImpl implements ModuleService {
 
    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final QuizRepository quizRepository;
    private final ModuleMapper moduleMapper;
 
    @Override
    public List<ModuleDto> getAllModules() {
        return moduleRepository.findAll().stream()
                .map(moduleMapper::toDto)
                .toList();
    }
 
    @Override
    public ModuleDto createModule(ModulePayload modulePayload) {
        Course course = courseRepository.findById(modulePayload.getCourseId())
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + modulePayload.getCourseId()));
 
        List<Lesson> lessons = null;
        if (modulePayload.getLessonIds() != null && !modulePayload.getLessonIds().isEmpty()) {
            lessons = modulePayload.getLessonIds().stream()
                    .map(lessonId -> lessonRepository.findById(lessonId)
                            .orElseThrow(() -> new EntityNotFoundException("Lesson not found with id: " + lessonId)))
                    .toList();
        }
 
        Quiz quiz = null;
        if (modulePayload.getQuizId() != null) {
            quiz = quizRepository.findById(modulePayload.getQuizId())
                    .orElseThrow(() -> new EntityNotFoundException("Quiz not found with id: " + modulePayload.getQuizId()));
        }
 
        Module module = moduleMapper.toEntity(modulePayload, course, lessons, quiz);
        return moduleMapper.toDto(moduleRepository.save(module));
    }

    @Override
    public ModuleDto getModuleById(String id) {
        Module module = moduleRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("Module not found with id: " + id));
        return moduleMapper.toDto(module);
    }

    @Override
    public ModuleDto updateModule(String id, ModulePayload modulePayload) {
        Module module = moduleRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("Module not found with id: " + id));

        module.setTitle(modulePayload.getTitle());
        module.setOrderIndex(modulePayload.getOrderIndex());
        module.setDescription(modulePayload.getDescription());

        if (modulePayload.getCourseId() != null) {
            Course course = courseRepository.findById(modulePayload.getCourseId())
                    .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + modulePayload.getCourseId()));
            module.setCourse(course);
        }

        if (modulePayload.getLessonIds() != null && !modulePayload.getLessonIds().isEmpty()) {
            List<Lesson> lessons = modulePayload.getLessonIds().stream()
                    .map(lessonId -> lessonRepository.findById(lessonId)
                            .orElseThrow(() -> new EntityNotFoundException("Lesson not found with id: " + lessonId)))
                    .toList();
            module.setLessons(lessons);
        }

        if (modulePayload.getQuizId() != null) {
            Quiz quiz = quizRepository.findById(modulePayload.getQuizId())
                    .orElseThrow(() -> new EntityNotFoundException("Quiz not found with id: " + modulePayload.getQuizId()));
            module.setQuiz(quiz);
        }

        return moduleMapper.toDto(moduleRepository.save(module));
    }

    @Override
    public void deleteModule(String id) {
        UUID moduleId = UUID.fromString(id);
        if (!moduleRepository.existsById(moduleId)) {
            throw new EntityNotFoundException("Module not found with id: " + id);
        }
        moduleRepository.deleteById(moduleId);
    }
}
