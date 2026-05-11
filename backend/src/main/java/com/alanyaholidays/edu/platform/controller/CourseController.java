package com.alanyaholidays.edu.platform.controller;

import com.alanyaholidays.edu.platform.dto.CourseDto;
import com.alanyaholidays.edu.platform.entity.Course;
import com.alanyaholidays.edu.platform.entity.User;
import com.alanyaholidays.edu.platform.repository.UserRepository;
import com.alanyaholidays.edu.platform.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<CourseDto>> getAllPublished() {
        return ResponseEntity.ok(courseService.findAllPublished());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseDto> getById(
        @PathVariable UUID id,
        Authentication authentication
    ) {
        UUID userId = extractUserId(authentication);
        return ResponseEntity.ok(courseService.findById(id, userId));
    }

    @GetMapping("/my")
    public ResponseEntity<List<CourseDto>> getMyCourses(Authentication authentication) {
        UUID instructorId = extractUserId(authentication);
        return ResponseEntity.ok(courseService.findByInstructor(instructorId));
    }

    @PostMapping
    public ResponseEntity<Course> create(@RequestBody Course course, Authentication authentication) {
        UUID instructorId = extractUserId(authentication);
        User instructor = userRepository.findById(instructorId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        course.setInstructor(instructor);
        return ResponseEntity.ok(courseService.create(course));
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
