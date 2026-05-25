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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QuestionServiceTest {

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private QuestionDraftRepository questionDraftRepository;

    @Mock
    private QuestionMapper questionMapper;

    @Mock
    private QuestionDraftMapper questionDraftMapper;

    @InjectMocks
    private QuestionService questionService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createQuestion_missingStatus_defaultsToPublished() {
        QuestionDto request = QuestionDto.builder().title("Binary Tree").build();
        Question mappedEntity = new Question();
        Question savedEntity = new Question();
        QuestionDto response = QuestionDto.builder().status(QuestionStatus.PUBLISHED).build();

        when(questionMapper.toEntity(request)).thenReturn(mappedEntity);
        when(questionRepository.save(mappedEntity)).thenReturn(savedEntity);
        when(questionMapper.toDto(savedEntity)).thenReturn(response);

        QuestionDto result = questionService.createQuestion(request);

        assertSame(response, result);
        assertEquals(QuestionStatus.PUBLISHED, mappedEntity.getStatus());
        verify(questionRepository).save(mappedEntity);
    }

    @Test
    void getQuestionById_existingQuestion_returnsMappedDto() {
        UUID id = UUID.randomUUID();
        Question entity = new Question();
        QuestionDto dto = QuestionDto.builder().id(id).build();

        when(questionRepository.findById(id)).thenReturn(Optional.of(entity));
        when(questionMapper.toDto(entity)).thenReturn(dto);

        QuestionDto result = questionService.getQuestionById(id);

        assertSame(dto, result);
    }

    @Test
    void getQuestionById_missingQuestion_throwsException() {
        UUID id = UUID.randomUUID();
        when(questionRepository.findById(id)).thenReturn(Optional.empty());

        NoSuchElementException exception = assertThrows(NoSuchElementException.class,
                () -> questionService.getQuestionById(id));

        assertTrue(exception.getMessage().contains(id.toString()));
    }

    @Test
    void findQuestionById_existingQuestion_returnsOptionalDto() {
        UUID id = UUID.randomUUID();
        Question entity = new Question();
        QuestionDto dto = QuestionDto.builder().id(id).build();

        when(questionRepository.findById(id)).thenReturn(Optional.of(entity));
        when(questionMapper.toDto(entity)).thenReturn(dto);

        Optional<QuestionDto> result = questionService.findQuestionById(id);

        assertTrue(result.isPresent());
        assertSame(dto, result.orElseThrow());
    }

    @Test
    void findQuestionById_missingQuestion_returnsEmptyOptional() {
        UUID id = UUID.randomUUID();
        when(questionRepository.findById(id)).thenReturn(Optional.empty());

        Optional<QuestionDto> result = questionService.findQuestionById(id);

        assertTrue(result.isEmpty());
    }

    @Test
    void updateQuestion_existingQuestion_patchesAndSavesEntity() {
        UUID id = UUID.randomUUID();
        Question entity = new Question();
        QuestionDto updates = QuestionDto.builder().title("Updated").build();
        Question savedEntity = new Question();
        QuestionDto response = QuestionDto.builder().title("Updated").build();

        when(questionRepository.findById(id)).thenReturn(Optional.of(entity));
        when(questionRepository.save(entity)).thenReturn(savedEntity);
        when(questionMapper.toDto(savedEntity)).thenReturn(response);

        QuestionDto result = questionService.updateQuestion(id, updates);

        assertSame(response, result);
        verify(questionMapper).patchEntity(updates, entity);
        verify(questionRepository).save(entity);
    }

    @Test
    void patchQuestion_existingQuestion_patchesAndSavesEntity() {
        UUID id = UUID.randomUUID();
        Question entity = new Question();
        QuestionDto partialUpdates = QuestionDto.builder().language("java").build();
        Question savedEntity = new Question();
        QuestionDto response = QuestionDto.builder().language("java").build();

        when(questionRepository.findById(id)).thenReturn(Optional.of(entity));
        when(questionRepository.save(entity)).thenReturn(savedEntity);
        when(questionMapper.toDto(savedEntity)).thenReturn(response);

        QuestionDto result = questionService.patchQuestion(id, partialUpdates);

        assertSame(response, result);
        verify(questionMapper).patchEntity(partialUpdates, entity);
        verify(questionRepository).save(entity);
    }

    @Test
    void deleteQuestion_existingQuestion_deletesById() {
        UUID id = UUID.randomUUID();
        when(questionRepository.existsById(id)).thenReturn(true);

        questionService.deleteQuestion(id);

        verify(questionRepository).deleteById(id);
    }

    @Test
    void deleteQuestion_missingQuestion_throwsException() {
        UUID id = UUID.randomUUID();
        when(questionRepository.existsById(id)).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> questionService.deleteQuestion(id));
        verify(questionRepository, never()).deleteById(id);
    }

    @Test
    void softDeleteQuestion_existingQuestion_marksArchived() {
        UUID id = UUID.randomUUID();
        Question entity = new Question();
        entity.setStatus(QuestionStatus.PUBLISHED);

        when(questionRepository.findById(id)).thenReturn(Optional.of(entity));

        questionService.softDeleteQuestion(id);

        assertEquals(QuestionStatus.ARCHIVED, entity.getStatus());
        verify(questionRepository).save(entity);
    }

    @Test
    void listQuestions_withoutPageable_usesUnpagedRequest() {
        QuestionFilterCriteria criteria = QuestionFilterCriteria.builder().searchText("tree").build();
        Question entity = new Question();
        Page<Question> entityPage = new PageImpl<>(List.of(entity));
        QuestionDto dto = QuestionDto.builder().title("Binary Tree").build();

        when(questionRepository.findAll(any(Specification.class), eq(Pageable.unpaged()))).thenReturn(entityPage);
        when(questionMapper.toDto(entity)).thenReturn(dto);

        Page<QuestionDto> result = questionService.listQuestions(criteria);

        assertEquals(1, result.getTotalElements());
        assertSame(dto, result.getContent().getFirst());
    }

    @Test
    void listQuestions_withPageable_usesCriteriaPageable() {
        Pageable pageable = PageRequest.of(1, 5);
        QuestionFilterCriteria criteria = QuestionFilterCriteria.builder()
                .searchText("graph")
                .pageable(pageable)
                .build();
        Question entity = new Question();
        Page<Question> entityPage = new PageImpl<>(List.of(entity), pageable, 6);
        QuestionDto dto = QuestionDto.builder().title("Graph Traversal").build();

        when(questionRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(entityPage);
        when(questionMapper.toDto(entity)).thenReturn(dto);

        Page<QuestionDto> result = questionService.listQuestions(criteria);

        assertEquals(6, result.getTotalElements());
        assertSame(dto, result.getContent().getFirst());
    }

    @Test
    void listQuestions_buildsSpecificationFromProvidedCriteria() {
        Pageable pageable = PageRequest.of(0, 3);
        QuestionFilterCriteria criteria = QuestionFilterCriteria.builder()
                .searchText("tree")
                .pageable(pageable)
                .build();
        @SuppressWarnings("unchecked")
        Specification<Question> specification = org.mockito.Mockito.mock(Specification.class);
        Question entity = new Question();
        Page<Question> entityPage = new PageImpl<>(List.of(entity), pageable, 1);
        QuestionDto dto = QuestionDto.builder().title("Binary Tree").build();

        try (MockedStatic<QuestionSpecifications> specificationsMock = mockStatic(QuestionSpecifications.class)) {
            specificationsMock.when(() -> QuestionSpecifications.byMultipleCriteria(criteria)).thenReturn(specification);
            when(questionRepository.findAll(specification, pageable)).thenReturn(entityPage);
            when(questionMapper.toDto(entity)).thenReturn(dto);

            Page<QuestionDto> result = questionService.listQuestions(criteria);

            assertEquals(1, result.getTotalElements());
            specificationsMock.verify(() -> QuestionSpecifications.byMultipleCriteria(criteria));
            verify(questionRepository).findAll(specification, pageable);
        }
    }

    @Test
    void saveDraft_newDraft_defaultsStatusToInProgress() {
        QuestionDraftDto request = QuestionDraftDto.builder().title("Draft").build();
        QuestionDraft draft = new QuestionDraft();
        QuestionDraft savedDraft = new QuestionDraft();
        QuestionDraftDto response = QuestionDraftDto.builder().draftStatus(DraftStatus.IN_PROGRESS.name()).build();

        when(questionDraftMapper.toEntity(request)).thenReturn(draft);
        when(questionDraftRepository.save(draft)).thenReturn(savedDraft);
        when(questionDraftMapper.toDto(savedDraft)).thenReturn(response);

        QuestionDraftDto result = questionService.saveDraft(request);

        assertSame(response, result);
        assertEquals(DraftStatus.IN_PROGRESS, draft.getDraftStatus());
    }

    @Test
    void saveDraft_existingDraftId_patchesExistingDraft() {
        UUID draftId = UUID.randomUUID();
        QuestionDraftDto request = QuestionDraftDto.builder().id(draftId).title("Revised").build();
        QuestionDraft existingDraft = new QuestionDraft();
        QuestionDraft savedDraft = new QuestionDraft();
        QuestionDraftDto response = QuestionDraftDto.builder().id(draftId).build();

        when(questionDraftRepository.findById(draftId)).thenReturn(Optional.of(existingDraft));
        when(questionDraftRepository.save(existingDraft)).thenReturn(savedDraft);
        when(questionDraftMapper.toDto(savedDraft)).thenReturn(response);

        QuestionDraftDto result = questionService.saveDraft(request);

        assertSame(response, result);
        verify(questionDraftMapper).patchEntity(request, existingDraft);
        verify(questionDraftRepository).save(existingDraft);
        verify(questionDraftMapper, never()).toEntity(request);
    }

    @Test
    void saveDraft_unknownDraftId_createsNewDraftFromMapper() {
        UUID draftId = UUID.randomUUID();
        QuestionDraftDto request = QuestionDraftDto.builder().id(draftId).title("New Draft").build();
        QuestionDraft mappedDraft = new QuestionDraft();
        QuestionDraft savedDraft = new QuestionDraft();
        QuestionDraftDto response = QuestionDraftDto.builder().id(draftId).build();

        when(questionDraftRepository.findById(draftId)).thenReturn(Optional.empty());
        when(questionDraftMapper.toEntity(request)).thenReturn(mappedDraft);
        when(questionDraftRepository.save(mappedDraft)).thenReturn(savedDraft);
        when(questionDraftMapper.toDto(savedDraft)).thenReturn(response);

        QuestionDraftDto result = questionService.saveDraft(request);

        assertSame(response, result);
        verify(questionDraftMapper).patchEntity(request, mappedDraft);
        verify(questionDraftRepository).save(mappedDraft);
    }

    @Test
    void getDraftByQuestionId_existingDraft_returnsMappedDto() {
        UUID questionId = UUID.randomUUID();
        QuestionDraft draft = new QuestionDraft();
        QuestionDraftDto dto = QuestionDraftDto.builder().questionId(questionId).build();

        when(questionDraftRepository.findFirstByQuestionIdOrderByUpdatedAtDesc(questionId)).thenReturn(Optional.of(draft));
        when(questionDraftMapper.toDto(draft)).thenReturn(dto);

        QuestionDraftDto result = questionService.getDraftByQuestionId(questionId);

        assertSame(dto, result);
    }

    @Test
    void getDraftByQuestionId_missingDraft_throwsException() {
        UUID questionId = UUID.randomUUID();
        when(questionDraftRepository.findFirstByQuestionIdOrderByUpdatedAtDesc(questionId)).thenReturn(Optional.empty());

        NoSuchElementException exception = assertThrows(NoSuchElementException.class,
                () -> questionService.getDraftByQuestionId(questionId));

        assertTrue(exception.getMessage().contains(questionId.toString()));
    }

    @Test
    void getDraftById_existingDraft_returnsMappedDto() {
        UUID draftId = UUID.randomUUID();
        QuestionDraft draft = new QuestionDraft();
        QuestionDraftDto dto = QuestionDraftDto.builder().id(draftId).build();

        when(questionDraftRepository.findById(draftId)).thenReturn(Optional.of(draft));
        when(questionDraftMapper.toDto(draft)).thenReturn(dto);

        QuestionDraftDto result = questionService.getDraftById(draftId);

        assertSame(dto, result);
    }

    @Test
    void getDraftById_missingDraft_throwsException() {
        UUID draftId = UUID.randomUUID();
        when(questionDraftRepository.findById(draftId)).thenReturn(Optional.empty());

        NoSuchElementException exception = assertThrows(NoSuchElementException.class,
                () -> questionService.getDraftById(draftId));

        assertTrue(exception.getMessage().contains(draftId.toString()));
    }

    @Test
    void getDraftsByUserId_existingDrafts_returnsMappedPage() {
        Pageable pageable = PageRequest.of(0, 2);
        QuestionDraft draft = new QuestionDraft();
        QuestionDraftDto dto = QuestionDraftDto.builder().createdBy("author").build();
        Page<QuestionDraft> drafts = new PageImpl<>(List.of(draft), pageable, 1);

        when(questionDraftRepository.findAllByCreatedBy("author", pageable)).thenReturn(drafts);
        when(questionDraftMapper.toDto(draft)).thenReturn(dto);

        Page<QuestionDraftDto> result = questionService.getDraftsByUserId("author", pageable);

        assertEquals(1, result.getTotalElements());
        assertSame(dto, result.getContent().getFirst());
    }

    @Test
    void deleteDraft_existingDraft_deletesById() {
        UUID draftId = UUID.randomUUID();
        when(questionDraftRepository.existsById(draftId)).thenReturn(true);

        questionService.deleteDraft(draftId);

        verify(questionDraftRepository).deleteById(draftId);
    }

    @Test
    void deleteDraft_missingDraft_throwsException() {
        UUID draftId = UUID.randomUUID();
        when(questionDraftRepository.existsById(draftId)).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> questionService.deleteDraft(draftId));
        verify(questionDraftRepository, never()).deleteById(draftId);
    }

    @Test
    void deleteDraftsByQuestionId_delegatesToRepository() {
        UUID questionId = UUID.randomUUID();

        questionService.deleteDraftsByQuestionId(questionId);

        verify(questionDraftRepository).deleteByQuestionId(questionId);
    }
}