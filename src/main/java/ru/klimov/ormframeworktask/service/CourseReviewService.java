package ru.klimov.ormframeworktask.service;

import jakarta.validation.Valid;
import ru.klimov.ormframeworktask.dto.CourseReviewDto;
import ru.klimov.ormframeworktask.payload.CourseReviewPayload;

import java.util.List;

public interface CourseReviewService {
    List<CourseReviewDto> getAll();

    CourseReviewDto create(@Valid CourseReviewPayload payload);

    CourseReviewDto getById(String id);

    CourseReviewDto update(String id, @Valid CourseReviewPayload payload);

    void delete(String id);
}
