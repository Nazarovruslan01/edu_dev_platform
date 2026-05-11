package com.alanyaholidays.edu.platform.service;

import com.alanyaholidays.edu.platform.dto.CodeExecutionResponse;
import com.alanyaholidays.edu.platform.dto.SubmissionRequest;
import com.alanyaholidays.edu.platform.entity.Assignment;
import com.alanyaholidays.edu.platform.entity.Submission;
import com.alanyaholidays.edu.platform.entity.User;
import com.alanyaholidays.edu.platform.execution.CodeExecutionService;
import com.alanyaholidays.edu.platform.repository.AssignmentRepository;
import com.alanyaholidays.edu.platform.repository.SubmissionRepository;
import com.alanyaholidays.edu.platform.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CodeExecutionService executionService;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private ExecutionProgressService progressService;

    @InjectMocks
    private SubmissionService submissionService;

    private UUID userId;
    private UUID assignmentId;
    private User user;
    private Assignment assignment;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        assignmentId = UUID.randomUUID();
        user = User.builder()
            .id(userId)
            .email("student@example.com")
            .firstName("Student")
            .lastName("User")
            .role(User.Role.STUDENT)
            .build();
        assignment = Assignment.builder()
            .id(assignmentId)
            .title("Test Assignment")
            .expectedOutput("hello")
            .maxAttempts(5)
            .build();
    }

    @Test
    void submit_shouldPassWhenOutputMatchesExpected() {
        SubmissionRequest request = new SubmissionRequest(assignmentId, "code");

        when(assignmentRepository.findById(assignmentId)).thenReturn(Optional.of(assignment));
        when(submissionRepository.countByAssignmentIdAndUserId(assignmentId, userId)).thenReturn(0L);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(executionService.execute(any())).thenReturn(
            new CodeExecutionResponse("SUCCESS", "hello", "", 100L, null)
        );
        when(submissionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Submission result = submissionService.submit(userId, request);

        assertThat(result.getStatus()).isEqualTo(Submission.Status.PASSED);
        assertThat(result.getScore()).isEqualTo(100);
    }

    @Test
    void submit_shouldFailWhenOutputDoesNotMatch() {
        SubmissionRequest request = new SubmissionRequest(assignmentId, "code");

        when(assignmentRepository.findById(assignmentId)).thenReturn(Optional.of(assignment));
        when(submissionRepository.countByAssignmentIdAndUserId(assignmentId, userId)).thenReturn(0L);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(executionService.execute(any())).thenReturn(
            new CodeExecutionResponse("SUCCESS", "wrong", "", 100L, null)
        );
        when(submissionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Submission result = submissionService.submit(userId, request);

        assertThat(result.getStatus()).isEqualTo(Submission.Status.FAILED);
        assertThat(result.getScore()).isEqualTo(0);
    }

    @Test
    void submit_shouldThrowWhenMaxAttemptsExceeded() {
        SubmissionRequest request = new SubmissionRequest(assignmentId, "code");

        when(assignmentRepository.findById(assignmentId)).thenReturn(Optional.of(assignment));
        when(submissionRepository.countByAssignmentIdAndUserId(assignmentId, userId)).thenReturn(5L);

        assertThatThrownBy(() -> submissionService.submit(userId, request))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Maximum attempts exceeded");

        verify(submissionRepository, never()).save(any());
    }

    @Test
    void submit_shouldThrowWhenAssignmentNotFound() {
        SubmissionRequest request = new SubmissionRequest(assignmentId, "code");

        when(assignmentRepository.findById(assignmentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> submissionService.submit(userId, request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Assignment not found");
    }

    @Test
    void submit_shouldThrowWhenUserNotFound() {
        SubmissionRequest request = new SubmissionRequest(assignmentId, "code");

        when(assignmentRepository.findById(assignmentId)).thenReturn(Optional.of(assignment));
        when(submissionRepository.countByAssignmentIdAndUserId(assignmentId, userId)).thenReturn(0L);
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> submissionService.submit(userId, request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("User not found");
    }
}
