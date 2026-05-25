package com.epam.codevalservice.repository;

import com.epam.codevalservice.model.AttemptRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttemptRecordRepository extends JpaRepository<AttemptRecord, Long> {

    List<AttemptRecord> findByUserIdAndAssessmentIdOrderByStartedAtDesc(Long userId, Long assessmentId);

    List<AttemptRecord> findByUserIdOrderByStartedAtDesc(Long userId);
}
