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
public class SubmissionPayload {

    @NotBlank(message = "{submission.validation.content}")
    private String content;

    @NotNull(message = "{submission.validation.assignmentId}")
    private UUID assignmentId;

    @NotNull(message = "{submission.validation.userId}")
    private UUID userId;
}
