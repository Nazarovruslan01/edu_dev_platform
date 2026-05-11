package com.alanyaholidays.edu.platform.controller;

import com.alanyaholidays.edu.platform.dto.SubmissionRequest;
import com.alanyaholidays.edu.platform.entity.Submission;
import com.alanyaholidays.edu.platform.security.JwtUtil;
import com.alanyaholidays.edu.platform.security.RateLimitService;
import com.alanyaholidays.edu.platform.service.SubmissionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SubmissionController.class)
class SubmissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SubmissionService submissionService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private RateLimitService rateLimitService;

    private static final UUID TEST_USER_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    @Test
    @WithMockUser(username = "123e4567-e89b-12d3-a456-426614174000", roles = "STUDENT")
    void submit_shouldReturnSubmission() throws Exception {
        Submission submission = Submission.builder().code("code").status(Submission.Status.PASSED).build();
        when(submissionService.submit(eq(TEST_USER_ID), any(SubmissionRequest.class))).thenReturn(submission);
        when(rateLimitService.isAllowed(TEST_USER_ID)).thenReturn(true);
        when(rateLimitService.getRemainingRequests(TEST_USER_ID)).thenReturn(9);

        UUID assignmentId = UUID.randomUUID();
        SubmissionRequest req = new SubmissionRequest(assignmentId, "code");

        mockMvc.perform(post("/submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("code"));
    }
}
