package com.epam.codevalservice.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.epam.codevalservice.model.AssessmentAssignment;

public interface AssessmentAssignmentRepository extends JpaRepository<AssessmentAssignment, Long> {

    List<AssessmentAssignment> findByUserId(Long userId);

    Optional<AssessmentAssignment> findByUserIdAndAssessmentId(Long userId, String assessmentId);
}
