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
public class ProfilePayload {

    @NotNull(message = "{profile.validation.userId}")
    private UUID userId;

    @NotNull(message = "{profile.validation.bio}")
    private String bio;

    private String avatarUrl;
}
