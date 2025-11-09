package ru.klimov.ormframeworktask.dto;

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
public class QuizDto {

    private UUID id;

    private UUID moduleId;

    private String title;

    private Integer timeLimit;

    private List<UUID> questionIds;

    private List<UUID> submissionIds;
}
