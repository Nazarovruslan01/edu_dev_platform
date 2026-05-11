package com.alanyaholidays.edu.platform.service;

import com.alanyaholidays.edu.platform.dto.CourseDto;
import com.alanyaholidays.edu.platform.entity.Course;
import com.alanyaholidays.edu.platform.entity.Lesson;
import com.alanyaholidays.edu.platform.entity.Progress;
import com.alanyaholidays.edu.platform.entity.User;
import com.alanyaholidays.edu.platform.repository.CourseRepository;
import com.alanyaholidays.edu.platform.repository.ProgressRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private ProgressRepository progressRepository;

    @InjectMocks
    private CourseService courseService;

    private UUID courseId;
    private UUID userId;
    private Course course;

    @BeforeEach
    void setUp() {
        courseId = UUID.randomUUID();
        userId = UUID.randomUUID();
        User instructor = User.builder()
            .id(UUID.randomUUID())
            .email("inst@example.com")
            .firstName("Jane")
            .lastName("Doe")
            .build();
        Lesson lesson = Lesson.builder()
            .id(UUID.randomUUID())
            .title("Lesson 1")
            .orderIndex(0)
            .durationMinutes(15)
            .build();
        course = Course.builder()
            .id(courseId)
            .title("Java Basics")
            .description("Learn Java")
            .isPublished(true)
            .instructor(instructor)
            .lessons(List.of(lesson))
            .build();
    }

    @Test
    void findAllPublished_shouldReturnPublishedCourses() {
        when(courseRepository.findByIsPublishedTrue()).thenReturn(List.of(course));

        List<CourseDto> result = courseService.findAllPublished();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).title()).isEqualTo("Java Basics");
        assertThat(result.get(0).lessons()).hasSize(1);
    }

    @Test
    void findById_shouldReturnCourseWithProgress() {
        when(courseRepository.findByIdWithLessons(courseId)).thenReturn(Optional.of(course));
        Progress progress = Progress.builder()
            .lesson(course.getLessons().get(0))
            .isCompleted(true)
            .build();
        when(progressRepository.findByUserIdAndCourseId(userId, courseId)).thenReturn(List.of(progress));

        CourseDto result = courseService.findById(courseId, userId);

        assertThat(result.title()).isEqualTo("Java Basics");
        assertThat(result.lessons().get(0).isCompleted()).isTrue();
    }

    @Test
    void findById_shouldReturnCourseWithoutProgressWhenNoUser() {
        when(courseRepository.findByIdWithLessons(courseId)).thenReturn(Optional.of(course));

        CourseDto result = courseService.findById(courseId, null);

        assertThat(result.lessons().get(0).isCompleted()).isFalse();
    }

    @Test
    void findById_shouldThrowWhenCourseNotFound() {
        when(courseRepository.findByIdWithLessons(courseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.findById(courseId, userId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Course not found");
    }

    @Test
    void findByInstructor_shouldReturnCourses() {
        UUID instructorId = course.getInstructor().getId();
        when(courseRepository.findByInstructorId(instructorId)).thenReturn(List.of(course));

        List<CourseDto> result = courseService.findByInstructor(instructorId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).instructorName()).isEqualTo("Jane Doe");
    }

    @Test
    void create_shouldSaveCourse() {
        when(courseRepository.save(any(Course.class))).thenReturn(course);

        Course result = courseService.create(course);

        assertThat(result.getTitle()).isEqualTo("Java Basics");
        verify(courseRepository).save(course);
    }
}
