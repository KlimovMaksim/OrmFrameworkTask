package ru.klimov.ormframeworktask.enitty.keys;

import jakarta.persistence.Embeddable;
import lombok.Data;

import java.io.Serializable;
import java.util.UUID;

@Data
@Embeddable
public class EnrollmentId implements Serializable {

    private UUID userId;

    private UUID courseId;
}
