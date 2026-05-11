package com.alanyaholidays.edu.platform.repository;

import com.alanyaholidays.edu.platform.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, UUID> {

    List<Submission> findByAssignmentIdAndUserId(UUID assignmentId, UUID userId);

    Optional<Submission> findTopByAssignmentIdAndUserIdOrderByCreatedAtDesc(UUID assignmentId, UUID userId);

    long countByAssignmentIdAndUserId(UUID assignmentId, UUID userId);
}
