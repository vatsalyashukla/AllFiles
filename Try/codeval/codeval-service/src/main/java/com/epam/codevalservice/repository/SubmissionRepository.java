package com.epam.codevalservice.repository;

import com.epam.codevalservice.model.Submission;
import com.epam.codevalservice.model.SubmissionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, String> {

    Optional<Submission> findByIdAndDeletedFalse(String id);

    @Query("SELECT s FROM Submission s WHERE s.deleted = false " +
           "AND (:userId IS NULL OR s.userId = :userId) " +
           "AND (:status IS NULL OR s.status = :status)")
    Page<Submission> findAllByFilters(@Param("userId") String userId,
                                      @Param("status") SubmissionStatus status,
                                      Pageable pageable);

    boolean existsByCodeHash(String codeHash);
}
