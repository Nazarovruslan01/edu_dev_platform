package com.alanyaholidays.edu.platform.service;

import com.alanyaholidays.edu.platform.dto.AssignmentDto;
import com.alanyaholidays.edu.platform.entity.Assignment;
import com.alanyaholidays.edu.platform.entity.Submission;
import com.alanyaholidays.edu.platform.repository.AssignmentRepository;
import com.alanyaholidays.edu.platform.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;

    @Transactional(readOnly = true)
    public List<AssignmentDto> findByCourse(UUID courseId, UUID userId) {
        return assignmentRepository.findByCourseId(courseId).stream()
            .map(a -> mapToDto(a, userId))
            .toList();
    }

    @Transactional(readOnly = true)
    public AssignmentDto findById(UUID id, UUID userId) {
        Assignment assignment = assignmentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Assignment not found"));
        return mapToDto(assignment, userId);
    }

    @Transactional
    public Assignment create(Assignment assignment) {
        return assignmentRepository.save(assignment);
    }

    private AssignmentDto mapToDto(Assignment assignment, UUID userId) {
        int attemptsUsed = 0;
        String lastStatus = "NOT_STARTED";

        if (userId != null) {
            attemptsUsed = (int) submissionRepository.countByAssignmentIdAndUserId(assignment.getId(), userId);
            lastStatus = submissionRepository.findTopByAssignmentIdAndUserIdOrderByCreatedAtDesc(assignment.getId(), userId)
                .map(s -> s.getStatus().name())
                .orElse("NOT_STARTED");
        }

        return new AssignmentDto(
            assignment.getId(),
            assignment.getTitle(),
            assignment.getDescription(),
            assignment.getInstructions(),
            assignment.getStarterCode(),
            assignment.getMaxAttempts(),
            assignment.getTimeLimitMinutes(),
            assignment.getCourse() != null ? assignment.getCourse().getId() : null,
            assignment.getCourse() != null ? assignment.getCourse().getTitle() : null,
            attemptsUsed,
            lastStatus
        );
    }
}
