package ru.klimov.ormframeworktask.payload;

import jakarta.validation.constraints.NotBlank;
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
public class UserPayload {

    @NotBlank(message = "{user.validation.name}")
    private String name;

    @NotBlank(message = "{user.validation.email}")
    private String email;

    @NotBlank(message = "{user.validation.role}")
    private String role;

    private UUID profileId;
}
