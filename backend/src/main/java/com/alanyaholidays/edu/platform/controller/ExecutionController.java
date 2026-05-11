package com.alanyaholidays.edu.platform.controller;

import com.alanyaholidays.edu.platform.dto.CodeExecutionRequest;
import com.alanyaholidays.edu.platform.dto.CodeExecutionResponse;
import com.alanyaholidays.edu.platform.execution.CodeExecutionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/execute")
@RequiredArgsConstructor
public class ExecutionController {

    private final CodeExecutionService executionService;

    @PostMapping("/java")
    public ResponseEntity<CodeExecutionResponse> executeJava(@Valid @RequestBody CodeExecutionRequest request) {
        return ResponseEntity.ok(executionService.execute(request));
    }
}
