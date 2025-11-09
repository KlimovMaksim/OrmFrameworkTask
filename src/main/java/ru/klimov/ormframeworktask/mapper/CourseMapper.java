package ru.klimov.ormframeworktask.mapper;

import org.mapstruct.*;
import ru.klimov.ormframeworktask.dto.CourseDto;
import ru.klimov.ormframeworktask.enitty.Category;
import ru.klimov.ormframeworktask.enitty.Course;
import ru.klimov.ormframeworktask.enitty.Tag;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.payload.CoursePayload;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CourseMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(
            target = "title",
            source = "coursePayload.title"
    )
    @Mapping(
            target = "description",
            source = "coursePayload.description"
    )
    @Mapping(
            target = "duration",
            source = "coursePayload.duration"
    )
    @Mapping(
            target = "startDate",
            source = "coursePayload.startDate"
    )
    @Mapping(
            target = "teacher",
            source = "teacher"
    )
    @Mapping(
            target = "category",
            source = "category"
    )
    @Mapping(
            target = "tags",
            source = "tags"
    )
    Course toCourse(CoursePayload coursePayload, Category category, User teacher, Set<Tag> tags);

    @Mapping(
            target = "teacherId",
            source = "teacher.id"
    )
    @Mapping(
            target = "categoryId",
            source = "category.id"
    )
    @Mapping(
            target = "tagIds",
            source = "course",
            qualifiedByName = "mapTagsToIds"
    )
    CourseDto toCourseDto(Course course);

    @Named("mapTagsToIds")
    default Set<UUID> mapTagsToIds(Course course) {
        Set<Tag> tags = course.getTags();

        if (tags == null) {
            return null;
        }
        return tags.stream()
                .map(Tag::getId)
                .collect(Collectors.toSet());
    }
}
