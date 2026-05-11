package com.alanyaholidays.edu.platform.repository;

import com.alanyaholidays.edu.platform.entity.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@TestPropertySource(properties = {
    "spring.sql.init.mode=never",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class RepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private ProgressRepository progressRepository;

    @Test
    void userRepository_shouldSaveAndFind() {
        User user = User.builder()
            .email("test@example.com")
            .password("pass")
            .firstName("Test")
            .lastName("User")
            .role(User.Role.STUDENT)
            .build();

        User saved = userRepository.save(user);
        Optional<User> found = userRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("test@example.com");
    }

    @Test
    void userRepository_shouldFindByEmail() {
        User user = User.builder()
            .email("find@example.com")
            .password("pass")
            .firstName("F")
            .lastName("L")
            .build();
        userRepository.save(user);

        Optional<User> found = userRepository.findByEmail("find@example.com");
        assertThat(found).isPresent();
    }

    @Test
    void userRepository_shouldCheckExistsByEmail() {
        User user = User.builder()
            .email("exists@example.com")
            .password("pass")
            .firstName("F")
            .lastName("L")
            .build();
        userRepository.save(user);

        assertThat(userRepository.existsByEmail("exists@example.com")).isTrue();
        assertThat(userRepository.existsByEmail("missing@example.com")).isFalse();
    }

    @Test
    void courseRepository_shouldSaveAndFind() {
        User instructor = userRepository.save(User.builder()
            .email("inst@example.com")
            .password("pass")
            .firstName("I")
            .lastName("N")
            .build());

        Course course = Course.builder()
            .title("Java")
            .description("Desc")
            .instructor(instructor)
            .isPublished(true)
            .build();

        Course saved = courseRepository.save(course);
        assertThat(saved.getId()).isNotNull();
        assertThat(courseRepository.findByIsPublishedTrue()).hasSize(1);
        assertThat(courseRepository.findByInstructorId(instructor.getId())).hasSize(1);
    }

    @Test
    void assignmentRepository_shouldSaveAndFindByCourse() {
        User instructor = userRepository.save(User.builder()
            .email("inst2@example.com")
            .password("pass")
            .firstName("I")
            .lastName("N")
            .build());

        Course course = courseRepository.save(Course.builder()
            .title("Course")
            .instructor(instructor)
            .build());

        Assignment assignment = Assignment.builder()
            .title("HW1")
            .course(course)
            .build();
        assignmentRepository.save(assignment);

        assertThat(assignmentRepository.findByCourseId(course.getId())).hasSize(1);
    }

    @Test
    void submissionRepository_shouldCountByAssignmentAndUser() {
        User user = userRepository.save(User.builder()
            .email("u@example.com")
            .password("p")
            .firstName("U")
            .lastName("S")
            .build());

        User instructor = userRepository.save(User.builder()
            .email("i@example.com")
            .password("p")
            .firstName("I")
            .lastName("N")
            .build());

        Course course = courseRepository.save(Course.builder()
            .title("C")
            .instructor(instructor)
            .build());

        Assignment assignment = assignmentRepository.save(Assignment.builder()
            .title("HW")
            .course(course)
            .build());

        submissionRepository.save(Submission.builder()
            .assignment(assignment)
            .user(user)
            .code("code")
            .status(Submission.Status.PASSED)
            .build());

        assertThat(submissionRepository.countByAssignmentIdAndUserId(assignment.getId(), user.getId())).isEqualTo(1L);
    }

    @Test
    void progressRepository_shouldFindByUserAndCourse() {
        User user = userRepository.save(User.builder()
            .email("p@example.com")
            .password("p")
            .firstName("P")
            .lastName("R")
            .build());

        User instructor = userRepository.save(User.builder()
            .email("i2@example.com")
            .password("p")
            .firstName("I")
            .lastName("N")
            .build());

        Course course = courseRepository.save(Course.builder()
            .title("C2")
            .instructor(instructor)
            .build());

        Lesson lesson = Lesson.builder()
            .title("L1")
            .course(course)
            .orderIndex(0)
            .build();
        course.getLessons().add(lesson);
        courseRepository.save(course);
        lessonRepository.save(lesson);

        progressRepository.save(Progress.builder()
            .user(user)
            .course(course)
            .lesson(lesson)
            .isCompleted(true)
            .build());

        assertThat(progressRepository.findByUserIdAndCourseId(user.getId(), course.getId())).hasSize(1);
    }
}
