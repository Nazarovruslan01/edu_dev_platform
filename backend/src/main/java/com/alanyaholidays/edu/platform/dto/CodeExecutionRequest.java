package com.alanyaholidays.edu.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CodeExecutionRequest(
    @NotBlank @Size(max = 10000) String code,
    String stdin
) {}
