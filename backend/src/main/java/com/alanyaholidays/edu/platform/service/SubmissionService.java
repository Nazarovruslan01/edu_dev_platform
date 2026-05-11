package com.alanyaholidays.edu.platform.service;

import com.alanyaholidays.edu.platform.dto.CodeExecutionRequest;
import com.alanyaholidays.edu.platform.dto.CodeExecutionResponse;
import com.alanyaholidays.edu.platform.dto.ExecutionProgressMessage;
import com.alanyaholidays.edu.platform.dto.SubmissionRequest;
import com.alanyaholidays.edu.platform.dto.TestCase;
import com.alanyaholidays.edu.platform.entity.Assignment;
import com.alanyaholidays.edu.platform.entity.Submission;
import com.alanyaholidays.edu.platform.entity.User;
import com.alanyaholidays.edu.platform.execution.CodeExecutionService;
import com.alanyaholidays.edu.platform.repository.AssignmentRepository;
import com.alanyaholidays.edu.platform.repository.SubmissionRepository;
import com.alanyaholidays.edu.platform.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final CodeExecutionService executionService;
    private final ObjectMapper objectMapper;
    private final ExecutionProgressService progressService;

    @Transactional
    public Submission submit(UUID userId, SubmissionRequest request) {
        Assignment assignment = assignmentRepository.findById(request.assignmentId())
            .orElseThrow(() -> new IllegalArgumentException("Assignment not found"));

        long attemptCount = submissionRepository.countByAssignmentIdAndUserId(assignment.getId(), userId);
        if (attemptCount >= assignment.getMaxAttempts()) {
            throw new IllegalStateException("Maximum attempts exceeded");
        }

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Submission submission = Submission.builder()
            .assignment(assignment)
            .user(user)
            .code(request.code())
            .status(Submission.Status.RUNNING)
            .build();

        submission = submissionRepository.save(submission);

        List<TestCaseResult> testResults = runTests(userId, assignment, request.code());
        boolean allPassed = testResults.stream().allMatch(TestCaseResult::passed);

        StringBuilder outputBuilder = new StringBuilder();
        StringBuilder errorBuilder = new StringBuilder();
        for (TestCaseResult result : testResults) {
            if (result.actualOutput() != null && !result.actualOutput().isBlank()) {
                outputBuilder.append(result.actualOutput()).append("\n");
            }
            if (result.errorOutput() != null && !result.errorOutput().isBlank()) {
                errorBuilder.append(result.errorOutput()).append("\n");
            }
        }

        submission.setOutput(outputBuilder.toString().trim());
        submission.setErrorOutput(errorBuilder.toString().trim());
        submission.setStatus(allPassed ? Submission.Status.PASSED : Submission.Status.FAILED);
        submission.setScore(calculateScore(testResults));
        submission.setFeedback(buildFeedback(testResults));

        Submission saved = submissionRepository.save(submission);

        int passedCount = (int) testResults.stream().filter(TestCaseResult::passed).count();
        progressService.sendProgress(userId, ExecutionProgressMessage.finished(
            assignment.getId().toString(), testResults.size(), passedCount, saved.getFeedback()
        ));

        return saved;
    }

    private List<TestCaseResult> runTests(UUID userId, Assignment assignment, String code) {
        List<TestCase> testCases = parseTestCases(assignment.getTestCases());
        if (testCases.isEmpty()) {
            var execResult = executionService.execute(new CodeExecutionRequest(code, null));
            boolean passed = checkSingleOutput(assignment, execResult);
            return List.of(new TestCaseResult(
                "Default", null, null, execResult.output(), execResult.errorOutput(), passed
            ));
        }

        progressService.sendProgress(userId, ExecutionProgressMessage.started(
            assignment.getId().toString(), testCases.size()
        ));

        List<TestCaseResult> results = new ArrayList<>();
        for (int i = 0; i < testCases.size(); i++) {
            TestCase tc = testCases.get(i);
            var execResult = executionService.execute(new CodeExecutionRequest(code, tc.input()));

            boolean passed = "SUCCESS".equals(execResult.status())
                && tc.expectedOutput().trim().equals(execResult.output().trim());

            String testName = tc.description() != null ? tc.description() : "Test " + (i + 1);
            results.add(new TestCaseResult(
                testName, tc.input(), tc.expectedOutput(),
                execResult.output(), execResult.errorOutput(), passed
            ));

            progressService.sendProgress(userId, ExecutionProgressMessage.testCompleted(
                assignment.getId().toString(), i + 1, testCases.size(),
                testName, passed, execResult.output(), execResult.errorOutput(), execResult.executionTimeMs()
            ));
        }
        return results;
    }

    private List<TestCase> parseTestCases(String testCasesJson) {
        if (testCasesJson == null || testCasesJson.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(testCasesJson, new TypeReference<List<TestCase>>() {});
        } catch (Exception e) {
            log.warn("Failed to parse test cases JSON: {}", testCasesJson, e);
            return List.of();
        }
    }

    private boolean checkSingleOutput(Assignment assignment, CodeExecutionResponse execResult) {
        if (!"SUCCESS".equals(execResult.status())) {
            return false;
        }
        if (assignment.getExpectedOutput() != null && !assignment.getExpectedOutput().isBlank()) {
            return execResult.output().trim().equals(assignment.getExpectedOutput().trim());
        }
        return true;
    }

    private int calculateScore(List<TestCaseResult> results) {
        if (results.isEmpty()) return 0;
        long passed = results.stream().filter(TestCaseResult::passed).count();
        return (int) ((passed * 100) / results.size());
    }

    private String buildFeedback(List<TestCaseResult> results) {
        if (results.isEmpty()) {
            return "No tests configured.";
        }

        long passed = results.stream().filter(TestCaseResult::passed).count();
        StringBuilder sb = new StringBuilder();
        sb.append("Tests: ").append(passed).append("/").append(results.size()).append(" passed\n\n");

        for (TestCaseResult result : results) {
            sb.append("[").append(result.passed() ? "PASS" : "FAIL").append("] ")
              .append(result.name()).append("\n");
            if (!result.passed()) {
                if (result.input() != null) {
                    sb.append("  Input: ").append(result.input()).append("\n");
                }
                if (result.expectedOutput() != null) {
                    sb.append("  Expected: ").append(result.expectedOutput()).append("\n");
                }
                if (result.actualOutput() != null) {
                    sb.append("  Actual: ").append(result.actualOutput()).append("\n");
                }
                if (result.errorOutput() != null && !result.errorOutput().isBlank()) {
                    sb.append("  Error: ").append(result.errorOutput()).append("\n");
                }
            }
        }
        return sb.toString().trim();
    }

    private record TestCaseResult(
        String name,
        String input,
        String expectedOutput,
        String actualOutput,
        String errorOutput,
        boolean passed
    ) {
    }
}
