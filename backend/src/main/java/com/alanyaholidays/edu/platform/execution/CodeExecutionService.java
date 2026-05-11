package com.alanyaholidays.edu.platform.execution;

import com.alanyaholidays.edu.platform.dto.CodeExecutionRequest;
import com.alanyaholidays.edu.platform.dto.CodeExecutionResponse;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class CodeExecutionService {

    private static final int COMPILE_ERROR_EXIT_CODE = 100;

    private final long timeoutMs;
    private final int maxMemoryMb;
    private final String dockerImage;
    private final boolean dockerAvailable;

    public CodeExecutionService(
        @Value("${execution.timeout-ms:10000}") long timeoutMs,
        @Value("${execution.max-memory-mb:256}") int maxMemoryMb,
        @Value("${execution.docker-image:java-executor:21}") String dockerImage
    ) {
        this.timeoutMs = timeoutMs;
        this.maxMemoryMb = maxMemoryMb;
        this.dockerImage = dockerImage;
        this.dockerAvailable = checkDockerAvailability();
    }

    @PostConstruct
    public void logExecutionMode() {
        if (dockerAvailable) {
            log.info("Code execution mode: DOCKER (image: {})", dockerImage);
        } else {
            log.warn("Code execution mode: PROCESS (Docker unavailable - this is INSECURE for production)");
        }
    }

    private boolean checkDockerAvailability() {
        try {
            ProcessBuilder pb = new ProcessBuilder("docker", "version", "--format", "{{.Server.Version}}");
            Process p = pb.start();
            boolean finished = p.waitFor(5, TimeUnit.SECONDS);
            if (finished && p.exitValue() == 0) {
                String version = readStream(p.getInputStream());
                log.info("Docker available, version: {}", version);
                return true;
            }
        } catch (Exception e) {
            log.warn("Docker not available: {}", e.getMessage());
        }
        return false;
    }

    public CodeExecutionResponse execute(CodeExecutionRequest request) {
        if (dockerAvailable) {
            return executeInDocker(request);
        }
        return executeInProcess(request);
    }

    private CodeExecutionResponse executeInDocker(CodeExecutionRequest request) {
        String sessionId = UUID.randomUUID().toString();
        String containerName = "java-exec-" + sessionId;
        Path tempDir = null;

        try {
            tempDir = Files.createTempDirectory("java-exec-" + sessionId);
            Path sourceFile = tempDir.resolve("Main.java");
            Files.writeString(sourceFile, request.code());

            if (request.stdin() != null && !request.stdin().isBlank()) {
                Path inputFile = tempDir.resolve("input.txt");
                Files.writeString(inputFile, request.stdin());
            }

            List<String> command = buildDockerCommand(containerName, tempDir, request);

            long start = System.currentTimeMillis();
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);

            Process process = pb.start();
            boolean finished = process.waitFor(timeoutMs, TimeUnit.MILLISECONDS);

            if (!finished) {
                process.destroyForcibly();
                killContainer(containerName);
                return new CodeExecutionResponse(
                    "ERROR", "", "Execution timeout", System.currentTimeMillis() - start, "Execution timed out"
                );
            }

            String output = readStream(process.getInputStream());
            long execTime = System.currentTimeMillis() - start;
            int exitCode = process.exitValue();

            if (exitCode == COMPILE_ERROR_EXIT_CODE) {
                return new CodeExecutionResponse("ERROR", "", output, execTime, output);
            }
            if (exitCode != 0) {
                return new CodeExecutionResponse("ERROR", "", output, execTime, null);
            }
            return new CodeExecutionResponse("SUCCESS", output, "", execTime, null);

        } catch (Exception e) {
            log.error("Docker execution failed for session {}", sessionId, e);
            return new CodeExecutionResponse("ERROR", "", e.getMessage(), 0L, null);
        } finally {
            cleanup(tempDir);
        }
    }

    private List<String> buildDockerCommand(String containerName, Path tempDir, CodeExecutionRequest request) {
        List<String> cmd = new ArrayList<>();
        cmd.add("docker");
        cmd.add("run");
        cmd.add("--rm");
        cmd.add("--name");
        cmd.add(containerName);
        cmd.add("--network");
        cmd.add("none");
        cmd.add("--memory");
        cmd.add(maxMemoryMb + "m");
        cmd.add("--cpus");
        cmd.add("1.0");
        cmd.add("--read-only");
        cmd.add("--tmpfs");
        cmd.add("/tmp:noexec,nosuid,size=50m");
        cmd.add("--user");
        cmd.add("1000:1000");
        cmd.add("-v");
        cmd.add(tempDir.toAbsolutePath() + ":/code:ro");
        cmd.add("-w");
        cmd.add("/code");
        cmd.add(dockerImage);

        StringBuilder shellCmd = new StringBuilder();
        shellCmd.append("javac -encoding UTF-8 Main.java 2>&1; ");
        shellCmd.append("JAVAC_EXIT=$?; ");
        shellCmd.append("if [ $JAVAC_EXIT -ne 0 ]; then exit ").append(COMPILE_ERROR_EXIT_CODE).append("; fi; ");
        shellCmd.append("java -Xmx").append(maxMemoryMb / 2).append("m ");
        shellCmd.append("-XX:+UseContainerSupport ");
        shellCmd.append("-cp . Main 2>&1");
        if (request.stdin() != null && !request.stdin().isBlank()) {
            String escapedStdin = request.stdin().replace("'", "'\"'\"'");
            shellCmd.append(" <<'EOF'\n").append(escapedStdin).append("\nEOF");
        }
        shellCmd.append("; exit $?");

        cmd.add(shellCmd.toString());
        return cmd;
    }

    private CodeExecutionResponse executeInProcess(CodeExecutionRequest request) {
        String sessionId = UUID.randomUUID().toString();
        Path tempDir = null;

        try {
            tempDir = Files.createTempDirectory("java-exec-" + sessionId);
            Path sourceFile = tempDir.resolve("Main.java");
            Files.writeString(sourceFile, request.code());

            // Compilation
            long compileStart = System.currentTimeMillis();
            ProcessBuilder compilePb = new ProcessBuilder(
                "javac", "-encoding", "UTF-8", sourceFile.toString()
            );
            compilePb.directory(tempDir.toFile());
            compilePb.redirectErrorStream(true);

            Process compileProcess = compilePb.start();
            boolean compiled = compileProcess.waitFor(timeoutMs, TimeUnit.MILLISECONDS);

            if (!compiled) {
                compileProcess.destroyForcibly();
                return new CodeExecutionResponse(
                    "ERROR", "", "Compilation timeout", System.currentTimeMillis() - compileStart, "Compilation timed out"
                );
            }

            if (compileProcess.exitValue() != 0) {
                String compileError = readStream(compileProcess.getInputStream());
                return new CodeExecutionResponse(
                    "ERROR", "", compileError, System.currentTimeMillis() - compileStart, compileError
                );
            }

            // Execution
            long execStart = System.currentTimeMillis();
            ProcessBuilder runPb = new ProcessBuilder(
                "java",
                "-Xmx" + maxMemoryMb + "m",
                "-XX:+UseContainerSupport",
                "-cp", tempDir.toString(),
                "Main"
            );
            runPb.directory(tempDir.toFile());

            Process runProcess = runPb.start();

            if (request.stdin() != null && !request.stdin().isBlank()) {
                try (BufferedWriter writer = runProcess.outputWriter()) {
                    writer.write(request.stdin());
                }
            }

            boolean finished = runProcess.waitFor(timeoutMs, TimeUnit.MILLISECONDS);

            if (!finished) {
                runProcess.destroyForcibly();
                return new CodeExecutionResponse(
                    "ERROR", "", "Execution timeout", System.currentTimeMillis() - execStart, null
                );
            }

            String output = readStream(runProcess.getInputStream());
            String errorOutput = readStream(runProcess.getErrorStream());
            long execTime = System.currentTimeMillis() - execStart;

            String status = runProcess.exitValue() == 0 ? "SUCCESS" : "ERROR";
            return new CodeExecutionResponse(status, output, errorOutput, execTime, null);

        } catch (Exception e) {
            log.error("Code execution failed for session {}", sessionId, e);
            return new CodeExecutionResponse("ERROR", "", e.getMessage(), 0L, null);
        } finally {
            cleanup(tempDir);
        }
    }

    private void killContainer(String containerName) {
        try {
            ProcessBuilder pb = new ProcessBuilder("docker", "kill", containerName);
            pb.start().waitFor(2, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("Failed to kill container {}", containerName);
        }
    }

    private String readStream(InputStream stream) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString().trim();
        }
    }

    private void cleanup(Path tempDir) {
        if (tempDir != null) {
            try {
                Files.walk(tempDir)
                    .sorted((a, b) -> -a.compareTo(b))
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException ignored) {
                        }
                    });
            } catch (IOException e) {
                log.warn("Failed to cleanup temp directory {}", tempDir, e);
            }
        }
    }
}
