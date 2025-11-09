package ru.klimov.ormframeworktask.mapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.klimov.ormframeworktask.dto.QuizSubmissionDto;
import ru.klimov.ormframeworktask.enitty.Quiz;
import ru.klimov.ormframeworktask.enitty.QuizSubmission;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.payload.QuizSubmissionPayload;

@Mapper(componentModel = "spring")
public interface QuizSubmissionMapper {

    @Mapping(target = "quizId", source = "quiz.id")
    @Mapping(target = "userId", source = "user.id")
    QuizSubmissionDto toDto(QuizSubmission quizSubmission);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "score", source = "payload.score")
    @Mapping(target = "quiz", source = "quiz")
    @Mapping(target = "user", source = "user")
    QuizSubmission toEntity(QuizSubmissionPayload payload, Quiz quiz, User user);
}
