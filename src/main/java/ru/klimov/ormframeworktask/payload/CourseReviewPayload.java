package ru.klimov.ormframeworktask.payload;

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
public class CourseReviewPayload {

    @NotNull(message = "{courseReview.validation.rating}")
    private Integer rating;

    private String comment;

    @NotNull(message = "{courseReview.validation.userId}")
    private UUID userId;

    @NotNull(message = "{courseReview.validation.courseId}")
    private UUID courseId;
}
