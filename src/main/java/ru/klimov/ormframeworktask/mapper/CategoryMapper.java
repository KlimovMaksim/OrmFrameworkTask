package ru.klimov.ormframeworktask.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import ru.klimov.ormframeworktask.dto.CategoryDto;
import ru.klimov.ormframeworktask.enitty.Category;
import ru.klimov.ormframeworktask.enitty.Course;
import ru.klimov.ormframeworktask.payload.CategoryPayload;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "courses", source = "courses")
    Category toCategory(CategoryPayload payload, List<Course> courses);

    @Mapping(target = "courseIds", expression = "java(mapCoursesToIds(category.getCourses()))")
    CategoryDto toCategoryDto(Category category);

    default List<UUID> mapCoursesToIds(List<Course> courses) {
        if (courses == null) {
            return null;
        }
        return courses.stream()
                .map(Course::getId)
                .collect(Collectors.toList());
    }
}
