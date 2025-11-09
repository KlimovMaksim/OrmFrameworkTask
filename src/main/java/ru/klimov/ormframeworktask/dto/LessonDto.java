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
public class LessonDto {

    private UUID id;

    private String title;

    private String content;

    private UUID moduleId;

    private List<UUID> assignmentIds;
}
