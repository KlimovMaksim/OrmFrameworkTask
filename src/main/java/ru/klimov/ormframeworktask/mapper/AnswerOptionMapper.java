package ru.klimov.ormframeworktask.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.klimov.ormframeworktask.dto.AnswerOptionDto;
import ru.klimov.ormframeworktask.enitty.AnswerOption;
import ru.klimov.ormframeworktask.enitty.Question;
import ru.klimov.ormframeworktask.payload.AnswerOptionPayload;

@Mapper(componentModel = "spring")
public interface AnswerOptionMapper {

    @Mapping(target = "questionId", source = "question.id")
    AnswerOptionDto toDto(AnswerOption answerOption);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "question", source = "question")
    @Mapping(target = "text", source = "payload.text")
    AnswerOption toEntity(AnswerOptionPayload payload, Question question);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "question", source = "question")
    @Mapping(target = "text", source = "payload.text")
    void updateEntity(AnswerOptionPayload payload, Question question, @MappingTarget AnswerOption answerOption);
}
