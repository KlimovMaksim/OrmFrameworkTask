package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
import ru.klimov.ormframeworktask.service.impl.ModuleServiceImpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModuleServiceImplTest {

    @InjectMocks
    private ModuleServiceImpl moduleService;

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private ModuleMapper moduleMapper;

    @Test
    void getAllModules_returnsListOfModuleDto() {
        // given
        Module module = new Module();
        ModuleDto dto = new ModuleDto();
        when(moduleRepository.findAll()).thenReturn(List.of(module));
        when(moduleMapper.toDto(module)).thenReturn(dto);

        // when
        List<ModuleDto> result = moduleService.getAllModules();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(dto, result.get(0));
        verify(moduleRepository, times(1)).findAll();
        verify(moduleMapper, times(1)).toDto(module);
    }

    @Test
    void createModule_validPayload_returnsModuleDto() {
        // given
        UUID courseId = UUID.randomUUID();
        UUID lessonId = UUID.randomUUID();
        UUID quizId = UUID.randomUUID();
        ModulePayload payload = ModulePayload.builder()
                .title("Module Title")
                .orderIndex(1)
                .description("Description")
                .courseId(courseId)
                .lessonIds(List.of(lessonId))
                .quizId(quizId)
                .build();

        Course course = new Course();
        Lesson lesson = new Lesson();
        Quiz quiz = new Quiz();
        Module module = new Module();
        Module savedModule = new Module();
        ModuleDto expectedDto = new ModuleDto();

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(lessonRepository.findById(lessonId)).thenReturn(Optional.of(lesson));
        when(quizRepository.findById(quizId)).thenReturn(Optional.of(quiz));
        when(moduleMapper.toEntity(payload, course, List.of(lesson), quiz)).thenReturn(module);
        when(moduleRepository.save(module)).thenReturn(savedModule);
        when(moduleMapper.toDto(savedModule)).thenReturn(expectedDto);

        // when
        ModuleDto result = moduleService.createModule(payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(courseRepository, times(1)).findById(courseId);
        verify(lessonRepository, times(1)).findById(lessonId);
        verify(quizRepository, times(1)).findById(quizId);
        verify(moduleRepository, times(1)).save(module);
    }

    @Test
    void createModule_courseNotFound_throwsEntityNotFoundException() {
        // given
        UUID courseId = UUID.randomUUID();
        ModulePayload payload = ModulePayload.builder().courseId(courseId).build();
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> moduleService.createModule(payload));
    }

    @Test
    void createModule_lessonNotFound_throwsEntityNotFoundException() {
        // given
        UUID courseId = UUID.randomUUID();
        UUID lessonId = UUID.randomUUID();
        ModulePayload payload = ModulePayload.builder()
                .courseId(courseId)
                .lessonIds(List.of(lessonId))
                .build();
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(new Course()));
        when(lessonRepository.findById(lessonId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> moduleService.createModule(payload));
    }

    @Test
    void createModule_quizNotFound_throwsEntityNotFoundException() {
        // given
        UUID courseId = UUID.randomUUID();
        UUID quizId = UUID.randomUUID();
        ModulePayload payload = ModulePayload.builder()
                .courseId(courseId)
                .quizId(quizId)
                .build();
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(new Course()));
        when(quizRepository.findById(quizId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> moduleService.createModule(payload));
    }

    @Test
    void getModuleById_moduleExists_returnsModuleDto() {
        // given
        UUID moduleId = UUID.randomUUID();
        Module module = new Module();
        ModuleDto dto = new ModuleDto();
        when(moduleRepository.findById(moduleId)).thenReturn(Optional.of(module));
        when(moduleMapper.toDto(module)).thenReturn(dto);

        // when
        ModuleDto result = moduleService.getModuleById(moduleId.toString());

        // then
        assertNotNull(result);
        assertEquals(dto, result);
        verify(moduleRepository, times(1)).findById(moduleId);
    }

    @Test
    void getModuleById_moduleNotFound_throwsEntityNotFoundException() {
        // given
        UUID moduleId = UUID.randomUUID();
        when(moduleRepository.findById(moduleId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> moduleService.getModuleById(moduleId.toString()));
    }

    @Test
    void updateModule_validPayload_returnsModuleDto() {
        // given
        UUID moduleId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UUID lessonId = UUID.randomUUID();
        UUID quizId = UUID.randomUUID();
        ModulePayload payload = ModulePayload.builder()
                .title("Updated Title")
                .orderIndex(2)
                .description("Updated Description")
                .courseId(courseId)
                .lessonIds(List.of(lessonId))
                .quizId(quizId)
                .build();

        Module module = new Module();
        Course course = new Course();
        Lesson lesson = new Lesson();
        Quiz quiz = new Quiz();
        ModuleDto expectedDto = new ModuleDto();

        when(moduleRepository.findById(moduleId)).thenReturn(Optional.of(module));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(lessonRepository.findById(lessonId)).thenReturn(Optional.of(lesson));
        when(quizRepository.findById(quizId)).thenReturn(Optional.of(quiz));
        when(moduleRepository.save(module)).thenReturn(module);
        when(moduleMapper.toDto(module)).thenReturn(expectedDto);

        // when
        ModuleDto result = moduleService.updateModule(moduleId.toString(), payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        assertEquals("Updated Title", module.getTitle());
        assertEquals(2, module.getOrderIndex());
        assertEquals("Updated Description", module.getDescription());
        assertEquals(course, module.getCourse());
        assertEquals(List.of(lesson), module.getLessons());
        assertEquals(quiz, module.getQuiz());
    }

    @Test
    void updateModule_moduleNotFound_throwsEntityNotFoundException() {
        // given
        UUID moduleId = UUID.randomUUID();
        ModulePayload payload = new ModulePayload();
        when(moduleRepository.findById(moduleId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> moduleService.updateModule(moduleId.toString(), payload));
    }

    @Test
    void deleteModule_moduleExists_deletesModule() {
        // given
        UUID moduleId = UUID.randomUUID();
        when(moduleRepository.existsById(moduleId)).thenReturn(true);

        // when
        moduleService.deleteModule(moduleId.toString());

        // then
        verify(moduleRepository, times(1)).existsById(moduleId);
        verify(moduleRepository, times(1)).deleteById(moduleId);
    }

    @Test
    void deleteModule_moduleNotFound_throwsEntityNotFoundException() {
        // given
        UUID moduleId = UUID.randomUUID();
        when(moduleRepository.existsById(moduleId)).thenReturn(false);

        // when & then
        assertThrows(EntityNotFoundException.class, () -> moduleService.deleteModule(moduleId.toString()));
    }
}
