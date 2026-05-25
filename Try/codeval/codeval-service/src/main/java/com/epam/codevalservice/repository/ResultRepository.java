package com.epam.codevalservice.repository;

import com.epam.codevalservice.model.Result;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ResultRepository extends JpaRepository<Result, String> {

    Optional<Result> findBySubmissionIdAndDeletedFalse(String submissionId);
}
