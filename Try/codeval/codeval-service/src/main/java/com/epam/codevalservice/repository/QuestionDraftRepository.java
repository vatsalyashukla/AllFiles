package com.epam.codevalservice.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.epam.codevalservice.model.QuestionDraft;

@Repository
public interface QuestionDraftRepository extends JpaRepository<QuestionDraft, UUID> {

    Optional<QuestionDraft> findFirstByQuestionIdOrderByUpdatedAtDesc(UUID questionId);

    Page<QuestionDraft> findAllByQuestionId(UUID questionId, Pageable pageable);

    List<QuestionDraft> findByCreatedBy(String userId);

    Page<QuestionDraft> findAllByCreatedBy(String userId, Pageable pageable);

    void deleteByQuestionId(UUID questionId);
}
