package com.alanyaholidays.edu.platform.entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

class EntityBuilderTest {

    @Test
    void userBuilder_shouldCreateUser() {
        User user = User.builder()
            .email("test@example.com")
            .password("pass")
            .firstName("Test")
            .lastName("User")
            .role(User.Role.STUDENT)
            .build();

        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getRole()).isEqualTo(User.Role.STUDENT);
        assertThat(user.getCreatedAt()).isNull();
    }

    @Test
    void courseBuilder_shouldCreateCourse() {
        Course course = Course.builder()
            .title("Java")
            .description("Learn Java")
            .isPublished(true)
            .lessons(new ArrayList<>())
            .quizzes(new ArrayList<>())
            .assignments(new ArrayList<>())
            .build();

        assertThat(course.getTitle()).isEqualTo("Java");
        assertThat(course.isPublished()).isTrue();
        assertThat(course.getLessons()).isEmpty();
    }

    @Test
    void lessonBuilder_shouldCreateLesson() {
        Lesson lesson = Lesson.builder()
            .title("Lesson 1")
            .orderIndex(1)
            .durationMinutes(15)
            .build();

        assertThat(lesson.getTitle()).isEqualTo("Lesson 1");
        assertThat(lesson.getOrderIndex()).isEqualTo(1);
    }

    @Test
    void assignmentBuilder_shouldCreateAssignment() {
        Assignment assignment = Assignment.builder()
            .title("HW1")
            .maxAttempts(5)
            .timeLimitMinutes(30)
            .build();

        assertThat(assignment.getTitle()).isEqualTo("HW1");
        assertThat(assignment.getMaxAttempts()).isEqualTo(5);
    }

    @Test
    void submissionBuilder_shouldCreateSubmission() {
        Submission submission = Submission.builder()
            .code("public class Main {}")
            .status(Submission.Status.PASSED)
            .score(100)
            .build();

        assertThat(submission.getCode()).isEqualTo("public class Main {}");
        assertThat(submission.getStatus()).isEqualTo(Submission.Status.PASSED);
        assertThat(submission.getScore()).isEqualTo(100);
    }

    @Test
    void quizBuilder_shouldCreateQuiz() {
        Quiz quiz = Quiz.builder()
            .title("Quiz 1")
            .timeLimitMinutes(20)
            .passingScore(70)
            .build();

        assertThat(quiz.getTitle()).isEqualTo("Quiz 1");
        assertThat(quiz.getPassingScore()).isEqualTo(70);
    }

    @Test
    void questionBuilder_shouldCreateQuestion() {
        Question question = Question.builder()
            .text("What is Java?")
            .points(2)
            .build();

        assertThat(question.getText()).isEqualTo("What is Java?");
        assertThat(question.getPoints()).isEqualTo(2);
    }

    @Test
    void answerOptionBuilder_shouldCreateAnswerOption() {
        AnswerOption option = AnswerOption.builder()
            .text("Option A")
            .isCorrect(true)
            .build();

        assertThat(option.getText()).isEqualTo("Option A");
        assertThat(option.isCorrect()).isTrue();
    }

    @Test
    void progressBuilder_shouldCreateProgress() {
        Progress progress = Progress.builder()
            .isCompleted(true)
            .watchTimeSeconds(120)
            .build();

        assertThat(progress.isCompleted()).isTrue();
        assertThat(progress.getWatchTimeSeconds()).isEqualTo(120);
    }
}
