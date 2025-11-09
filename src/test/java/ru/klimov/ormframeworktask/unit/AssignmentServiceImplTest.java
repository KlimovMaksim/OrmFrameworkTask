package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.klimov.ormframeworktask.dto.AssignmentDto;
import ru.klimov.ormframeworktask.enitty.Assignment;
import ru.klimov.ormframeworktask.enitty.Lesson;
import ru.klimov.ormframeworktask.enitty.Submission;
import ru.klimov.ormframeworktask.mapper.AssignmentMapper;
import ru.klimov.ormframeworktask.payload.AssignmentPayload;
import ru.klimov.ormframeworktask.repository.AssignmentRepository;
import ru.klimov.ormframeworktask.repository.LessonRepository;
import ru.klimov.ormframeworktask.repository.SubmissionRepository;
import ru.klimov.ormframeworktask.service.impl.AssignmentServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceImplTest {

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private AssignmentMapper assignmentMapper;

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private SubmissionRepository submissionRepository;

    @InjectMocks
    private AssignmentServiceImpl assignmentService;

    @Test
    void getAll_ReturnsListOfDtos() {
        // given
        Assignment assignment = new Assignment();
        AssignmentDto dto = new AssignmentDto();
        when(assignmentRepository.findAll()).thenReturn(List.of(assignment));
        when(assignmentMapper.toDto(assignment)).thenReturn(dto);

        // when
        List<AssignmentDto> result = assignmentService.getAll();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(dto, result.get(0));
        verify(assignmentRepository).findAll();
        verify(assignmentMapper).toDto(assignment);
    }

    @Test
    void create_ValidPayload_ReturnsDto() {
        // given
        UUID lessonId = UUID.randomUUID();
        UUID submissionId = UUID.randomUUID();
        AssignmentPayload payload = AssignmentPayload.builder()
                .title("Title")
                .description("Description")
                .dueDate(LocalDate.now())
                .maxScore(100)
                .lessonId(lessonId)
                .submissionIds(List.of(submissionId))
                .build();

        Lesson lesson = new Lesson();
        Submission submission = new Submission();
        Assignment assignment = new Assignment();
        Assignment savedAssignment = new Assignment();
        AssignmentDto expectedDto = new AssignmentDto();

        when(lessonRepository.findById(lessonId)).thenReturn(Optional.of(lesson));
        when(submissionRepository.findById(submissionId)).thenReturn(Optional.of(submission));
        when(assignmentMapper.toEntity(eq(payload), eq(lesson), anyList())).thenReturn(assignment);
        when(assignmentRepository.save(assignment)).thenReturn(savedAssignment);
        when(assignmentMapper.toDto(savedAssignment)).thenReturn(expectedDto);

        // when
        AssignmentDto result = assignmentService.create(payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(lessonRepository).findById(lessonId);
        verify(submissionRepository).findById(submissionId);
        verify(assignmentRepository).save(assignment);
    }

    @Test
    void create_LessonNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID lessonId = UUID.randomUUID();
        AssignmentPayload payload = AssignmentPayload.builder()
                .lessonId(lessonId)
                .build();
        when(lessonRepository.findById(lessonId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> assignmentService.create(payload));
        assertEquals("Lesson not found with id: " + lessonId, exception.getMessage());
        verify(lessonRepository).findById(lessonId);
        verifyNoInteractions(submissionRepository, assignmentMapper, assignmentRepository);
    }

    @Test
    void create_SubmissionNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID lessonId = UUID.randomUUID();
        UUID submissionId = UUID.randomUUID();
        AssignmentPayload payload = AssignmentPayload.builder()
                .lessonId(lessonId)
                .submissionIds(List.of(submissionId))
                .build();

        when(lessonRepository.findById(lessonId)).thenReturn(Optional.of(new Lesson()));
        when(submissionRepository.findById(submissionId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> assignmentService.create(payload));
        assertEquals("Submission not found with id: " + submissionId, exception.getMessage());
        verify(submissionRepository).findById(submissionId);
        verifyNoInteractions(assignmentMapper, assignmentRepository);
    }

    @Test
    void getById_ValidId_ReturnsDto() {
        // given
        UUID id = UUID.randomUUID();
        Assignment assignment = new Assignment();
        AssignmentDto expectedDto = new AssignmentDto();
        when(assignmentRepository.findById(id)).thenReturn(Optional.of(assignment));
        when(assignmentMapper.toDto(assignment)).thenReturn(expectedDto);

        // when
        AssignmentDto result = assignmentService.getById(id.toString());

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(assignmentRepository).findById(id);
    }

    @Test
    void getById_InvalidId_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(assignmentRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> assignmentService.getById(id.toString()));
        assertEquals("Assignment not found with id: " + id, exception.getMessage());
    }

    @Test
    void update_ValidIdAndPayload_ReturnsDto() {
        // given
        UUID id = UUID.randomUUID();
        UUID lessonId = UUID.randomUUID();
        UUID submissionId = UUID.randomUUID();
        AssignmentPayload payload = AssignmentPayload.builder()
                .title("New Title")
                .description("New Description")
                .dueDate(LocalDate.now())
                .maxScore(50)
                .lessonId(lessonId)
                .submissionIds(List.of(submissionId))
                .build();

        Assignment assignment = new Assignment();
        Lesson lesson = new Lesson();
        Submission submission = new Submission();
        Assignment savedAssignment = new Assignment();
        AssignmentDto expectedDto = new AssignmentDto();

        when(assignmentRepository.findById(id)).thenReturn(Optional.of(assignment));
        when(lessonRepository.findById(lessonId)).thenReturn(Optional.of(lesson));
        when(submissionRepository.findById(submissionId)).thenReturn(Optional.of(submission));
        when(assignmentRepository.save(assignment)).thenReturn(savedAssignment);
        when(assignmentMapper.toDto(savedAssignment)).thenReturn(expectedDto);

        // when
        AssignmentDto result = assignmentService.update(id.toString(), payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        assertEquals("New Title", assignment.getTitle());
        assertEquals("New Description", assignment.getDescription());
        assertEquals(lesson, assignment.getLesson());
        verify(assignmentRepository).save(assignment);
    }

    @Test
    void update_AssignmentNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        AssignmentPayload payload = new AssignmentPayload();
        when(assignmentRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> assignmentService.update(id.toString(), payload));
        assertEquals("Assignment not found with id: " + id, exception.getMessage());
    }

    @Test
    void update_LessonNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        UUID lessonId = UUID.randomUUID();
        AssignmentPayload payload = AssignmentPayload.builder()
                .lessonId(lessonId)
                .build();

        when(assignmentRepository.findById(id)).thenReturn(Optional.of(new Assignment()));
        when(lessonRepository.findById(lessonId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> assignmentService.update(id.toString(), payload));
        assertEquals("Lesson not found with id: " + lessonId, exception.getMessage());
    }

    @Test
    void update_SubmissionNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        UUID submissionId = UUID.randomUUID();
        AssignmentPayload payload = AssignmentPayload.builder()
                .submissionIds(List.of(submissionId))
                .build();

        when(assignmentRepository.findById(id)).thenReturn(Optional.of(new Assignment()));
        when(submissionRepository.findById(submissionId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> assignmentService.update(id.toString(), payload));
        assertEquals("Submission not found with id: " + submissionId, exception.getMessage());
    }

    @Test
    void delete_ValidId_DeletesAssignment() {
        // given
        UUID id = UUID.randomUUID();
        when(assignmentRepository.existsById(id)).thenReturn(true);

        // when
        assignmentService.delete(id.toString());

        // then
        verify(assignmentRepository).existsById(id);
        verify(assignmentRepository).deleteById(id);
    }

    @Test
    void delete_InvalidId_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(assignmentRepository.existsById(id)).thenReturn(false);

        // when & then
        assertThrows(EntityNotFoundException.class, () -> assignmentService.delete(id.toString()));
        verify(assignmentRepository, never()).deleteById(any());
    }
}
