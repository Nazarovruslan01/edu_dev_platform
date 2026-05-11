package com.alanyaholidays.edu.platform.repository;

import com.alanyaholidays.edu.platform.entity.Progress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProgressRepository extends JpaRepository<Progress, UUID> {

    List<Progress> findByUserIdAndCourseId(UUID userId, UUID courseId);

    Optional<Progress> findByUserIdAndCourseIdAndLessonId(UUID userId, UUID courseId, UUID lessonId);

    long countByUserIdAndCourseIdAndIsCompletedTrue(UUID userId, UUID courseId);
}
