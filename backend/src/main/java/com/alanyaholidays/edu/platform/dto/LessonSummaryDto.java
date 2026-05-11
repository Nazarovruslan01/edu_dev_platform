package com.alanyaholidays.edu.platform.dto;

import java.util.UUID;

public record LessonSummaryDto(
    UUID id,
    String title,
    Integer orderIndex,
    Integer durationMinutes,
    boolean isCompleted
) {}
