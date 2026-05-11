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
import org.springframework.transaction.support.TransactionTemplate;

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
    private final TransactionTemplate transactionTemplate;

    // Not @Transactional — code execution can take up to 10s; holding a DB connection
    // that long exhausts the connection pool under concurrent load.
    // Three explicit phases are used instead:
    //   1. short transaction — validate + lock assignment + create submission
    //   2. no transaction  — execute code (slow, external process)
    //   3. short transaction — persist results
    public Submission submit(UUID userId, SubmissionRequest request) {
        SubmissionContext context = createSubmission(userId, request);

        try {
            List<TestCaseResult> testResults = runTests(userId, context, request.code());
            Submission saved = finalizeSubmission(context.submissionId(), testResults);

            int passedCount = (int) testResults.stream().filter(TestCaseResult::passed).count();
            progressService.sendProgress(userId, ExecutionProgressMessage.finished(
                context.assignmentId().toString(), testResults.size(), passedCount, saved.getFeedback()
            ));

            return saved;
        } catch (Exception ex) {
            markFailed(context.submissionId(), ex);
            throw ex;
        }
    }

    // Phase 1: validate attempt limit and create submission record.
    // Uses a pessimistic write lock on the assignment row so that concurrent requests
    // cannot both pass the attempt-count check before either inserts a submission.
    private SubmissionContext createSubmission(UUID userId, SubmissionRequest request) {
        return transactionTemplate.execute(status -> {
            Assignment assignment = assignmentRepository.findByIdWithLock(request.assignmentId())
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found"));

            long attemptCount = submissionRepository.countByAssignmentIdAndUserId(assignment.getId(), userId);
            if (attemptCount >= assignment.getMaxAttempts()) {
                throw new IllegalStateException("Maximum attempts exceeded");
            }

            User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

            Submission submission = submissionRepository.save(Submission.builder()
                .assignment(assignment)
                .user(user)
                .code(request.code())
                .status(Submission.Status.RUNNING)
                .build());

            // Extract all assignment data needed for test execution before the transaction
            // closes, because the entity will be detached and lazy fields inaccessible.
            return new SubmissionContext(
                submission.getId(),
                assignment.getId(),
                assignment.getTestCases(),
                assignment.getExpectedOutput()
            );
        });
    }

    // Phase 3: write results back — short transaction, no blocking I/O.
    private Submission finalizeSubmission(UUID submissionId, List<TestCaseResult> testResults) {
        return transactionTemplate.execute(status -> {
            Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new IllegalStateException("Submission not found: " + submissionId));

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

            return submissionRepository.save(submission);
        });
    }

    // Phase 2: runs test cases outside any transaction.
    private List<TestCaseResult> runTests(UUID userId, SubmissionContext context, String code) {
        List<TestCase> testCases = parseTestCases(context.testCasesJson());
        if (testCases.isEmpty()) {
            var execResult = executionService.execute(new CodeExecutionRequest(code, null));
            boolean passed = checkSingleOutput(context.expectedOutput(), execResult);
            return List.of(new TestCaseResult(
                "Default", null, null, execResult.output(), execResult.errorOutput(), passed
            ));
        }

        progressService.sendProgress(userId, ExecutionProgressMessage.started(
            context.assignmentId().toString(), testCases.size()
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
                context.assignmentId().toString(), i + 1, testCases.size(),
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

    private boolean checkSingleOutput(String expectedOutput, CodeExecutionResponse execResult) {
        if (!"SUCCESS".equals(execResult.status())) {
            return false;
        }
        if (expectedOutput != null && !expectedOutput.isBlank()) {
            return execResult.output().trim().equals(expectedOutput.trim());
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

    // If code execution or result persistence fails, mark the submission as ERROR
    // so the RUNNING row does not sit in the DB forever.
    private void markFailed(UUID submissionId, Exception ex) {
        if (submissionId == null) {
            return;
        }
        try {
            transactionTemplate.execute(status -> {
                Submission submission = submissionRepository.findById(submissionId)
                    .orElse(null);
                if (submission != null) {
                    submission.setStatus(Submission.Status.ERROR);
                    submission.setErrorOutput("Execution failed: " + ex.getMessage());
                    submissionRepository.save(submission);
                }
                return null;
            });
        } catch (Exception updateEx) {
            log.error("Failed to mark submission {} as failed after execution error", submissionId, updateEx);
        }
    }

    private record SubmissionContext(
        UUID submissionId,
        UUID assignmentId,
        String testCasesJson,
        String expectedOutput
    ) {}

    private record TestCaseResult(
        String name,
        String input,
        String expectedOutput,
        String actualOutput,
        String errorOutput,
        boolean passed
    ) {}
}
