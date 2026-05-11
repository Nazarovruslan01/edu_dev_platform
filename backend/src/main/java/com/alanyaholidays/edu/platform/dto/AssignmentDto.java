package com.alanyaholidays.edu.platform.dto;

import java.util.UUID;

public record AssignmentDto(
    UUID id,
    String title,
    String description,
    String instructions,
    String starterCode,
    Integer maxAttempts,
    Integer timeLimitMinutes,
    UUID courseId,
    String courseTitle,
    int attemptsUsed,
    String lastStatus
) {}
