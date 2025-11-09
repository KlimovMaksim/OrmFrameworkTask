package ru.klimov.ormframeworktask.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.klimov.ormframeworktask.dto.QuizDto;
import ru.klimov.ormframeworktask.enitty.Module;
import ru.klimov.ormframeworktask.enitty.Question;
import ru.klimov.ormframeworktask.enitty.Quiz;
import ru.klimov.ormframeworktask.enitty.QuizSubmission;
import ru.klimov.ormframeworktask.payload.QuizPayload;

import java.util.List;

@Mapper(componentModel = "spring")
public interface QuizMapper {

    QuizDto toDto(Quiz quiz);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "title", source = "payload.title")
    @Mapping(target = "module", source = "module")
    @Mapping(target = "questions", source = "questions")
    @Mapping(target = "submissions", source = "submissions")
    Quiz toEntity(QuizPayload payload, Module module, List<Question> questions, List<QuizSubmission> submissions);
}
