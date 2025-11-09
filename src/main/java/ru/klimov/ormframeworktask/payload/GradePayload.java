package ru.klimov.ormframeworktask.payload;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradePayload {

    @NotNull(message = "{grade.validation.score}")
    private Integer score;

    @NotNull(message = "{grade.validation.feedback}")
    private String feedback;
}
