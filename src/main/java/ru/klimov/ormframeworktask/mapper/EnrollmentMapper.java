package ru.klimov.ormframeworktask.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.klimov.ormframeworktask.dto.EnrollmentDto;
import ru.klimov.ormframeworktask.enitty.Enrollment;

@Mapper(componentModel = "spring")
public interface EnrollmentMapper {

    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "userId", source = "user.id")
    EnrollmentDto toDto(Enrollment enrollment);
}
