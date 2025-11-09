package ru.klimov.ormframeworktask.unit;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.klimov.ormframeworktask.dto.TagDto;
import ru.klimov.ormframeworktask.enitty.Course;
import ru.klimov.ormframeworktask.enitty.Tag;
import ru.klimov.ormframeworktask.mapper.TagMapper;
import ru.klimov.ormframeworktask.payload.TagPayload;
import ru.klimov.ormframeworktask.repository.CourseRepository;
import ru.klimov.ormframeworktask.repository.TagRepository;
import ru.klimov.ormframeworktask.service.impl.TagServiceImpl;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TagServiceImplTest {

    @Mock
    private TagRepository tagRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private TagMapper tagMapper;

    @InjectMocks
    private TagServiceImpl tagService;

    @Test
    void findById_tagExists_returnsTag() {
        // given
        UUID id = UUID.randomUUID();
        Tag tag = new Tag();
        tag.setId(id);
        when(tagRepository.findById(id)).thenReturn(Optional.of(tag));

        // when
        Tag result = tagService.findById(id);

        // then
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(tagRepository, times(1)).findById(id);
    }

    @Test
    void findById_tagDoesNotExist_throwsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        when(tagRepository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> tagService.findById(id));
        verify(tagRepository, times(1)).findById(id);
    }

    @Test
    void getById_tagExists_returnsTagDto() {
        // given
        UUID id = UUID.randomUUID();
        Tag tag = new Tag();
        tag.setId(id);
        TagDto tagDto = new TagDto();
        tagDto.setId(id);

        when(tagRepository.findById(id)).thenReturn(Optional.of(tag));
        when(tagMapper.toDto(tag)).thenReturn(tagDto);

        // when
        TagDto result = tagService.getById(id.toString());

        // then
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(tagRepository, times(1)).findById(id);
        verify(tagMapper, times(1)).toDto(tag);
    }

    @Test
    void update_tagExistsAndCoursesExist_returnsUpdatedTagDto() {
        // given
        UUID id = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        TagPayload payload = TagPayload.builder()
                .name("Updated Name")
                .courseIds(List.of(courseId))
                .build();

        Tag tag = new Tag();
        tag.setId(id);
        tag.setName("Old Name");

        Course course = new Course();
        course.setId(courseId);

        Tag savedTag = new Tag();
        savedTag.setId(id);
        savedTag.setName("Updated Name");
        savedTag.setCourses(Set.of(course));

        TagDto expectedDto = new TagDto();
        expectedDto.setId(id);
        expectedDto.setName("Updated Name");

        when(tagRepository.findById(id)).thenReturn(Optional.of(tag));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(tagRepository.save(any(Tag.class))).thenReturn(savedTag);
        when(tagMapper.toDto(savedTag)).thenReturn(expectedDto);

        // when
        TagDto result = tagService.update(id.toString(), payload);

        // then
        assertNotNull(result);
        assertEquals("Updated Name", result.getName());
        verify(tagRepository, times(1)).findById(id);
        verify(courseRepository, times(1)).findById(courseId);
        verify(tagRepository, times(1)).save(tag);
        verify(tagMapper, times(1)).toDto(savedTag);
    }

    @Test
    void update_courseNotFound_throwsEntityNotFoundException() {
        // given
        UUID id = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        TagPayload payload = TagPayload.builder()
                .name("Updated Name")
                .courseIds(List.of(courseId))
                .build();

        Tag tag = new Tag();
        tag.setId(id);

        when(tagRepository.findById(id)).thenReturn(Optional.of(tag));
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> tagService.update(id.toString(), payload));
        verify(courseRepository, times(1)).findById(courseId);
    }

    @Test
    void delete_callsRepository() {
        // given
        UUID id = UUID.randomUUID();

        // when
        tagService.delete(id.toString());

        // then
        verify(tagRepository, times(1)).deleteById(id);
    }

    @Test
    void getAll_returnsListOfTagDto() {
        // given
        Tag tag = new Tag();
        TagDto tagDto = new TagDto();
        when(tagRepository.findAll()).thenReturn(List.of(tag));
        when(tagMapper.toDto(tag)).thenReturn(tagDto);

        // when
        List<TagDto> result = tagService.getAll();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(tagRepository, times(1)).findAll();
        verify(tagMapper, times(1)).toDto(tag);
    }

    @Test
    void create_withCourses_returnsTagDto() {
        // given
        UUID courseId = UUID.randomUUID();
        TagPayload payload = TagPayload.builder()
                .name("New Tag")
                .courseIds(List.of(courseId))
                .build();

        Course course = new Course();
        course.setId(courseId);

        Tag tag = new Tag();
        Tag savedTag = new Tag();
        TagDto expectedDto = new TagDto();

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(tagMapper.toEntity(eq(payload), any())).thenReturn(tag);
        when(tagRepository.save(tag)).thenReturn(savedTag);
        when(tagMapper.toDto(savedTag)).thenReturn(expectedDto);

        // when
        TagDto result = tagService.create(payload);

        // then
        assertNotNull(result);
        verify(courseRepository, times(1)).findById(courseId);
        verify(tagMapper, times(1)).toEntity(eq(payload), any());
        verify(tagRepository, times(1)).save(tag);
    }

    @Test
    void create_withoutCourses_returnsTagDto() {
        // given
        TagPayload payload = TagPayload.builder()
                .name("New Tag")
                .courseIds(Collections.emptyList())
                .build();

        Tag tag = new Tag();
        Tag savedTag = new Tag();
        TagDto expectedDto = new TagDto();

        when(tagMapper.toEntity(eq(payload), eq(null))).thenReturn(tag);
        when(tagRepository.save(tag)).thenReturn(savedTag);
        when(tagMapper.toDto(savedTag)).thenReturn(expectedDto);

        // when
        TagDto result = tagService.create(payload);

        // then
        assertNotNull(result);
        verify(tagMapper, times(1)).toEntity(eq(payload), eq(null));
        verify(tagRepository, times(1)).save(tag);
    }

    @Test
    void create_courseNotFound_throwsEntityNotFoundException() {
        // given
        UUID courseId = UUID.randomUUID();
        TagPayload payload = TagPayload.builder()
                .name("New Tag")
                .courseIds(List.of(courseId))
                .build();

        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> tagService.create(payload));
        verify(courseRepository, times(1)).findById(courseId);
    }
}
