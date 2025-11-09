package ru.klimov.ormframeworktask.service;

import jakarta.validation.Valid;
import ru.klimov.ormframeworktask.dto.LessonDto;
import ru.klimov.ormframeworktask.payload.LessonPayload;

import java.util.List;

public interface LessonService {

    List<LessonDto> getAllLessons();

    LessonDto createLesson(@Valid LessonPayload payload);

    LessonDto getById(String id);

    LessonDto updateLesson(String id, @Valid LessonPayload payload);

    void deleteLesson(String id);
}
