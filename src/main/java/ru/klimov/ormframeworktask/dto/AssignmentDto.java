package ru.klimov.ormframeworktask.dto;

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
public class AssignmentDto {

    private UUID id;

    private String title;

    private String description;

    private LocalDate dueDate;

    private Integer maxScore;

    private UUID lessonId;

    private List<UUID> submissionIds;
}
