package com.epam.codevalservice.service;

import com.epam.codevalservice.dto.QuestionDraftDto;
import com.epam.codevalservice.dto.QuestionDto;
import com.epam.codevalservice.mapper.QuestionDraftMapper;
import com.epam.codevalservice.mapper.QuestionMapper;
import com.epam.codevalservice.model.DraftStatus;
import com.epam.codevalservice.model.Question;
import com.epam.codevalservice.model.QuestionDraft;
import com.epam.codevalservice.model.QuestionFilterCriteria;
import com.epam.codevalservice.model.QuestionStatus;
import com.epam.codevalservice.repository.QuestionDraftRepository;
import com.epam.codevalservice.repository.QuestionRepository;
import com.epam.codevalservice.repository.QuestionSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private static final String QUESTION_NOT_FOUND = "Question not found: ";

    private final QuestionRepository questionRepository;
    private final QuestionDraftRepository questionDraftRepository;
    private final QuestionMapper questionMapper;
    private final QuestionDraftMapper questionDraftMapper;

    // ─────────────────────────────────────────────────────────
    // QUESTION CRUD
    // ─────────────────────────────────────────────────────────

    /**
     * Creates a new published question.
     * Sets status to PUBLISHED if not provided.
     */
    @Transactional
    public QuestionDto createQuestion(QuestionDto request) {
        Question entity = questionMapper.toEntity(request);
        if (entity.getStatus() == null) {
            entity.setStatus(QuestionStatus.PUBLISHED);
        }
        return questionMapper.toDto(questionRepository.save(entity));
    }

    /**
     * Retrieves a question by ID, throwing if not found.
     */
    public QuestionDto getQuestionById(UUID id) {
        return questionRepository.findById(id)
                .map(questionMapper::toDto)
                .orElseThrow(() -> new NoSuchElementException(QUESTION_NOT_FOUND + id));
    }

    /**
     * Finds a question by ID, returning an empty Optional if not found.
     */
    public Optional<QuestionDto> findQuestionById(UUID id) {
        return questionRepository.findById(id).map(questionMapper::toDto);
    }

    /**
         * Applies patch semantics to an existing question.
         * Only non-null DTO fields are copied onto the persisted entity; omitted fields are preserved.
     */
    @Transactional
    public QuestionDto updateQuestion(UUID id, QuestionDto updates) {
        Question entity = questionRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException(QUESTION_NOT_FOUND + id));
        questionMapper.patchEntity(updates, entity);
        return questionMapper.toDto(questionRepository.save(entity));
    }

    /**
     * Applies only non-null fields from the request to an existing question (patch semantics).
     */
    @Transactional
    public QuestionDto patchQuestion(UUID id, QuestionDto partialUpdates) {
        Question entity = questionRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException(QUESTION_NOT_FOUND + id));
        questionMapper.patchEntity(partialUpdates, entity);
        return questionMapper.toDto(questionRepository.save(entity));
    }

    /**
     * Hard-deletes a question by ID.
     */
    @Transactional
    public void deleteQuestion(UUID id) {
        if (!questionRepository.existsById(id)) {
            throw new NoSuchElementException(QUESTION_NOT_FOUND + id);
        }
        questionRepository.deleteById(id);
    }

    /**
     * Soft-deletes a question by transitioning its status to ARCHIVED.
     */
    @Transactional
    public void softDeleteQuestion(UUID id) {
        Question entity = questionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(QUESTION_NOT_FOUND + id));
        entity.setStatus(QuestionStatus.ARCHIVED);
        questionRepository.save(entity);
    }

    /**
     * Returns a paginated, filtered list of questions matching the given criteria.
     * Deprecated questions are excluded by default unless includeDeprecated is true.
     */
    public Page<QuestionDto> listQuestions(QuestionFilterCriteria criteria) {
        Specification<Question> spec = QuestionSpecifications.byMultipleCriteria(criteria);
        Pageable pageable = criteria.getPageable() != null ? criteria.getPageable() : Pageable.unpaged();
        return questionRepository.findAll(spec, pageable).map(questionMapper::toDto);
    }

    // ─────────────────────────────────────────────────────────
    // DRAFT OPERATIONS
    // ─────────────────────────────────────────────────────────

    /**
     * Creates a new draft or updates an existing one.
     * If the DTO carries a non-null id that exists, the existing draft is updated.
     * Otherwise a new draft is created. Defaults draftStatus to IN_PROGRESS if absent.
     */
    @Transactional
    public QuestionDraftDto saveDraft(QuestionDraftDto draftRequest) {
        QuestionDraft draft;

        if (draftRequest.getId() != null) {
            draft = questionDraftRepository.findById(draftRequest.getId())
                    .orElseGet(() -> questionDraftMapper.toEntity(draftRequest));
            questionDraftMapper.patchEntity(draftRequest, draft);
        } else {
            draft = questionDraftMapper.toEntity(draftRequest);
        }

        if (draft.getDraftStatus() == null) {
            draft.setDraftStatus(DraftStatus.IN_PROGRESS);
        }

        return questionDraftMapper.toDto(questionDraftRepository.save(draft));
    }

    /**
     * Retrieves a draft by its own ID.
     */
    public QuestionDraftDto getDraftById(UUID draftId) {
        return questionDraftRepository.findById(draftId)
                .map(questionDraftMapper::toDto)
                .orElseThrow(() -> new NoSuchElementException("Draft not found: " + draftId));
    }

    /**
     * Retrieves the most recently updated draft associated with a published question ID.
     */
    public QuestionDraftDto getDraftByQuestionId(UUID questionId) {
        return questionDraftRepository.findFirstByQuestionIdOrderByUpdatedAtDesc(questionId)
                .map(questionDraftMapper::toDto)
                .orElseThrow(() -> new NoSuchElementException("No draft found for question: " + questionId));
    }

    /**
     * Returns a paginated list of drafts created by a specific user.
     */
    public Page<QuestionDraftDto> getDraftsByUserId(String userId, Pageable pageable) {
        return questionDraftRepository.findAllByCreatedBy(userId, pageable)
                .map(questionDraftMapper::toDto);
    }

    /**
     * Hard-deletes a single draft by ID.
     */
    @Transactional
    public void deleteDraft(UUID draftId) {
        if (!questionDraftRepository.existsById(draftId)) {
            throw new NoSuchElementException("Draft not found: " + draftId);
        }
        questionDraftRepository.deleteById(draftId);
    }

    /**
     * Deletes all drafts associated with a published question ID.
     */
    @Transactional
    public void deleteDraftsByQuestionId(UUID questionId) {
        questionDraftRepository.deleteByQuestionId(questionId);
    }
}
