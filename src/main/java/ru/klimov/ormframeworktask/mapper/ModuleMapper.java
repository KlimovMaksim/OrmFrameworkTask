package ru.klimov.ormframeworktask.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import ru.klimov.ormframeworktask.dto.ModuleDto;
import ru.klimov.ormframeworktask.enitty.Course;
import ru.klimov.ormframeworktask.enitty.Lesson;
import ru.klimov.ormframeworktask.enitty.Module;
import ru.klimov.ormframeworktask.enitty.Quiz;
import ru.klimov.ormframeworktask.payload.ModulePayload;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ModuleMapper {

    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "quizId", source = "quiz.id")
    @Mapping(target = "lessonIds", source = "lessons", qualifiedByName = "mapLessonsToIds")
    ModuleDto toDto(Module module);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "title", source = "payload.title")
    @Mapping(target = "orderIndex", source = "payload.orderIndex")
    @Mapping(target = "description", source = "payload.description")
    @Mapping(target = "course", source = "course")
    @Mapping(target = "lessons", source = "lessons")
    @Mapping(target = "quiz", source = "quiz")
    Module toEntity(ModulePayload payload, Course course, List<Lesson> lessons, Quiz quiz);

    @Named("mapLessonsToIds")
    default List<UUID> mapLessonsToIds(List<Lesson> lessons) {
        if (lessons == null) {
            return null;
        }
        return lessons.stream()
                .map(Lesson::getId)
                .toList();
    }
}
