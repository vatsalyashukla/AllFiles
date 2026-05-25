package com.epam.codevalservice.controller;

import com.epam.codevalservice.config.JwtAuthenticationFilter;
import com.epam.codevalservice.config.SecurityConfig;
import com.epam.codevalservice.dto.QuestionDraftDto;
import com.epam.codevalservice.dto.QuestionDto;
import com.epam.codevalservice.model.DraftStatus;
import com.epam.codevalservice.model.QuestionFilterCriteria;
import com.epam.codevalservice.model.QuestionStatus;
import com.epam.codevalservice.model.QuestionType;
import com.epam.codevalservice.service.QuestionService;
import com.epam.codevalservice.service.impl.CustomUserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuestionController.class)
@Import(SecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(roles = "ADMIN")
class QuestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuestionService questionService;

        @MockitoBean
        private JwtAuthenticationFilter jwtAuthenticationFilter;

        @MockitoBean
        private CustomUserDetailsServiceImpl customUserDetailsService;

        @BeforeEach
        void allowJwtFilterToContinueChain() throws Exception {
                doAnswer(invocation -> {
                        ServletRequest request = invocation.getArgument(0);
                        ServletResponse response = invocation.getArgument(1);
                        FilterChain filterChain = invocation.getArgument(2);
                        filterChain.doFilter(request, response);
                        return null;
                }).when(jwtAuthenticationFilter)
                                .doFilter(any(ServletRequest.class), any(ServletResponse.class), any(FilterChain.class));
        }

    @Test
    void createQuestion_validRequest_returns201WithBody() throws Exception {
        UUID id = UUID.randomUUID();
        QuestionDto response = QuestionDto.builder().id(id).title("Binary Trees")
                .status(QuestionStatus.PUBLISHED).build();

        when(questionService.createQuestion(any(QuestionDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Binary Trees\",\"codingQuestion\":\"Desc\",\"questionType\":\"SHORT_ANSWER\",\"difficulty\":\"BEGINNER\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.status").value("PUBLISHED"));
    }

    @Test
    void createQuestion_missingRequiredField_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codingQuestion\":\"Desc\",\"questionType\":\"SHORT_ANSWER\",\"difficulty\":\"BEGINNER\"}"))
                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("title is required"));
    }

    @Test
    void getQuestion_existingId_returns200WithBody() throws Exception {
        UUID id = UUID.randomUUID();
        QuestionDto response = QuestionDto.builder().id(id).title("Binary Trees").build();

        when(questionService.getQuestionById(id)).thenReturn(response);

        mockMvc.perform(get("/api/v1/questions/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("Binary Trees"));
    }

    @Test
    void getQuestion_unknownId_returns404WithErrorBody() throws Exception {
        UUID id = UUID.randomUUID();
        when(questionService.getQuestionById(id))
                .thenThrow(new NoSuchElementException("Question not found: " + id));

        mockMvc.perform(get("/api/v1/questions/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void updateQuestion_existingId_returns200() throws Exception {
        UUID id = UUID.randomUUID();
        QuestionDto response = QuestionDto.builder().id(id).title("Updated Title").build();

        when(questionService.updateQuestion(eq(id), any(QuestionDto.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/questions/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                                                .content("{\"title\":\"Updated Title\",\"codingQuestion\":\"Updated Desc\",\"questionType\":\"SHORT_ANSWER\",\"difficulty\":\"ADVANCED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"));
    }

        @Test
        void updateQuestion_missingRequiredField_returns400() throws Exception {
                UUID id = UUID.randomUUID();

                mockMvc.perform(put("/api/v1/questions/{id}", id)
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content("{\"title\":\"Updated Title\",\"codingQuestion\":\"Updated Desc\",\"questionType\":\"SHORT_ANSWER\"}"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.message").value("difficulty is required"));
        }

    @Test
    void updateQuestion_unknownId_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(questionService.updateQuestion(eq(id), any(QuestionDto.class)))
                .thenThrow(new NoSuchElementException("Question not found: " + id));

        mockMvc.perform(put("/api/v1/questions/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated Title\",\"codingQuestion\":\"Updated Desc\",\"questionType\":\"SHORT_ANSWER\",\"difficulty\":\"ADVANCED\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void patchQuestion_partialFields_returns200() throws Exception {
        UUID id = UUID.randomUUID();
        QuestionDto response = QuestionDto.builder().id(id).language("python").build();

        when(questionService.patchQuestion(eq(id), any(QuestionDto.class))).thenReturn(response);

        mockMvc.perform(patch("/api/v1/questions/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"language\":\"python\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.language").value("python"));
    }

    @Test
    void patchQuestion_unknownId_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(questionService.patchQuestion(eq(id), any(QuestionDto.class)))
                .thenThrow(new NoSuchElementException("Question not found: " + id));

        mockMvc.perform(patch("/api/v1/questions/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteQuestion_existingId_returns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/questions/{id}", id))
                .andExpect(status().isNoContent());

        verify(questionService).deleteQuestion(id);
    }

    @Test
    void deleteQuestion_unknownId_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new NoSuchElementException("Question not found: " + id))
                .when(questionService).deleteQuestion(id);

        mockMvc.perform(delete("/api/v1/questions/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void archiveQuestion_existingId_returns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(patch("/api/v1/questions/{id}/archive", id))
                .andExpect(status().isNoContent());

        verify(questionService).softDeleteQuestion(id);
    }

    @Test
    void archiveQuestion_unknownId_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new NoSuchElementException("Question not found: " + id))
                .when(questionService).softDeleteQuestion(id);

        mockMvc.perform(patch("/api/v1/questions/{id}/archive", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void listQuestions_noFilters_returns200WithPage() throws Exception {
        QuestionDto dto = QuestionDto.builder().title("Graph Traversal").build();
        Page<QuestionDto> page = new PageImpl<>(List.of(dto), PageRequest.of(0, 20), 1);

        when(questionService.listQuestions(any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Graph Traversal"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void listQuestions_withValidEnumFilters_returns200() throws Exception {
        Page<QuestionDto> page = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        when(questionService.listQuestions(any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/questions")
                        .param("questionType", QuestionType.MULTIPLE_CHOICE.name())
                        .param("difficulty", "BEGINNER")
                        .param("status", QuestionStatus.PUBLISHED.name())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        ArgumentCaptor<QuestionFilterCriteria> criteriaCaptor = ArgumentCaptor.forClass(QuestionFilterCriteria.class);
        verify(questionService).listQuestions(criteriaCaptor.capture());

        QuestionFilterCriteria capturedCriteria = criteriaCaptor.getValue();
        assertEquals(QuestionType.MULTIPLE_CHOICE, capturedCriteria.getQuestionType());
        assertEquals(com.epam.codevalservice.model.DifficultyLevel.BEGINNER,
                capturedCriteria.getDifficulty());
        assertEquals(QuestionStatus.PUBLISHED, capturedCriteria.getStatus());
        assertEquals(0, capturedCriteria.getPageable().getPageNumber());
        assertEquals(10, capturedCriteria.getPageable().getPageSize());
    }

    @Test
    void listQuestions_forwardsAllFilterParametersWithoutOverrides() throws Exception {
        Page<QuestionDto> page = new PageImpl<>(List.of(), PageRequest.of(2, 5), 0);
        when(questionService.listQuestions(any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/questions")
                        .param("questionType", QuestionType.CODE_COMPLETION.name())
                        .param("difficulty", "ADVANCED")
                        .param("tags", "java", "algorithms")
                        .param("status", QuestionStatus.DEPRECATED.name())
                        .param("language", "Java")
                        .param("searchText", "dynamic programming")
                        .param("createdAfter", "2026-01-01T00:00:00Z")
                        .param("createdBefore", "2026-12-31T23:59:59Z")
                        .param("includeDeprecated", "true")
                        .param("page", "2")
                        .param("size", "5")
                        .param("sort", "updatedAt,asc"))
                .andExpect(status().isOk());

        ArgumentCaptor<QuestionFilterCriteria> criteriaCaptor = ArgumentCaptor.forClass(QuestionFilterCriteria.class);
        verify(questionService).listQuestions(criteriaCaptor.capture());

        QuestionFilterCriteria capturedCriteria = criteriaCaptor.getValue();
        assertEquals(QuestionType.CODE_COMPLETION, capturedCriteria.getQuestionType());
        assertEquals(com.epam.codevalservice.model.DifficultyLevel.ADVANCED,
                capturedCriteria.getDifficulty());
        assertEquals(Set.of("java", "algorithms"), capturedCriteria.getTags());
        assertEquals(QuestionStatus.DEPRECATED, capturedCriteria.getStatus());
        assertEquals("Java", capturedCriteria.getLanguage());
        assertEquals("dynamic programming", capturedCriteria.getSearchText());
        assertEquals("2026-01-01T00:00:00Z", capturedCriteria.getCreatedAfter().toString());
        assertEquals("2026-12-31T23:59:59Z", capturedCriteria.getCreatedBefore().toString());
        assertEquals(true, capturedCriteria.isIncludeDeprecated());
        assertEquals(2, capturedCriteria.getPageable().getPageNumber());
        assertEquals(5, capturedCriteria.getPageable().getPageSize());
        assertEquals("updatedAt: ASC", capturedCriteria.getPageable().getSort().toString());
    }

    @Test
    void listQuestions_invalidEnumValue_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/questions")
                        .param("questionType", "INVALID_TYPE"))
                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void listQuestions_pageSizeExceedsMax_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/questions")
                        .param("size", "101"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void saveDraft_validRequest_returns201WithDraftStatus() throws Exception {
        QuestionDraftDto response = QuestionDraftDto.builder()
                .id(UUID.randomUUID())
                .title("My Draft")
                .draftStatus(DraftStatus.IN_PROGRESS.name())
                .build();

        when(questionService.saveDraft(any(QuestionDraftDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/questions/drafts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"My Draft\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.draftStatus").value("IN_PROGRESS"));
    }

    @Test
    void saveDraft_incompletePayload_isAcceptedForDraftFlow() throws Exception {
        QuestionDraftDto response = QuestionDraftDto.builder()
                .id(UUID.randomUUID())
                .draftStatus(DraftStatus.IN_PROGRESS.name())
                .build();

        when(questionService.saveDraft(any(QuestionDraftDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/questions/drafts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.draftStatus").value("IN_PROGRESS"));
    }

    @Test
    void updateDraft_existingDraftId_returns200() throws Exception {
        UUID draftId = UUID.randomUUID();
        QuestionDraftDto response = QuestionDraftDto.builder().id(draftId).title("Revised Draft").build();

        when(questionService.saveDraft(any(QuestionDraftDto.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/questions/drafts/{draftId}", draftId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Revised Draft\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(draftId.toString()));
    }

        @Test
        void updateDraft_unknownDraftId_createsOrUpdatesThroughDraftFlow() throws Exception {
                UUID draftId = UUID.randomUUID();
                QuestionDraftDto response = QuestionDraftDto.builder().id(draftId).draftStatus(DraftStatus.IN_PROGRESS.name()).build();

                when(questionService.saveDraft(any(QuestionDraftDto.class))).thenReturn(response);

                mockMvc.perform(put("/api/v1/questions/drafts/{draftId}", draftId)
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content("{}"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(draftId.toString()));
        }

    @Test
    void getDraft_existingDraftId_returns200() throws Exception {
        UUID draftId = UUID.randomUUID();
        QuestionDraftDto response = QuestionDraftDto.builder().id(draftId).build();

        when(questionService.getDraftById(draftId)).thenReturn(response);

        mockMvc.perform(get("/api/v1/questions/drafts/{draftId}", draftId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(draftId.toString()));
    }

    @Test
    void getDraft_unknownDraftId_returns404() throws Exception {
        UUID draftId = UUID.randomUUID();
        when(questionService.getDraftById(draftId))
                .thenThrow(new NoSuchElementException("Draft not found: " + draftId));

        mockMvc.perform(get("/api/v1/questions/drafts/{draftId}", draftId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    // ─────────────────────────────────────────────────────────
    // GET /api/v1/questions/{id}/draft
    // ─────────────────────────────────────────────────────────

    @Test
    void getDraftByQuestionId_existingQuestion_returns200() throws Exception {
        UUID qId = UUID.randomUUID();
        QuestionDraftDto response = QuestionDraftDto.builder().questionId(qId).build();

        when(questionService.getDraftByQuestionId(qId)).thenReturn(response);

        mockMvc.perform(get("/api/v1/questions/{id}/draft", qId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionId").value(qId.toString()));
    }

    @Test
    void getDraftByQuestionId_noDraftExists_returns404() throws Exception {
        UUID qId = UUID.randomUUID();
        when(questionService.getDraftByQuestionId(qId))
                .thenThrow(new NoSuchElementException("No draft found for question: " + qId));

        mockMvc.perform(get("/api/v1/questions/{id}/draft", qId))
                .andExpect(status().isNotFound());
    }

    // ─────────────────────────────────────────────────────────
    // GET /api/v1/questions/drafts?userId=...
    // ─────────────────────────────────────────────────────────

    @Test
    void getDraftsByUser_validUserId_returns200WithPage() throws Exception {
        QuestionDraftDto dto = QuestionDraftDto.builder().createdBy("user-42").build();
        Page<QuestionDraftDto> page = new PageImpl<>(List.of(dto), PageRequest.of(0, 20), 1);

        when(questionService.getDraftsByUserId(eq("user-42"), any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/questions/drafts").param("userId", "user-42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].createdBy").value("user-42"));
    }

        @Test
        void getDraftsByUser_missingUserId_returns400() throws Exception {
                mockMvc.perform(get("/api/v1/questions/drafts"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
        }

    @Test
    void deleteDraft_existingDraftId_returns204() throws Exception {
        UUID draftId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/questions/drafts/{draftId}", draftId))
                .andExpect(status().isNoContent());

        verify(questionService).deleteDraft(draftId);
    }

    @Test
    void deleteDraft_unknownDraftId_returns404() throws Exception {
        UUID draftId = UUID.randomUUID();
        doThrow(new NoSuchElementException("Draft not found: " + draftId))
                .when(questionService).deleteDraft(draftId);

        mockMvc.perform(delete("/api/v1/questions/drafts/{draftId}", draftId))
                .andExpect(status().isNotFound());
    }

    // ─────────────────────────────────────────────────────────
    // DELETE /api/v1/questions/{id}/drafts
    // ─────────────────────────────────────────────────────────

    @Test
    void deleteDraftsByQuestion_validId_returns204() throws Exception {
        UUID qId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/questions/{id}/drafts", qId))
                .andExpect(status().isNoContent());

        verify(questionService).deleteDraftsByQuestionId(qId);
    }
}
