package com.epam.codevalservice.repository;

import com.epam.codevalservice.model.DifficultyLevel;
import com.epam.codevalservice.model.DraftStatus;
import com.epam.codevalservice.model.QuestionDraft;
import com.epam.codevalservice.model.QuestionType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class QuestionDraftRepositoryTest {

    @Autowired
    private QuestionDraftRepository questionDraftRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void findFirstByQuestionIdOrderByUpdatedAtDesc_existingDraft_returnsMatch() {
        UUID questionId = UUID.randomUUID();
        QuestionDraft saved = saveDraft(questionId, "author-1", DraftStatus.IN_PROGRESS);

        QuestionDraft result = questionDraftRepository.findFirstByQuestionIdOrderByUpdatedAtDesc(questionId)
                .orElseThrow();

        assertEquals(saved.getId(), result.getId());
    }

    @Test
    void findFirstByQuestionIdOrderByUpdatedAtDesc_multipleDrafts_returnsMostRecentlyUpdatedDraft() {
        UUID questionId = UUID.randomUUID();
        QuestionDraft olderDraft = saveDraft(questionId, "author-1", DraftStatus.IN_PROGRESS);
        QuestionDraft newerDraft = saveDraft(questionId, "author-2", DraftStatus.READY_FOR_REVIEW);

        updateDraftTimestamp(olderDraft.getId(), Instant.parse("2026-05-07T09:00:00Z"));
        updateDraftTimestamp(newerDraft.getId(), Instant.parse("2026-05-07T10:00:00Z"));

        QuestionDraft result = questionDraftRepository.findFirstByQuestionIdOrderByUpdatedAtDesc(questionId)
                .orElseThrow();

        assertEquals(newerDraft.getId(), result.getId());
    }

    @Test
    void findAllByQuestionId_existingDrafts_returnsPagedResults() {
        UUID questionId = UUID.randomUUID();
        saveDraft(questionId, "author-1", DraftStatus.IN_PROGRESS);
        saveDraft(questionId, "author-2", DraftStatus.READY_FOR_REVIEW);

        Page<QuestionDraft> results = questionDraftRepository.findAllByQuestionId(questionId, PageRequest.of(0, 10));

        assertEquals(2, results.getTotalElements());
    }

    @Test
    void findAllByCreatedBy_existingDrafts_returnsOnlyMatchingAuthor() {
        UUID questionId = UUID.randomUUID();
        saveDraft(questionId, "author-1", DraftStatus.IN_PROGRESS);
        saveDraft(UUID.randomUUID(), "author-2", DraftStatus.READY_FOR_REVIEW);

        Page<QuestionDraft> results = questionDraftRepository.findAllByCreatedBy("author-1", PageRequest.of(0, 10));

        assertEquals(1, results.getTotalElements());
        assertEquals("author-1", results.getContent().getFirst().getCreatedBy());
    }

    @Test
    void deleteByQuestionId_existingDrafts_removesLinkedDraftsOnly() {
        UUID questionId = UUID.randomUUID();
        saveDraft(questionId, "author-1", DraftStatus.IN_PROGRESS);
        saveDraft(UUID.randomUUID(), "author-2", DraftStatus.READY_FOR_REVIEW);

        questionDraftRepository.deleteByQuestionId(questionId);

        assertTrue(questionDraftRepository.findFirstByQuestionIdOrderByUpdatedAtDesc(questionId).isEmpty());
        assertEquals(1, questionDraftRepository.count());
    }

    private QuestionDraft saveDraft(UUID questionId, String createdBy, DraftStatus draftStatus) {
        QuestionDraft draft = QuestionDraft.builder()
                .questionId(questionId)
                .title("Draft " + createdBy)
            .codingQuestion("Draft description")
                .questionType(QuestionType.SHORT_ANSWER)
            .difficulty(DifficultyLevel.INTERMEDIATE)
                .tags(Set.of("draft"))
                .language("java")
                .draftStatus(draftStatus)
                .createdBy(createdBy)
                .lastModifiedBy(createdBy)
                .build();
        return questionDraftRepository.saveAndFlush(draft);
    }

    private void updateDraftTimestamp(UUID draftId, Instant updatedAt) {
        jdbcTemplate.update("update question_drafts set updated_at = ? where id = ?", updatedAt, draftId);
    }
}