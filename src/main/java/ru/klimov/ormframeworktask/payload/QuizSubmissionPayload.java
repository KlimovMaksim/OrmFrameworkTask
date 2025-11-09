package ru.klimov.ormframeworktask.payload;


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
public class QuizSubmissionPayload {

    @NotNull(message = "{quizSubmission.validation.score}")
    private Integer score;

    @NotNull(message = "{quizSubmission.validation.quizId}")
    private UUID quizId;

    @NotNull(message = "{quizSubmission.validation.userId}")
    private UUID userId;
}
