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
public class CourseReviewDto {

    private UUID id;

    private Integer rating;

    private String comment;

    private LocalDate createdAt;

    private UUID userId;

    private UUID courseId;
}
