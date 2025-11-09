package ru.klimov.ormframeworktask.payload;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerOptionPayload {

    @NotBlank(message = "{answerOption.validation.text}")
    private String text;

    @NotNull(message = "{answerOption.validation.isCorrect}")
    private Boolean isCorrect;

    @NotNull(message = "{answerOption.validation.questionId}")
    private UUID questionId;
}
