package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.klimov.ormframeworktask.dto.LessonDto;
import ru.klimov.ormframeworktask.enitty.Assignment;
import ru.klimov.ormframeworktask.enitty.Lesson;
import ru.klimov.ormframeworktask.enitty.Module;
import ru.klimov.ormframeworktask.mapper.LessonMapper;
import ru.klimov.ormframeworktask.payload.LessonPayload;
import ru.klimov.ormframeworktask.repository.AssignmentRepository;
import ru.klimov.ormframeworktask.repository.LessonRepository;
import ru.klimov.ormframeworktask.repository.ModuleRepository;
import ru.klimov.ormframeworktask.service.impl.LessonServiceImpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LessonServiceImplTest {

    @InjectMocks
    private LessonServiceImpl lessonService;

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private LessonMapper lessonMapper;

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private AssignmentRepository assignmentRepository;

    @Test
    void getAllLessons_returnsListOfLessonDto() {
        // given
        Lesson lesson = new Lesson();
        LessonDto dto = new LessonDto();
        when(lessonRepository.findAll()).thenReturn(List.of(lesson));
        when(lessonMapper.toDto(lesson)).thenReturn(dto);

        // when
        List<LessonDto> result = lessonService.getAllLessons();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(dto, result.get(0));
        verify(lessonRepository, times(1)).findAll();
        verify(lessonMapper, times(1)).toDto(lesson);
    }

    @Test
    void createLesson_validPayload_returnsLessonDto() {
        // given
        UUID moduleId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        LessonPayload payload = LessonPayload.builder()
                .title("Title")
                .content("Content")
                .moduleId(moduleId)
                .assignmentIds(List.of(assignmentId))
                .build();

        Module module = new Module();
        module.setId(moduleId);

        Assignment assignment = new Assignment();
        assignment.setId(assignmentId);

        Lesson lesson = new Lesson();
        Lesson savedLesson = new Lesson();
        LessonDto expectedDto = new LessonDto();

        when(moduleRepository.findById(moduleId)).thenReturn(Optional.of(module));
        when(assignmentRepository.findById(assignmentId)).thenReturn(Optional.of(assignment));
        when(lessonMapper.toEntity(payload, module, List.of(assignment))).thenReturn(lesson);
        when(lessonRepository.save(lesson)).thenReturn(savedLesson);
        when(lessonMapper.toDto(savedLesson)).thenReturn(expectedDto);

        // when
        LessonDto result = lessonService.createLesson(payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(moduleRepository, times(1)).findById(moduleId);
        verify(assignmentRepository, times(1)).findById(assignmentId);
        verify(lessonRepository, times(1)).save(lesson);
    }

    @Test
    void createLesson_moduleNotFound_throwsEntityNotFoundException() {
        // given
        UUID moduleId = UUID.randomUUID();
        LessonPayload payload = LessonPayload.builder()
                .moduleId(moduleId)
                .build();

        when(moduleRepository.findById(moduleId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> lessonService.createLesson(payload));
        assertEquals("Module not found with id: " + moduleId, exception.getMessage());
    }

    @Test
    void createLesson_assignmentNotFound_throwsIEntityNotFoundException() {
        // given
        UUID moduleId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        LessonPayload payload = LessonPayload.builder()
                .moduleId(moduleId)
                .assignmentIds(List.of(assignmentId))
                .build();

        Module module = new Module();
        module.setId(moduleId);

        when(moduleRepository.findById(moduleId)).thenReturn(Optional.of(module));
        when(assignmentRepository.findById(assignmentId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> lessonService.createLesson(payload));
        assertEquals("Assignment not found with id: " + assignmentId, exception.getMessage());
    }

    @Test
    void getById_lessonExists_returnsLessonDto() {
        // given
        UUID lessonId = UUID.randomUUID();
        Lesson lesson = new Lesson();
        LessonDto expectedDto = new LessonDto();

        when(lessonRepository.findById(lessonId)).thenReturn(Optional.of(lesson));
        when(lessonMapper.toDto(lesson)).thenReturn(expectedDto);

        // when
        LessonDto result = lessonService.getById(lessonId.toString());

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(lessonRepository, times(1)).findById(lessonId);
    }

    @Test
    void getById_lessonNotFound_throwsEntityNotFoundException() {
        // given
        UUID lessonId = UUID.randomUUID();
        when(lessonRepository.findById(lessonId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> lessonService.getById(lessonId.toString()));
        assertEquals("Lesson not found with id: " + lessonId, exception.getMessage());
    }

    @Test
    void updateLesson_validPayload_returnsLessonDto() {
        // given
        UUID lessonId = UUID.randomUUID();
        UUID moduleId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        LessonPayload payload = LessonPayload.builder()
                .title("New Title")
                .content("New Content")
                .moduleId(moduleId)
                .assignmentIds(List.of(assignmentId))
                .build();

        Lesson lesson = new Lesson();
        Module module = new Module();
        module.setId(moduleId);
        Assignment assignment = new Assignment();
        assignment.setId(assignmentId);

        Lesson savedLesson = new Lesson();
        LessonDto expectedDto = new LessonDto();

        when(lessonRepository.findById(lessonId)).thenReturn(Optional.of(lesson));
        when(moduleRepository.findById(moduleId)).thenReturn(Optional.of(module));
        when(assignmentRepository.findById(assignmentId)).thenReturn(Optional.of(assignment));
        when(lessonRepository.save(lesson)).thenReturn(savedLesson);
        when(lessonMapper.toDto(savedLesson)).thenReturn(expectedDto);

        // when
        LessonDto result = lessonService.updateLesson(lessonId.toString(), payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        assertEquals("New Title", lesson.getTitle());
        assertEquals("New Content", lesson.getContent());
        assertEquals(module, lesson.getModule());
        assertEquals(List.of(assignment), lesson.getAssignments());
        verify(lessonRepository, times(1)).save(lesson);
    }

    @Test
    void updateLesson_lessonNotFound_throwsEntityNotFoundException() {
        // given
        UUID lessonId = UUID.randomUUID();
        LessonPayload payload = new LessonPayload();
        when(lessonRepository.findById(lessonId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> lessonService.updateLesson(lessonId.toString(), payload));
        assertEquals("Lesson not found with id: " + lessonId, exception.getMessage());
    }

    @Test
    void deleteLesson_lessonExists_deletesLesson() {
        // given
        UUID lessonId = UUID.randomUUID();
        when(lessonRepository.existsById(lessonId)).thenReturn(true);

        // when
        lessonService.deleteLesson(lessonId.toString());

        // then
        verify(lessonRepository, times(1)).existsById(lessonId);
        verify(lessonRepository, times(1)).deleteById(lessonId);
    }

    @Test
    void deleteLesson_lessonNotFound_throwsEntityNotFoundException() {
        // given
        UUID lessonId = UUID.randomUUID();
        when(lessonRepository.existsById(lessonId)).thenReturn(false);

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> lessonService.deleteLesson(lessonId.toString()));
        assertEquals("Lesson not found with id: " + lessonId, exception.getMessage());
        verify(lessonRepository, times(0)).deleteById(any());
    }
}
