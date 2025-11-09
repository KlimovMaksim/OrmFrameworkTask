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
public class UserDto {

    private UUID id;

    private String name;

    private String email;

    private String role;

    private UUID profileId;

    private List<UUID> courseIds;

    private List<UUID> enrollmentIds;

    private List<UUID> submissionIds;

    private List<UUID> quizSubmissionIds;

    private List<UUID> courseReviewIds;
}
