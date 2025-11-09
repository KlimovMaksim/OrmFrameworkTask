package ru.klimov.ormframeworktask.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.klimov.ormframeworktask.dto.QuestionDto;
import ru.klimov.ormframeworktask.enitty.AnswerOption;
import ru.klimov.ormframeworktask.enitty.Question;
import ru.klimov.ormframeworktask.payload.QuestionPayload;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface QuestionMapper {

    @Mapping(target = "quizId", source = "quiz.id")
    @Mapping(target = "answerOptionIds", expression = "java(mapAnswerOptionsToIds(question.getAnswerOptions()))")
    QuestionDto toDto(Question question);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "quiz", ignore = true)
    @Mapping(target = "answerOptions", ignore = true)
    Question toEntity(QuestionPayload payload);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "quiz", ignore = true)
    @Mapping(target = "answerOptions", ignore = true)
    void updateEntity(QuestionPayload payload, @MappingTarget Question question);

    default List<UUID> mapAnswerOptionsToIds(List<AnswerOption> answerOptions) {
        if (answerOptions == null) {
            return null;
        }
        return answerOptions.stream()
                .map(AnswerOption::getId)
                .toList();
    }
}
