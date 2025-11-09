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
public class ModuleDto {

    private UUID id;

    private String title;

    private Integer orderIndex;

    private String description;

    private UUID courseId;

    private List<UUID> lessonIds;

    private UUID quizId;
}
