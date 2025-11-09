package ru.klimov.ormframeworktask.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.klimov.ormframeworktask.dto.CourseDto;
import ru.klimov.ormframeworktask.enitty.Category;
import ru.klimov.ormframeworktask.enitty.Course;
import ru.klimov.ormframeworktask.enitty.Tag;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.mapper.CourseMapper;
import ru.klimov.ormframeworktask.payload.CoursePayload;
import ru.klimov.ormframeworktask.repository.CourseRepository;
import ru.klimov.ormframeworktask.service.CourseService;
import ru.klimov.ormframeworktask.service.TagService;
import ru.klimov.ormframeworktask.service.UserService;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.Optional.ofNullable;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository repository;
    private final CategoryServiceImpl categoryService;
    private final UserService userService;
    private final TagService tagService;
    private final CourseMapper mapper;

    @Override
    public CourseDto createCourse(CoursePayload coursePayload) {
        Category category = categoryService.findById(coursePayload.getCategoryId());
        User teacher = userService.findById(coursePayload.getTeacherId());
        Set<Tag> tags = ofNullable(coursePayload.getTagIds())
                .orElseGet(Collections::emptySet)
                .stream()
                .map(tagService::findById)
                .collect(Collectors.toSet());
        Course course = repository.save(mapper.toCourse(coursePayload, category, teacher, tags));
        return mapper.toCourseDto(course);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDto> getAllCourses() {
        return repository.findAll().stream()
                .map(mapper::toCourseDto)
                .collect(Collectors.toList());
    }

    @Override
    public CourseDto getCourseById(String id) {
        Course course = repository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + id));
        return mapper.toCourseDto(course);
    }

    @Override
    public CourseDto updateCourse(String id, CourseDto courseDto) {
        Course course = repository.findById(UUID.fromString(id))
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + id));

        course.setTitle(courseDto.getTitle());
        course.setDescription(courseDto.getDescription());
        course.setDuration(courseDto.getDuration());
        course.setStartDate(courseDto.getStartDate());

        if (courseDto.getCategoryId() != null) {
            Category category = categoryService.findById(courseDto.getCategoryId());
            course.setCategory(category);
        }

        if (courseDto.getTeacherId() != null) {
            User teacher = userService.findById(courseDto.getTeacherId());
            course.setTeacher(teacher);
        }

        if (courseDto.getTagIds() != null) {
            Set<Tag> tags = courseDto.getTagIds().stream()
                    .map(tagService::findById)
                    .collect(Collectors.toSet());
            course.setTags(tags);
        }

        return mapper.toCourseDto(repository.save(course));
    }

    @Override
    public void deleteCourse(String id) {
        UUID courseId = UUID.fromString(id);
        if (!repository.existsById(courseId)) {
            throw new EntityNotFoundException("Course not found with id: " + id);
        }
        repository.deleteById(courseId);
    }
}

