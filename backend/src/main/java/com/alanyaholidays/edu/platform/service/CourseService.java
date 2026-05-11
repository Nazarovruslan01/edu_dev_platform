package com.alanyaholidays.edu.platform.service;

import com.alanyaholidays.edu.platform.dto.CourseDto;
import com.alanyaholidays.edu.platform.dto.LessonSummaryDto;
import com.alanyaholidays.edu.platform.entity.Course;
import com.alanyaholidays.edu.platform.entity.Lesson;
import com.alanyaholidays.edu.platform.entity.Progress;
import com.alanyaholidays.edu.platform.entity.User;
import com.alanyaholidays.edu.platform.repository.CourseRepository;
import com.alanyaholidays.edu.platform.repository.ProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final ProgressRepository progressRepository;

    @Transactional(readOnly = true)
    public List<CourseDto> findAllPublished() {
        return courseRepository.findByIsPublishedTrue().stream()
            .map(this::mapToDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public CourseDto findById(UUID id, UUID userId) {
        Course course = courseRepository.findByIdWithLessons(id)
            .orElseThrow(() -> new IllegalArgumentException("Course not found"));

        Map<UUID, Boolean> completedLessons = userId != null
            ? progressRepository.findByUserIdAndCourseId(userId, id).stream()
                .filter(p -> p.getLesson() != null)
                .collect(Collectors.toMap(
                    p -> p.getLesson().getId(),
                    Progress::isCompleted
                ))
            : Map.of();

        return mapToDto(course, completedLessons);
    }

    @Transactional(readOnly = true)
    public List<CourseDto> findByInstructor(UUID instructorId) {
        return courseRepository.findByInstructorId(instructorId).stream()
            .map(this::mapToDto)
            .toList();
    }

    @Transactional
    public Course create(Course course) {
        return courseRepository.save(course);
    }

    private CourseDto mapToDto(Course course) {
        return mapToDto(course, Map.of());
    }

    private CourseDto mapToDto(Course course, Map<UUID, Boolean> completedLessons) {
        String instructorName = course.getInstructor() != null
            ? course.getInstructor().getFirstName() + " " + course.getInstructor().getLastName()
            : "";

        List<LessonSummaryDto> lessonDtos = course.getLessons().stream()
            .map(lesson -> mapLessonToDto(lesson, completedLessons.getOrDefault(lesson.getId(), false)))
            .toList();

        int totalDuration = course.getLessons().stream()
            .mapToInt(Lesson::getDurationMinutes)
            .sum();

        return new CourseDto(
            course.getId(),
            course.getTitle(),
            course.getDescription(),
            course.isPublished(),
            course.getVideoUrl(),
            course.getThumbnailUrl(),
            course.getInstructor() != null ? course.getInstructor().getId() : null,
            instructorName,
            lessonDtos,
            course.getLessons().size(),
            totalDuration
        );
    }

    private LessonSummaryDto mapLessonToDto(Lesson lesson, boolean isCompleted) {
        return new LessonSummaryDto(
            lesson.getId(),
            lesson.getTitle(),
            lesson.getOrderIndex(),
            lesson.getDurationMinutes(),
            isCompleted
        );
    }
}
