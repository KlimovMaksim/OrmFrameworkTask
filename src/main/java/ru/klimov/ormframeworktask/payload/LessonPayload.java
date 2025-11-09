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
public class LessonPayload {

    @NotBlank(message = "{lesson.validation.title}")
    private String title;

    @NotBlank(message = "{lesson.validation.content}")
    private String content;

    @NotNull(message = "{lesson.validation.moduleId}")
    private UUID moduleId;

    private List<UUID> assignmentIds;
}
