package com.alanyaholidays.edu.platform.dto;

import java.util.List;
import java.util.UUID;

public record CourseDto(
    UUID id,
    String title,
    String description,
    boolean isPublished,
    String videoUrl,
    String thumbnailUrl,
    UUID instructorId,
    String instructorName,
    List<LessonSummaryDto> lessons,
    int totalLessons,
    int totalDurationMinutes
) {}
