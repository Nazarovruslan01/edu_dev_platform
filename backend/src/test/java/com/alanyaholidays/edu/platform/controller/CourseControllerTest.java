package com.alanyaholidays.edu.platform.controller;

import com.alanyaholidays.edu.platform.dto.CourseDto;
import com.alanyaholidays.edu.platform.entity.Course;
import com.alanyaholidays.edu.platform.entity.User;
import com.alanyaholidays.edu.platform.repository.UserRepository;
import com.alanyaholidays.edu.platform.security.JwtAuthenticationFilter;
import com.alanyaholidays.edu.platform.security.JwtUtil;
import com.alanyaholidays.edu.platform.security.RateLimitFilter;
import com.alanyaholidays.edu.platform.security.RateLimitService;
import com.alanyaholidays.edu.platform.security.SecurityConfig;
import com.alanyaholidays.edu.platform.service.CourseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CourseController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, RateLimitFilter.class})
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CourseService courseService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private RateLimitService rateLimitService;

    private static final UUID TEST_USER_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    @Test
    void getAllPublished_shouldReturnCourses() throws Exception {
        CourseDto dto = new CourseDto(UUID.randomUUID(), "Java", "Desc", true, null, null, null, "I", List.of(), 1, 10);
        when(courseService.findAllPublished()).thenReturn(List.of(dto));

        mockMvc.perform(get("/courses"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].title").value("Java"));
    }

    @Test
    @WithMockUser(username = "123e4567-e89b-12d3-a456-426614174000", roles = "STUDENT")
    void getById_shouldReturnCourse() throws Exception {
        UUID id = UUID.randomUUID();
        CourseDto dto = new CourseDto(id, "Java", "Desc", true, null, null, null, "I", List.of(), 1, 10);
        when(courseService.findById(eq(id), eq(TEST_USER_ID))).thenReturn(dto);

        mockMvc.perform(get("/courses/" + id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Java"));
    }

    @Test
    @WithMockUser(username = "123e4567-e89b-12d3-a456-426614174000", roles = "STUDENT")
    void getMyCourses_shouldReturnInstructorCourses() throws Exception {
        CourseDto dto = new CourseDto(UUID.randomUUID(), "Java", "Desc", true, null, null, null, "I", List.of(), 1, 10);
        when(courseService.findByInstructor(TEST_USER_ID)).thenReturn(List.of(dto));

        mockMvc.perform(get("/courses/my"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].title").value("Java"));
    }

    @Test
    @WithMockUser(username = "123e4567-e89b-12d3-a456-426614174000", roles = "STUDENT")
    void create_shouldReturnCourse() throws Exception {
        User instructor = User.builder()
            .id(TEST_USER_ID)
            .email("i@b.com")
            .password("p")
            .firstName("I")
            .lastName("N")
            .build();
        Course course = Course.builder().title("New").instructor(instructor).build();

        when(userRepository.findById(TEST_USER_ID)).thenReturn(Optional.of(instructor));
        when(courseService.create(any(Course.class))).thenReturn(course);

        mockMvc.perform(post("/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"New\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("New"));
    }
}
