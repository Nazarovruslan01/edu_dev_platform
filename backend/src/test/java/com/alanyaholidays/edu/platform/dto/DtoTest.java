package com.alanyaholidays.edu.platform.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DtoTest {

    @Test
    void codeExecutionRequest_shouldHoldValues() {
        CodeExecutionRequest req = new CodeExecutionRequest("code", "input");
        assertThat(req.code()).isEqualTo("code");
        assertThat(req.stdin()).isEqualTo("input");
    }

    @Test
    void codeExecutionResponse_shouldHoldValues() {
        CodeExecutionResponse resp = new CodeExecutionResponse("SUCCESS", "out", "err", 100L, null);
        assertThat(resp.status()).isEqualTo("SUCCESS");
        assertThat(resp.output()).isEqualTo("out");
        assertThat(resp.errorOutput()).isEqualTo("err");
        assertThat(resp.executionTimeMs()).isEqualTo(100L);
        assertThat(resp.compilationError()).isNull();
    }

    @Test
    void authRequest_shouldHoldValues() {
        AuthRequest req = new AuthRequest("email", "pass");
        assertThat(req.email()).isEqualTo("email");
        assertThat(req.password()).isEqualTo("pass");
    }

    @Test
    void authResponse_shouldHoldValues() {
        AuthResponse resp = new AuthResponse("token", null, "email", "F", "L", "STUDENT");
        assertThat(resp.token()).isEqualTo("token");
        assertThat(resp.role()).isEqualTo("STUDENT");
    }

    @Test
    void registerRequest_shouldHoldValues() {
        RegisterRequest req = new RegisterRequest("email", "pass", "F", "L");
        assertThat(req.email()).isEqualTo("email");
        assertThat(req.firstName()).isEqualTo("F");
    }

    @Test
    void submissionRequest_shouldHoldValues() {
        SubmissionRequest req = new SubmissionRequest(null, "code");
        assertThat(req.code()).isEqualTo("code");
    }

    @Test
    void testCase_shouldHoldValues() {
        TestCase tc = new TestCase("in", "out", "desc");
        assertThat(tc.input()).isEqualTo("in");
        assertThat(tc.expectedOutput()).isEqualTo("out");
        assertThat(tc.description()).isEqualTo("desc");
    }

    @Test
    void executionProgressMessage_started_shouldCreate() {
        ExecutionProgressMessage msg = ExecutionProgressMessage.started("a1", 5);
        assertThat(msg.type()).isEqualTo("STARTED");
        assertThat(msg.totalTests()).isEqualTo(5);
        assertThat(msg.feedback()).contains("5 test(s)");
    }

    @Test
    void executionProgressMessage_testCompleted_shouldCreate() {
        ExecutionProgressMessage msg = ExecutionProgressMessage.testCompleted(
            "a1", 1, 5, "T1", true, "out", "", 100L
        );
        assertThat(msg.type()).isEqualTo("TEST_COMPLETED");
        assertThat(msg.passed()).isTrue();
        assertThat(msg.executionTimeMs()).isEqualTo(100L);
    }

    @Test
    void executionProgressMessage_finished_shouldCreate() {
        ExecutionProgressMessage msg = ExecutionProgressMessage.finished("a1", 5, 5, "OK");
        assertThat(msg.type()).isEqualTo("FINISHED");
        assertThat(msg.passed()).isTrue();
        assertThat(msg.feedback()).isEqualTo("OK");
    }

    @Test
    void courseDto_shouldHoldValues() {
        CourseDto dto = new CourseDto(null, "Java", "Desc", true, null, null, null, "I", java.util.List.of(), 1, 10);
        assertThat(dto.title()).isEqualTo("Java");
        assertThat(dto.totalLessons()).isEqualTo(1);
    }

    @Test
    void lessonSummaryDto_shouldHoldValues() {
        LessonSummaryDto dto = new LessonSummaryDto(null, "L1", 0, 10, true);
        assertThat(dto.title()).isEqualTo("L1");
        assertThat(dto.isCompleted()).isTrue();
    }

    @Test
    void assignmentDto_shouldHoldValues() {
        AssignmentDto dto = new AssignmentDto(null, "HW", "D", "I", "code", 5, 30, null, null, 0, "NOT_STARTED");
        assertThat(dto.title()).isEqualTo("HW");
        assertThat(dto.maxAttempts()).isEqualTo(5);
    }
}
