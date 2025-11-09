package ru.klimov.ormframeworktask.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import ru.klimov.ormframeworktask.dto.LessonDto;
import ru.klimov.ormframeworktask.enitty.Assignment;
import ru.klimov.ormframeworktask.enitty.Lesson;
import ru.klimov.ormframeworktask.enitty.Module;
import ru.klimov.ormframeworktask.payload.LessonPayload;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LessonMapper {

    @Mapping(target = "moduleId", source = "module.id")
    @Mapping(target = "assignmentIds", source = "assignments", qualifiedByName = "mapAssignmentsToIds")
    LessonDto toDto(Lesson lesson);

    @Named("mapAssignmentsToIds")
    default List<UUID> mapAssignmentsToIds(List<Assignment> assignments) {
        if (assignments == null) {
            return null;
        }
        return assignments.stream()
                .map(Assignment::getId)
                .toList();
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "title", source = "payload.title")
    @Mapping(target = "content", source = "payload.content")
    @Mapping(target = "module", source = "module")
    @Mapping(target = "assignments", source = "assignments")
    Lesson toEntity(LessonPayload payload, Module module, List<Assignment> assignments);
}
