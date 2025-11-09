package ru.klimov.ormframeworktask.payload;

import jakarta.validation.constraints.Min;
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
public class ModulePayload {

    @NotBlank(message = "{module.validation.title}")
    private String title;

    @Min(value = 1, message = "{module.validation.orderIndex}")
    private Integer orderIndex;

    private String description;

    @NotNull(message = "{module.validation.courseId}")
    private UUID courseId;

    private List<UUID> lessonIds;

    private UUID quizId;
}
