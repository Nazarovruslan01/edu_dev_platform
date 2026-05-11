package com.alanyaholidays.edu.platform.service;

import com.alanyaholidays.edu.platform.dto.AssignmentDto;
import com.alanyaholidays.edu.platform.entity.Assignment;
import com.alanyaholidays.edu.platform.entity.Course;
import com.alanyaholidays.edu.platform.entity.Submission;
import com.alanyaholidays.edu.platform.repository.AssignmentRepository;
import com.alanyaholidays.edu.platform.repository.SubmissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private SubmissionRepository submissionRepository;

    @InjectMocks
    private AssignmentService assignmentService;

    private UUID assignmentId;
    private UUID courseId;
    private UUID userId;
    private Assignment assignment;

    @BeforeEach
    void setUp() {
        assignmentId = UUID.randomUUID();
        courseId = UUID.randomUUID();
        userId = UUID.randomUUID();
        Course course = Course.builder().id(courseId).title("Java 101").build();
        assignment = Assignment.builder()
            .id(assignmentId)
            .title("Hello World")
            .description("Print hello world")
            .instructions("Write a program")
            .starterCode("public class Main {}")
            .maxAttempts(5)
            .timeLimitMinutes(30)
            .course(course)
            .build();
    }

    @Test
    void findByCourse_shouldReturnAssignments() {
        when(assignmentRepository.findByCourseId(courseId)).thenReturn(List.of(assignment));

        List<AssignmentDto> result = assignmentService.findByCourse(courseId, userId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).title()).isEqualTo("Hello World");
        verify(submissionRepository).countByAssignmentIdAndUserId(assignmentId, userId);
    }

    @Test
    void findByCourse_shouldReturnNotStartedWhenNoUser() {
        when(assignmentRepository.findByCourseId(courseId)).thenReturn(List.of(assignment));

        List<AssignmentDto> result = assignmentService.findByCourse(courseId, null);

        assertThat(result.get(0).lastStatus()).isEqualTo("NOT_STARTED");
        assertThat(result.get(0).attemptsUsed()).isEqualTo(0);
    }

    @Test
    void findById_shouldReturnAssignment() {
        when(assignmentRepository.findById(assignmentId)).thenReturn(Optional.of(assignment));
        when(submissionRepository.countByAssignmentIdAndUserId(assignmentId, userId)).thenReturn(2L);
        when(submissionRepository.findTopByAssignmentIdAndUserIdOrderByCreatedAtDesc(assignmentId, userId))
            .thenReturn(Optional.of(Submission.builder().status(Submission.Status.PASSED).build()));

        AssignmentDto result = assignmentService.findById(assignmentId, userId);

        assertThat(result.title()).isEqualTo("Hello World");
        assertThat(result.attemptsUsed()).isEqualTo(2);
        assertThat(result.lastStatus()).isEqualTo("PASSED");
    }

    @Test
    void findById_shouldThrowWhenNotFound() {
        when(assignmentRepository.findById(assignmentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> assignmentService.findById(assignmentId, userId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Assignment not found");
    }

    @Test
    void create_shouldSaveAssignment() {
        when(assignmentRepository.save(any(Assignment.class))).thenReturn(assignment);

        Assignment result = assignmentService.create(assignment);

        assertThat(result.getTitle()).isEqualTo("Hello World");
        verify(assignmentRepository).save(assignment);
    }
}
