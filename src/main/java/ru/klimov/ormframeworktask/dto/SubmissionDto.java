package ru.klimov.ormframeworktask.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionDto {

    private UUID id;

    private LocalDate submittedAt;

    private String content;

    private Integer score;

    private String feedback;

    private UUID assignmentId;

    private UUID userId;
}
