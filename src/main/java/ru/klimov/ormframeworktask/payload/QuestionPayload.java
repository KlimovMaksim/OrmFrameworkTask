package ru.klimov.ormframeworktask.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionPayload {

    @NotBlank(message = "{question.validation.text}")
    private String text;

    @NotBlank(message = "{question.validation.type}")
    private String type;

    @NotNull(message = "{question.validation.score}")
    private UUID quizId;

    private List<UUID> answerOptionIds;
}
