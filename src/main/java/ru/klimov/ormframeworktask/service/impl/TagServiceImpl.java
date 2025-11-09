package ru.klimov.ormframeworktask.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.klimov.ormframeworktask.dto.TagDto;
import ru.klimov.ormframeworktask.enitty.Course;
import ru.klimov.ormframeworktask.enitty.Tag;
import ru.klimov.ormframeworktask.mapper.TagMapper;
import ru.klimov.ormframeworktask.payload.TagPayload;
import ru.klimov.ormframeworktask.repository.CourseRepository;
import ru.klimov.ormframeworktask.repository.TagRepository;
import ru.klimov.ormframeworktask.service.TagService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;
    private final CourseRepository courseRepository;
    private final TagMapper tagMapper;

    @Override
    public Tag findById(UUID id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tag not found with id: " + id));
    }

    @Override
    public TagDto getById(String id) {
        return tagMapper.toDto(this.findById(UUID.fromString(id)));
    }

    @Override
    public TagDto update(String id, TagPayload tagPayload) {
        Tag tag = this.findById(UUID.fromString(id));

        if (tagPayload.getCourseIds() != null && !tagPayload.getCourseIds().isEmpty()) {
            List<Course> coursesList = tagPayload.getCourseIds().stream()
                    .map(uuid -> courseRepository.findById(uuid)
                            .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + uuid)))
                    .toList();
            Set<Course> coursesSet = new HashSet<>(coursesList);
            tag.setCourses(coursesSet);
        }

        tag.setName(tagPayload.getName());
        return tagMapper.toDto(tagRepository.save(tag));
    }

    @Override
    public void delete(String id) {
        tagRepository.deleteById(UUID.fromString(id));
    }

    @Override
    public List<TagDto> getAll() {
        return tagRepository.findAll().stream()
                .map(tagMapper::toDto)
                .toList();
    }

    @Override
    public TagDto create(TagPayload tagPayload) {
        Set<Course> coursesSet = null;
        if (tagPayload.getCourseIds() != null && !tagPayload.getCourseIds().isEmpty()) {
            List<Course> coursesList = tagPayload.getCourseIds().stream()
                    .map(uuid -> courseRepository.findById(uuid)
                            .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + uuid)))
                    .toList();
            coursesSet = new HashSet<>(coursesList);

        }
        Tag tag = tagMapper.toEntity(tagPayload, coursesSet);
        return tagMapper.toDto(tagRepository.save(tag));
    }
}
