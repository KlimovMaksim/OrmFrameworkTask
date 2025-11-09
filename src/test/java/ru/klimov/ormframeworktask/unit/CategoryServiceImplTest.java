package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.klimov.ormframeworktask.dto.CategoryDto;
import ru.klimov.ormframeworktask.enitty.Category;
import ru.klimov.ormframeworktask.enitty.Course;
import ru.klimov.ormframeworktask.mapper.CategoryMapper;
import ru.klimov.ormframeworktask.payload.CategoryPayload;
import ru.klimov.ormframeworktask.repository.CategoryRepository;
import ru.klimov.ormframeworktask.repository.CourseRepository;
import ru.klimov.ormframeworktask.service.impl.CategoryServiceImpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void findById_CategoryExists_ReturnsCategory() {
        // given
        UUID id = UUID.randomUUID();
        Category category = new Category();
        category.setId(id);
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));

        // when
        Category result = categoryService.findById(id);

        // then
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(categoryRepository).findById(id);
    }

    @Test
    void findById_CategoryDoesNotExist_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> categoryService.findById(id));
        verify(categoryRepository).findById(id);
    }

    @Test
    void getAll_ReturnsListOfDtos() {
        // given
        Category category = new Category();
        CategoryDto dto = new CategoryDto();
        when(categoryRepository.findAll()).thenReturn(List.of(category));
        when(categoryMapper.toCategoryDto(category)).thenReturn(dto);

        // when
        List<CategoryDto> result = categoryService.getAll();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(dto, result.get(0));
        verify(categoryRepository).findAll();
        verify(categoryMapper).toCategoryDto(category);
    }

    @Test
    void create_ValidPayloadWithoutCourses_ReturnsDto() {
        // given
        CategoryPayload payload = CategoryPayload.builder()
                .name("Name")
                .description("Desc")
                .courseIds(null)
                .build();
        Category category = new Category();
        Category savedCategory = new Category();
        CategoryDto expectedDto = new CategoryDto();

        when(categoryMapper.toCategory(eq(payload), anyList())).thenReturn(category);
        when(categoryRepository.save(category)).thenReturn(savedCategory);
        when(categoryMapper.toCategoryDto(savedCategory)).thenReturn(expectedDto);

        // when
        CategoryDto result = categoryService.create(payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(courseRepository, never()).findById(any());
        verify(categoryRepository).save(category);
    }

    @Test
    void create_ValidPayloadWithCourses_ReturnsDto() {
        // given
        UUID courseId = UUID.randomUUID();
        CategoryPayload payload = CategoryPayload.builder()
                .name("Name")
                .description("Desc")
                .courseIds(List.of(courseId))
                .build();
        Course course = new Course();
        Category category = new Category();
        Category savedCategory = new Category();
        CategoryDto expectedDto = new CategoryDto();

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(categoryMapper.toCategory(eq(payload), anyList())).thenReturn(category);
        when(categoryRepository.save(category)).thenReturn(savedCategory);
        when(categoryMapper.toCategoryDto(savedCategory)).thenReturn(expectedDto);

        // when
        CategoryDto result = categoryService.create(payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(courseRepository).findById(courseId);
        verify(categoryRepository).save(category);
    }

    @Test
    void create_CourseNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID courseId = UUID.randomUUID();
        CategoryPayload payload = CategoryPayload.builder()
                .name("Name")
                .description("Desc")
                .courseIds(List.of(courseId))
                .build();
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> categoryService.create(payload));
        verify(courseRepository).findById(courseId);
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void getById_ValidId_ReturnsDto() {
        // given
        UUID id = UUID.randomUUID();
        Category category = new Category();
        CategoryDto expectedDto = new CategoryDto();

        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryMapper.toCategoryDto(category)).thenReturn(expectedDto);

        // when
        CategoryDto result = categoryService.getById(id.toString());

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(categoryRepository).findById(id);
    }

    @Test
    void getById_CategoryNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> categoryService.getById(id.toString()));
        verify(categoryRepository).findById(id);
    }

    @Test
    void update_ValidIdAndPayload_ReturnsDto() {
        // given
        UUID id = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        CategoryPayload payload = CategoryPayload.builder()
                .name("New Name")
                .description("New Desc")
                .courseIds(List.of(courseId))
                .build();
        Category category = new Category();
        Course course = new Course();
        Category savedCategory = new Category();
        CategoryDto expectedDto = new CategoryDto();

        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(categoryRepository.save(category)).thenReturn(savedCategory);
        when(categoryMapper.toCategoryDto(savedCategory)).thenReturn(expectedDto);

        // when
        CategoryDto result = categoryService.update(id.toString(), payload);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        assertEquals("New Name", category.getName());
        assertEquals("New Desc", category.getDescription());
        verify(categoryRepository).findById(id);
        verify(courseRepository).findById(courseId);
        verify(categoryRepository).save(category);
    }

    @Test
    void update_CategoryNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        CategoryPayload payload = CategoryPayload.builder()
                .name("Name")
                .description("Desc")
                .courseIds(null)
                .build();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> categoryService.update(id.toString(), payload));
        verify(categoryRepository).findById(id);
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void delete_ValidId_DeletesCategory() {
        // given
        UUID id = UUID.randomUUID();
        when(categoryRepository.existsById(id)).thenReturn(true);

        // when
        categoryService.delete(id.toString());

        // then
        verify(categoryRepository).existsById(id);
        verify(categoryRepository).deleteById(id);
    }

    @Test
    void delete_CategoryDoesNotExist_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(categoryRepository.existsById(id)).thenReturn(false);

        // when & then
        assertThrows(EntityNotFoundException.class, () -> categoryService.delete(id.toString()));
        verify(categoryRepository).existsById(id);
        verify(categoryRepository, never()).deleteById(any());
    }
}
