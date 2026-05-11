package com.alanyaholidays.edu.platform.dto;

public record CodeExecutionResponse(
    String status,
    String output,
    String errorOutput,
    Long executionTimeMs,
    String compilationError
) {}
