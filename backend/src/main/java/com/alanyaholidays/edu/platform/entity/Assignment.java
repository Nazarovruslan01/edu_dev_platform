package com.alanyaholidays.edu.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(length = 4000)
    private String instructions;

    @Column(length = 4000)
    private String starterCode;

    @Column(length = 4000)
    private String expectedOutput;

    @Column(length = 2000)
    private String testCases;

    @Column(nullable = false)
    @Builder.Default
    private Integer maxAttempts = 10;

    @Column(nullable = false)
    @Builder.Default
    private Integer timeLimitMinutes = 60;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
