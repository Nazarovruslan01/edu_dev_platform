package com.alanyaholidays.edu.plugin.api;

import com.alanyaholidays.edu.plugin.config.EduSettingsState;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import okhttp3.*;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class PlatformApiClient {

    private final OkHttpClient client;
    private final Gson gson;

    public PlatformApiClient() {
        this.client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();
        this.gson = new Gson();
    }

    private String getBaseUrl() {
        return EduSettingsState.getInstance().getApiUrl();
    }

    private String getToken() {
        return EduSettingsState.getInstance().getAuthToken();
    }

    private Request.Builder authenticatedRequest(String endpoint) {
        Request.Builder builder = new Request.Builder()
            .url(getBaseUrl() + endpoint)
            .header("Content-Type", "application/json");

        String token = getToken();
        if (token != null && !token.isBlank()) {
            builder.header("Authorization", "Bearer " + token);
        }

        return builder;
    }

    public List<Assignment> getAssignments(String courseId) throws IOException {
        Request request = authenticatedRequest("/assignments/course/" + courseId)
            .get()
            .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API error: " + response.code());
            }
            String body = response.body() != null ? response.body().string() : "[]";
            return gson.fromJson(body, new TypeToken<List<Assignment>>(){}.getType());
        }
    }

    public Assignment getAssignment(String id) throws IOException {
        Request request = authenticatedRequest("/assignments/" + id)
            .get()
            .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API error: " + response.code());
            }
            String body = response.body() != null ? response.body().string() : null;
            return gson.fromJson(body, Assignment.class);
        }
    }

    public SubmissionResult submitSolution(String assignmentId, String code) throws IOException {
        SubmissionRequest req = new SubmissionRequest(assignmentId, code);
        RequestBody body = RequestBody.create(
            gson.toJson(req),
            MediaType.parse("application/json")
        );

        Request request = authenticatedRequest("/submissions")
            .post(body)
            .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Submit failed: " + response.code());
            }
            String respBody = response.body() != null ? response.body().string() : null;
            return gson.fromJson(respBody, SubmissionResult.class);
        }
    }

    public record Assignment(
        String id,
        String title,
        String description,
        String instructions,
        String starterCode,
        Integer maxAttempts,
        Integer timeLimitMinutes,
        String courseId,
        String courseTitle,
        int attemptsUsed,
        String lastStatus
    ) {}

    public record SubmissionRequest(String assignmentId, String code) {}

    public record SubmissionResult(
        String id,
        String status,
        String output,
        String errorOutput,
        Integer score,
        String feedback
    ) {}
}
