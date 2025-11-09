package ru.klimov.ormframeworktask.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.klimov.ormframeworktask.dto.SubmissionDto;
import ru.klimov.ormframeworktask.enitty.Assignment;
import ru.klimov.ormframeworktask.enitty.Submission;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.payload.SubmissionPayload;

@Mapper(componentModel = "spring")
public interface SubmissionMapper {

    @Mapping(target = "assignmentId", source = "assignment.id")
    @Mapping(target = "userId", source = "user.id")
    SubmissionDto toDto(Submission submission);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "submittedAt", expression = "java(java.time.LocalDate.now())")
    @Mapping(target = "score", ignore = true)
    @Mapping(target = "feedback", ignore = true)
    @Mapping(target = "assignment", source = "assignment")
    @Mapping(target = "user", source = "user")
    @Mapping(target = "content", source = "payload.content")
    Submission toEntity(SubmissionPayload payload, Assignment assignment, User user);
}
