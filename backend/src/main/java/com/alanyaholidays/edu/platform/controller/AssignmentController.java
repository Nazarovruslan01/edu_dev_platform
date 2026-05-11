package com.alanyaholidays.edu.platform.controller;

import com.alanyaholidays.edu.platform.dto.AssignmentDto;
import com.alanyaholidays.edu.platform.entity.Assignment;
import com.alanyaholidays.edu.platform.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<AssignmentDto>> getByCourse(
        @PathVariable UUID courseId,
        Authentication authentication
    ) {
        UUID userId = extractUserId(authentication);
        return ResponseEntity.ok(assignmentService.findByCourse(courseId, userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssignmentDto> getById(
        @PathVariable UUID id,
        Authentication authentication
    ) {
        UUID userId = extractUserId(authentication);
        return ResponseEntity.ok(assignmentService.findById(id, userId));
    }

    @PostMapping
    public ResponseEntity<Assignment> create(@RequestBody Assignment assignment) {
        return ResponseEntity.ok(assignmentService.create(assignment));
    }

    private UUID extractUserId(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof UUID uuid) {
            return uuid;
        }
        if (principal instanceof String str) {
            try {
                return UUID.fromString(str);
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
        String name = authentication.getName();
        if (name != null) {
            try {
                return UUID.fromString(name);
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
        return null;
    }
}
