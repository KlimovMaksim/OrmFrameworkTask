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
public class QuestionDto {

    private UUID id;

    private String text;

    private String type;

    private UUID quizId;

    private List<UUID> answerOptionIds;
}
