package com.alanyaholidays.edu.platform.controller;

import com.alanyaholidays.edu.platform.dto.AssignmentDto;
import com.alanyaholidays.edu.platform.entity.Assignment;
import com.alanyaholidays.edu.platform.security.JwtAuthenticationFilter;
import com.alanyaholidays.edu.platform.security.RateLimitFilter;
import com.alanyaholidays.edu.platform.service.AssignmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AssignmentController.class)
@AutoConfigureMockMvc(addFilters = false)
class AssignmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AssignmentService assignmentService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private RateLimitFilter rateLimitFilter;

    @Test
    void getByCourse_shouldReturnAssignments() throws Exception {
        UUID courseId = UUID.randomUUID();
        AssignmentDto dto = new AssignmentDto(UUID.randomUUID(), "HW", "D", "I", "code", 5, 30, null, null, 0, "NOT_STARTED");
        when(assignmentService.findByCourse(eq(courseId), any())).thenReturn(List.of(dto));

        mockMvc.perform(get("/assignments/course/" + courseId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].title").value("HW"));
    }

    @Test
    void getById_shouldReturnAssignment() throws Exception {
        UUID id = UUID.randomUUID();
        AssignmentDto dto = new AssignmentDto(id, "HW", "D", "I", "code", 5, 30, null, null, 0, "NOT_STARTED");
        when(assignmentService.findById(eq(id), any())).thenReturn(dto);

        mockMvc.perform(get("/assignments/" + id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("HW"));
    }

    @Test
    void create_shouldReturnAssignment() throws Exception {
        Assignment assignment = Assignment.builder().title("New").build();
        when(assignmentService.create(any(Assignment.class))).thenReturn(assignment);

        mockMvc.perform(post("/assignments")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content("{\"title\":\"New\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("New"));
    }
}
