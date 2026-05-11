package com.alanyaholidays.edu.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record SubmissionRequest(
    @NotNull UUID assignmentId,
    @NotBlank @Size(max = 10000) String code
) {}
