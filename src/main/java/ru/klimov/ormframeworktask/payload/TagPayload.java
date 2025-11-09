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
public class TagPayload {

    @NotBlank(message = "{tag.validation.name}")
    private String name;

    private List<UUID> courseIds;
}
