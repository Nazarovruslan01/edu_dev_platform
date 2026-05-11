package com.alanyaholidays.edu.platform.controller;

import com.alanyaholidays.edu.platform.security.JwtAuthenticationFilter;
import com.alanyaholidays.edu.platform.security.RateLimitFilter;
import com.alanyaholidays.edu.platform.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private RateLimitFilter rateLimitFilter;

    @Test
    void register_shouldReturnToken() throws Exception {
        when(authService.register(any(com.alanyaholidays.edu.platform.dto.RegisterRequest.class)))
            .thenReturn(new com.alanyaholidays.edu.platform.dto.AuthResponse("tok123", null, "a@b.com", "F", "L", "STUDENT"));

        String body = """
            {"email":"a@b.com","password":"password","firstName":"F","lastName":"L"}
            """;

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").value("tok123"));
    }

    @Test
    void login_shouldReturnToken() throws Exception {
        when(authService.login(any(com.alanyaholidays.edu.platform.dto.AuthRequest.class)))
            .thenReturn(new com.alanyaholidays.edu.platform.dto.AuthResponse("tok456", null, "a@b.com", "F", "L", "STUDENT"));

        String body = """
            {"email":"a@b.com","password":"password"}
            """;

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").value("tok456"));
    }
}
