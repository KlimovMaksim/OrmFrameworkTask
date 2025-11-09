package ru.klimov.ormframeworktask.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.klimov.ormframeworktask.dto.CourseReviewDto;
import ru.klimov.ormframeworktask.enitty.CourseReview;
import ru.klimov.ormframeworktask.payload.CourseReviewPayload;

@Mapper(componentModel = "spring")
public interface CourseReviewMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "courseId", source = "course.id")
    CourseReviewDto toDto(CourseReview courseReview);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "course", ignore = true)
    CourseReview toEntity(CourseReviewPayload payload);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "course", ignore = true)
    void updateEntityFromPayload(CourseReviewPayload payload, @MappingTarget CourseReview courseReview);
}
