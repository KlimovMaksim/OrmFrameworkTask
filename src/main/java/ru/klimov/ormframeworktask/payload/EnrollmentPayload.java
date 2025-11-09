package ru.klimov.ormframeworktask.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentPayload {

    @NotBlank(message = "{enrollment.validation.courseId}")
    private String courseId;

    @NotBlank(message = "{enrollment.validation.userId}")
    private String userId;
}
