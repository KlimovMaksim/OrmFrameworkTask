package ru.klimov.ormframeworktask.service;

import ru.klimov.ormframeworktask.dto.CourseDto;
import ru.klimov.ormframeworktask.payload.CoursePayload;

import java.util.List;

public interface CourseService {
    
    CourseDto createCourse(CoursePayload coursePayload);

    List<CourseDto> getAllCourses();

    CourseDto getCourseById(String id);

    CourseDto updateCourse(String id, CourseDto courseDto);

    void deleteCourse(String id);
}
