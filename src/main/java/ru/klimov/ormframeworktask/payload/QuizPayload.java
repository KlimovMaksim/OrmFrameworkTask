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
public class QuizPayload {

    @NotNull(message = "{quiz.validation.moduleId}")
    private UUID moduleId;

    @NotBlank(message = "{quiz.validation.title}")
    private String title;

    @NotNull(message = "{quiz.validation.timeLimit}")
    private Integer timeLimit;

    private List<UUID> questionIds;

    private List<UUID> submissionIds;
}
