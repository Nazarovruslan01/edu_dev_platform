package com.alanyaholidays.edu.platform.service;

import com.alanyaholidays.edu.platform.dto.CodeExecutionRequest;
import com.alanyaholidays.edu.platform.dto.CodeExecutionResponse;
import com.alanyaholidays.edu.platform.execution.CodeExecutionService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * These tests require javac/java to be available in PATH.
 * In CI environments with Docker, enable these tests.
 */
@Disabled("Requires JDK in PATH - run manually or in Docker environment")
class CodeExecutionServiceTest {

    private final CodeExecutionService executionService = new CodeExecutionService(
        10000, 256, "java-executor:21"
    );

    @Test
    void execute_shouldReturnSuccessForValidCode() {
        CodeExecutionRequest request = new CodeExecutionRequest(
            "public class Main { public static void main(String[] args) { System.out.println(\"hello\"); } }",
            null
        );

        CodeExecutionResponse response = executionService.execute(request);

        assertThat(response.status()).isEqualTo("SUCCESS");
        assertThat(response.output()).contains("hello");
    }

    @Test
    void execute_shouldReturnErrorForInvalidCode() {
        CodeExecutionRequest request = new CodeExecutionRequest(
            "public class Main { public static void main(String[] args) { System.out.println(hello); } }",
            null
        );

        CodeExecutionResponse response = executionService.execute(request);

        assertThat(response.status()).isEqualTo("ERROR");
    }

    @Test
    void execute_shouldPassStdinToProgram() {
        CodeExecutionRequest request = new CodeExecutionRequest(
            "import java.util.Scanner; public class Main { public static void main(String[] args) { Scanner s = new Scanner(System.in); System.out.println(s.nextInt() * 2); } }",
            "5"
        );

        CodeExecutionResponse response = executionService.execute(request);

        assertThat(response.status()).isEqualTo("SUCCESS");
        assertThat(response.output()).contains("10");
    }

    @Test
    void execute_shouldHandleTimeout() {
        CodeExecutionRequest request = new CodeExecutionRequest(
            "public class Main { public static void main(String[] args) { while(true) {} } }",
            null
        );

        CodeExecutionService serviceWithShortTimeout = new CodeExecutionService(500, 64, "java-executor:21");
        CodeExecutionResponse response = serviceWithShortTimeout.execute(request);

        assertThat(response.status()).isEqualTo("ERROR");
        assertThat(response.errorOutput()).containsIgnoringCase("timeout");
    }
}
