package ru.klimov.ormframeworktask.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityNotFoundException;
import ru.klimov.ormframeworktask.dto.CategoryDto;
import ru.klimov.ormframeworktask.enitty.Category;
import ru.klimov.ormframeworktask.enitty.Course;
import ru.klimov.ormframeworktask.payload.CategoryPayload;
import ru.klimov.ormframeworktask.mapper.CategoryMapper;
import ru.klimov.ormframeworktask.repository.CategoryRepository;
import ru.klimov.ormframeworktask.repository.CourseRepository;
import ru.klimov.ormframeworktask.service.CategoryService;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository repository;
    private final CategoryMapper categoryMapper;
    private final CourseRepository courseRepository;

    @Override
    public Category findById(UUID categoryId) {
        return repository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + categoryId));
    }

    @Override
    public List<CategoryDto> getAll() {
        return repository.findAll().stream()
                .map(categoryMapper::toCategoryDto)
                .collect(Collectors.toList());
    }

    @Override
    public CategoryDto create(CategoryPayload payload) {
        List<Course> courses = List.of();
        if (payload.getCourseIds() != null && !payload.getCourseIds().isEmpty()) {
            courses = payload.getCourseIds().stream()
                    .map(courseId -> courseRepository.findById(courseId)
                            .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + courseId)))
                    .collect(Collectors.toList());
        }

        Category category = categoryMapper.toCategory(payload, courses);
        return categoryMapper.toCategoryDto(repository.save(category));
    }

    @Override
    public CategoryDto getById(String id) {
        UUID uuid = UUID.fromString(id);
        return repository.findById(uuid)
                .map(categoryMapper::toCategoryDto)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id));
    }

    @Override
    public CategoryDto update(String id, CategoryPayload payload) {
        UUID uuid = UUID.fromString(id);
        Category category = repository.findById(uuid)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id));

        List<Course> courses = List.of();
        if (payload.getCourseIds() != null && !payload.getCourseIds().isEmpty()) {
            courses = payload.getCourseIds().stream()
                    .map(courseId -> courseRepository.findById(courseId)
                            .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + courseId)))
                    .collect(Collectors.toList());
        }

        category.setName(payload.getName());
        category.setDescription(payload.getDescription());
        category.setCourses(courses);

        return categoryMapper.toCategoryDto(repository.save(category));
    }

    @Override
    public void delete(String id) {
        UUID uuid = UUID.fromString(id);
        if (!repository.existsById(uuid)) {
            throw new EntityNotFoundException("Category not found with id: " + id);
        }
        repository.deleteById(uuid);
    }
}

