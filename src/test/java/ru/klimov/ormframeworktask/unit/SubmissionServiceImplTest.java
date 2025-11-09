package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
import ru.klimov.ormframeworktask.service.impl.SubmissionServiceImpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceImplTest {

    @Mock
    private SubmissionRepository submissionRepository;
    @Mock
    private SubmissionMapper submissionMapper;
    @Mock
    private AssignmentRepository assignmentRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SubmissionServiceImpl submissionService;

    @Test
    void getAll_returnsListOfSubmissionDto() {
        // given
        Submission submission = new Submission();
        SubmissionDto dto = new SubmissionDto();
        when(submissionRepository.findAll()).thenReturn(List.of(submission));
        when(submissionMapper.toDto(submission)).thenReturn(dto);

        // when
        List<SubmissionDto> result = submissionService.getAll();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(dto, result.get(0));
        verify(submissionRepository).findAll();
        verify(submissionMapper).toDto(submission);
    }

    @Test
    void create_validPayload_returnsSubmissionDto() {
        // given
        UUID assignmentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        SubmissionPayload payload = SubmissionPayload.builder()
                .assignmentId(assignmentId)
                .userId(userId)
                .content("content")
                .build();

        Assignment assignment = new Assignment();
        User user = new User();
        Submission submission = new Submission();
        Submission savedSubmission = new Submission();
        SubmissionDto expectedDto = new SubmissionDto();

        when(assignmentRepository.findById(assignmentId)).thenReturn(Optional.of(assignment));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(submissionMapper.toEntity(payload, assignment, user)).thenReturn(submission);
        when(submissionRepository.save(submission)).thenReturn(savedSubmission);
        when(submissionMapper.toDto(savedSubmission)).thenReturn(expectedDto);

        // when
        SubmissionDto result = submissionService.create(payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(assignmentRepository).findById(assignmentId);
        verify(userRepository).findById(userId);
        verify(submissionRepository).save(submission);
    }

    @Test
    void create_assignmentNotFound_throwsEntityNotFoundException() {
        // given
        UUID assignmentId = UUID.randomUUID();
        SubmissionPayload payload = SubmissionPayload.builder()
                .assignmentId(assignmentId)
                .build();

        when(assignmentRepository.findById(assignmentId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> submissionService.create(payload));
        assertEquals("Assignment not found with id: " + assignmentId, exception.getMessage());
        verify(assignmentRepository).findById(assignmentId);
        verifyNoInteractions(userRepository, submissionMapper, submissionRepository);
    }

    @Test
    void create_userNotFound_throwsEntityNotFoundException() {
        // given
        UUID assignmentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        SubmissionPayload payload = SubmissionPayload.builder()
                .assignmentId(assignmentId)
                .userId(userId)
                .build();

        Assignment assignment = new Assignment();

        when(assignmentRepository.findById(assignmentId)).thenReturn(Optional.of(assignment));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> submissionService.create(payload));
        assertEquals("User not found with id: " + userId, exception.getMessage());
        verify(assignmentRepository).findById(assignmentId);
        verify(userRepository).findById(userId);
        verifyNoInteractions(submissionMapper, submissionRepository);
    }

    @Test
    void getById_exists_returnsDto() {
        // given
        UUID id = UUID.randomUUID();
        Submission submission = new Submission();
        SubmissionDto dto = new SubmissionDto();

        when(submissionRepository.findById(id)).thenReturn(Optional.of(submission));
        when(submissionMapper.toDto(submission)).thenReturn(dto);

        // when
        SubmissionDto result = submissionService.getById(id.toString());

        // then
        assertNotNull(result);
        assertEquals(dto, result);
        verify(submissionRepository).findById(id);
    }

    @Test
    void getById_notFound_throwsIllegalArgumentException() {
        // given
        UUID id = UUID.randomUUID();
        when(submissionRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> submissionService.getById(id.toString()));
        assertEquals("Submission not found with id: " + id, exception.getMessage());
    }

    @Test
    void getById_invalidUuid_throwsIllegalArgumentException() {
        // when & then
        assertThrows(IllegalArgumentException.class, () -> submissionService.getById("invalid-uuid"));
    }

    @Test
    void update_validPayload_returnsUpdatedDto() {
        // given
        UUID id = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        SubmissionPayload payload = SubmissionPayload.builder()
                .assignmentId(assignmentId)
                .userId(userId)
                .content("new content")
                .build();

        Submission submission = new Submission();
        Assignment assignment = new Assignment();
        User user = new User();
        Submission savedSubmission = new Submission();
        SubmissionDto expectedDto = new SubmissionDto();

        when(submissionRepository.findById(id)).thenReturn(Optional.of(submission));
        when(assignmentRepository.findById(assignmentId)).thenReturn(Optional.of(assignment));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(submissionRepository.save(submission)).thenReturn(savedSubmission);
        when(submissionMapper.toDto(savedSubmission)).thenReturn(expectedDto);

        // when
        SubmissionDto result = submissionService.update(id.toString(), payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(submissionRepository).findById(id);
        verify(assignmentRepository).findById(assignmentId);
        verify(userRepository).findById(userId);
        verify(submissionRepository).save(submission);
        assertEquals("new content", submission.getContent());
        assertEquals(assignment, submission.getAssignment());
        assertEquals(user, submission.getUser());
    }

    @Test
    void update_submissionNotFound_throwsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        SubmissionPayload payload = new SubmissionPayload();

        when(submissionRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> submissionService.update(id.toString(), payload));
    }

    @Test
    void delete_exists_deletes() {
        // given
        UUID id = UUID.randomUUID();
        when(submissionRepository.existsById(id)).thenReturn(true);

        // when
        submissionService.delete(id.toString());

        // then
        verify(submissionRepository).existsById(id);
        verify(submissionRepository).deleteById(id);
    }

    @Test
    void delete_notFound_throwsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(submissionRepository.existsById(id)).thenReturn(false);

        // when & then
        assertThrows(EntityNotFoundException.class, () -> submissionService.delete(id.toString()));
        verify(submissionRepository).existsById(id);
        verify(submissionRepository, never()).deleteById(any());
    }

    @Test
    void grade_exists_updatesGradeAndReturnsDto() {
        // given
        UUID id = UUID.randomUUID();
        GradePayload payload = GradePayload.builder()
                .score(85)
                .feedback("Good job")
                .build();

        Submission submission = new Submission();
        Submission savedSubmission = new Submission();
        SubmissionDto expectedDto = new SubmissionDto();

        when(submissionRepository.findById(id)).thenReturn(Optional.of(submission));
        when(submissionRepository.save(submission)).thenReturn(savedSubmission);
        when(submissionMapper.toDto(savedSubmission)).thenReturn(expectedDto);

        // when
        SubmissionDto result = submissionService.grade(id.toString(), payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        assertEquals(85, submission.getScore());
        assertEquals("Good job", submission.getFeedback());
        verify(submissionRepository).findById(id);
        verify(submissionRepository).save(submission);
    }

    @Test
    void grade_notFound_throwsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        GradePayload payload = new GradePayload();
        when(submissionRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> submissionService.grade(id.toString(), payload));
    }
}
