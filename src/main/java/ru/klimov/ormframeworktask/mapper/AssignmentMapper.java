package ru.klimov.ormframeworktask.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import ru.klimov.ormframeworktask.dto.AssignmentDto;
import ru.klimov.ormframeworktask.enitty.Assignment;
import ru.klimov.ormframeworktask.enitty.Lesson;
import ru.klimov.ormframeworktask.enitty.Submission;
import ru.klimov.ormframeworktask.payload.AssignmentPayload;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AssignmentMapper {

    @Mapping(target = "lessonId", source = "lesson.id")
    @Mapping(target = "submissionIds", source = "submissions", qualifiedByName = "mapSubmissionsToIds")
    AssignmentDto toDto(Assignment assignment);

    @Named("mapSubmissionsToIds")
    default List<UUID> mapSubmissionsToIds(List<Submission> submissions) {
        if (submissions == null) {
            return null;
        }
        return submissions.stream()
                .map(Submission::getId)
                .toList();
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "title", source = "payload.title")
    @Mapping(target = "lesson", source = "lesson")
    @Mapping(target = "submissions", source = "submissions")
    Assignment toEntity(AssignmentPayload payload, Lesson lesson, List<Submission> submissions);
}
