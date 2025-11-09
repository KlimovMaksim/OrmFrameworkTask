package ru.klimov.ormframeworktask.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentPayload {

    @NotBlank(message = "{assignment.validation.title}")
    private String title;

    @NotBlank(message = "{assignment.validation.content}")
    private String description;

    @NotNull(message = "{assignment.validation.dueDate}")
    private LocalDate dueDate;

    @NotNull(message = "{assignment.validation.maxScore}")
    private Integer maxScore;

    @NotNull(message = "{assignment.validation.lessonId}")
    private UUID lessonId;

    private List<UUID> submissionIds;
}
