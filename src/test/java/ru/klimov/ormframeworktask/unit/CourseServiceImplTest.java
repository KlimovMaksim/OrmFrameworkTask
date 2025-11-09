package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.klimov.ormframeworktask.dto.CourseDto;
import ru.klimov.ormframeworktask.enitty.Category;
import ru.klimov.ormframeworktask.enitty.Course;
import ru.klimov.ormframeworktask.enitty.Tag;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.enitty.enums.Role;
import ru.klimov.ormframeworktask.mapper.CourseMapper;
import ru.klimov.ormframeworktask.payload.CoursePayload;
import ru.klimov.ormframeworktask.repository.CourseRepository;
import ru.klimov.ormframeworktask.service.TagService;
import ru.klimov.ormframeworktask.service.UserService;
import ru.klimov.ormframeworktask.service.impl.CategoryServiceImpl;
import ru.klimov.ormframeworktask.service.impl.CourseServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceImplTest {

    @InjectMocks
    private CourseServiceImpl courseService;
    @Mock
    private CourseRepository repository;
    @Mock
    private CategoryServiceImpl categoryService;
    @Mock
    private UserService userService;
    @Mock
    private TagService tagService;
    @Mock
    private CourseMapper mapper;

    @Test
    void createCourse_validCoursePayload_returnsCourseDto() {
        // given
        UUID categoryId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        UUID tagId1 = UUID.randomUUID();
        UUID tagId2 = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        CoursePayload payload = new CoursePayload();
        payload.setTitle("Test Course");
        payload.setDescription("Test Description");
        payload.setDuration(30);
        payload.setStartDate(LocalDate.now());
        payload.setTeacherId(teacherId);
        payload.setCategoryId(categoryId);
        payload.setTagIds(Set.of(tagId1, tagId2));

        Category mockCategory = new Category();
        mockCategory.setId(categoryId);
        mockCategory.setName("Programming");

        User mockTeacher = new User();
        mockTeacher.setId(teacherId);
        mockTeacher.setName("John Doe");
        mockTeacher.setEmail("john@example.com");
        mockTeacher.setRole(Role.TEACHER);

        Tag mockTag1 = new Tag();
        mockTag1.setId(tagId1);
        mockTag1.setName("Java");

        Tag mockTag2 = new Tag();
        mockTag2.setId(tagId2);
        mockTag2.setName("Spring");

        Set<Tag> mockTags = Set.of(mockTag1, mockTag2);

        Course mockCourse = new Course();
        mockCourse.setId(courseId);
        mockCourse.setTitle("Test Course");
        mockCourse.setTeacher(mockTeacher);
        mockCourse.setCategory(mockCategory);
        mockCourse.setTags(mockTags);

        CourseDto expectedDto = new CourseDto();
        expectedDto.setId(courseId);
        expectedDto.setTitle("Test Course");
        expectedDto.setTeacherId(teacherId);
        expectedDto.setCategoryId(categoryId);
        expectedDto.setTagIds(Set.of(tagId1, tagId2));

        when(categoryService.findById(categoryId)).thenReturn(mockCategory);
        when(userService.findById(teacherId)).thenReturn(mockTeacher);
        when(tagService.findById(tagId1)).thenReturn(mockTag1);
        when(tagService.findById(tagId2)).thenReturn(mockTag2);
        when(mapper.toCourse(payload, mockCategory, mockTeacher, mockTags)).thenReturn(mockCourse);
        when(repository.save(any(Course.class))).thenReturn(mockCourse);
        when(mapper.toCourseDto(mockCourse)).thenReturn(expectedDto);

        // when
        CourseDto result = courseService.createCourse(payload);

        // then
        assertNotNull(result);
        assertEquals(courseId, result.getId());
        assertEquals("Test Course", result.getTitle());
        assertEquals(teacherId, result.getTeacherId());
        assertEquals(categoryId, result.getCategoryId());
        assertEquals(2, result.getTagIds().size());
        assertTrue(result.getTagIds().contains(tagId1));
        assertTrue(result.getTagIds().contains(tagId2));

        verify(categoryService, times(1)).findById(categoryId);
        verify(userService, times(1)).findById(teacherId);
        verify(tagService, times(1)).findById(tagId1);
        verify(tagService, times(1)).findById(tagId2);
        verify(mapper, times(1)).toCourse(payload, mockCategory, mockTeacher, mockTags);
        verify(repository, times(1)).save(mockCourse);
        verify(mapper, times(1)).toCourseDto(mockCourse);
    }

    @Test
    void getAllCourses_returnsListOfCourseDto() {
        // given
        Course course = new Course();
        CourseDto dto = new CourseDto();
        when(repository.findAll()).thenReturn(List.of(course));
        when(mapper.toCourseDto(course)).thenReturn(dto);

        // when
        List<CourseDto> result = courseService.getAllCourses();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(dto, result.get(0));
        verify(repository).findAll();
    }

    @Test
    void getCourseById_CourseExists_ReturnsCourseDto() {
        // given
        UUID id = UUID.randomUUID();
        Course course = new Course();
        CourseDto expectedDto = new CourseDto();
        when(repository.findById(id)).thenReturn(Optional.of(course));
        when(mapper.toCourseDto(course)).thenReturn(expectedDto);

        // when
        CourseDto result = courseService.getCourseById(id.toString());

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        verify(repository).findById(id);
    }

    @Test
    void getCourseById_CourseNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> courseService.getCourseById(id.toString()));
        verify(repository).findById(id);
    }

    @Test
    void updateCourse_FullUpdate_ReturnsUpdatedCourseDto() {
        // given
        UUID id = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        UUID tagId = UUID.randomUUID();

        CourseDto updateDto = new CourseDto();
        updateDto.setTitle("New Title");
        updateDto.setDescription("New Desc");
        updateDto.setDuration(10);
        updateDto.setStartDate(LocalDate.now());
        updateDto.setCategoryId(categoryId);
        updateDto.setTeacherId(teacherId);
        updateDto.setTagIds(Set.of(tagId));

        Course existingCourse = new Course();
        Category newCategory = new Category();
        User newTeacher = new User();
        Tag newTag = new Tag();
        Course savedCourse = new Course();
        CourseDto expectedDto = new CourseDto();

        when(repository.findById(id)).thenReturn(Optional.of(existingCourse));
        when(categoryService.findById(categoryId)).thenReturn(newCategory);
        when(userService.findById(teacherId)).thenReturn(newTeacher);
        when(tagService.findById(tagId)).thenReturn(newTag);
        when(repository.save(existingCourse)).thenReturn(savedCourse);
        when(mapper.toCourseDto(savedCourse)).thenReturn(expectedDto);

        // when
        CourseDto result = courseService.updateCourse(id.toString(), updateDto);

        // then
        assertNotNull(result);
        assertEquals(expectedDto, result);
        assertEquals("New Title", existingCourse.getTitle());
        assertEquals(newCategory, existingCourse.getCategory());
        assertEquals(newTeacher, existingCourse.getTeacher());
        verify(repository).save(existingCourse);
    }

    @Test
    void deleteCourse_CourseExists_DeletesCourse() {
        // given
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(true);

        // when
        courseService.deleteCourse(id.toString());

        // then
        verify(repository).existsById(id);
        verify(repository).deleteById(id);
    }

    @Test
    void deleteCourse_CourseNotFound_ThrowsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(false);

        // when & then
        assertThrows(EntityNotFoundException.class, () -> courseService.deleteCourse(id.toString()));
        verify(repository).existsById(id);
        verify(repository, never()).deleteById(id);
    }

    @Test
    void createCourse_CategoryNotFound_ThrowsException() {
        // given
        UUID categoryId = UUID.randomUUID();
        CoursePayload payload = new CoursePayload();
        payload.setCategoryId(categoryId);

        when(categoryService.findById(categoryId)).thenThrow(new EntityNotFoundException());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> courseService.createCourse(payload));
        verify(userService, never()).findById(any());
        verify(repository, never()).save(any());
    }

    @Test
    void updateCourse_PartialUpdate_ReturnsUpdatedCourseDto() {
        // given
        UUID id = UUID.randomUUID();
        CourseDto updateDto = new CourseDto();
        updateDto.setTitle("Partial Title");

        Course existingCourse = new Course();
        existingCourse.setTitle("Old Title");

        when(repository.findById(id)).thenReturn(Optional.of(existingCourse));
        when(repository.save(existingCourse)).thenReturn(existingCourse);
        when(mapper.toCourseDto(existingCourse)).thenReturn(new CourseDto());

        // when
        courseService.updateCourse(id.toString(), updateDto);

        // then
        assertEquals("Partial Title", existingCourse.getTitle());
        verify(categoryService, never()).findById(any());
        verify(userService, never()).findById(any());
        verify(tagService, never()).findById(any());
    }
}
