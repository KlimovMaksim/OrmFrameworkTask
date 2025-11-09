package ru.klimov.ormframeworktask.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Data
public class CourseDto {

    private UUID id;

    @NotBlank(message = "{course.validation.title}")
    private String title;

    private String description;

    @Min(value = 1, message = "{course.validation.duration}")
    private Integer duration;

    @NotBlank(message = "{course.validation.startDate}")
    private LocalDate startDate;

    @NotNull(message = "{course.validation.teacherId}")
    private UUID teacherId;

    @NotNull(message = "{course.validation.categoryId}")
    private UUID categoryId;

    private Set<UUID> tagIds;
}
