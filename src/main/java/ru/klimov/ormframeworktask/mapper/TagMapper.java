package ru.klimov.ormframeworktask.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import ru.klimov.ormframeworktask.dto.TagDto;
import ru.klimov.ormframeworktask.enitty.Course;
import ru.klimov.ormframeworktask.enitty.Tag;
import ru.klimov.ormframeworktask.payload.TagPayload;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TagMapper {

    @Mapping(target = "courseIds", source = "courses", qualifiedByName = "mapCoursesToIds")
    TagDto toDto(Tag tag);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "name", source = "payload.name")
    @Mapping(target = "courses", source = "courses")
    Tag toEntity(TagPayload payload, Set<Course> courses);

    @Named("mapCoursesToIds")
    default List<UUID> mapCoursesToIds(Set<Course> courses) {
        if (courses == null) {
            return null;
        }
        return courses.stream()
                .map(Course::getId)
                .toList();
    }
}
