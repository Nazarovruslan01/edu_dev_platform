package com.alanyaholidays.edu.platform.dto;

public record ExecutionProgressMessage(
    String type,
    String assignmentId,
    int testNumber,
    int totalTests,
    String testName,
    boolean passed,
    String output,
    String errorOutput,
    Long executionTimeMs,
    String feedback
) {
    public static ExecutionProgressMessage started(String assignmentId, int totalTests) {
        return new ExecutionProgressMessage(
            "STARTED", assignmentId, 0, totalTests, null, false, null, null, null,
            "Running " + totalTests + " test(s)..."
        );
    }

    public static ExecutionProgressMessage testCompleted(
        String assignmentId, int testNumber, int totalTests,
        String testName, boolean passed, String output, String errorOutput, Long executionTimeMs
    ) {
        return new ExecutionProgressMessage(
            "TEST_COMPLETED", assignmentId, testNumber, totalTests,
            testName, passed, output, errorOutput, executionTimeMs, null
        );
    }

    public static ExecutionProgressMessage finished(
        String assignmentId, int totalTests, int passedTests, String feedback
    ) {
        return new ExecutionProgressMessage(
            "FINISHED", assignmentId, totalTests, totalTests,
            null, passedTests == totalTests, null, null, null, feedback
        );
    }
}
