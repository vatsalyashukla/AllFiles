package com.epam.codevalservice.config;

import com.epam.codevalservice.controller.AssessmentController;
import com.epam.codevalservice.controller.QuestionController;
import com.epam.codevalservice.controller.SubmissionController;
import com.epam.codevalservice.dto.AssessmentResponse;
import com.epam.codevalservice.dto.PagedResponse;
import com.epam.codevalservice.dto.QuestionDto;
import com.epam.codevalservice.dto.SubmissionResponse;
import com.epam.codevalservice.model.SubmissionStatus;
import com.epam.codevalservice.service.AssessmentDetailService;
import com.epam.codevalservice.service.AssessmentService;
import com.epam.codevalservice.service.QuestionService;
import com.epam.codevalservice.service.SubmissionService;
import com.epam.codevalservice.service.impl.CustomUserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        QuestionController.class,
        AssessmentController.class,
        SubmissionController.class
})
@Import(SecurityConfig.class)
class AdminRoleAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomUserDetailsServiceImpl customUserDetailsService;

    @MockitoBean
    private QuestionService questionService;

    @MockitoBean
    private AssessmentService assessmentService;

    @MockitoBean
    private AssessmentDetailService assessmentDetailService;

    @MockitoBean
    private SubmissionService submissionService;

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
    void questionsList_nonAdminUser_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/questions")
                        .with(user("user@epam.com").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void questionsList_adminUser_returns200() throws Exception {
        Page<QuestionDto> page = new PageImpl<>(List.of());
        when(questionService.listQuestions(any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/questions")
                        .with(user("admin@epam.com").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void assessmentsList_nonAdminUser_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/assessments")
                        .with(user("user@epam.com").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void assessmentsList_adminUser_returns200() throws Exception {
        PagedResponse<AssessmentResponse> emptyPage = new PagedResponse<>(List.of(), 0, 20, 0, 0);
        when(assessmentService.listAssessments(eq(null), eq(null), any())).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/assessments")
                        .with(user("admin@epam.com").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void submissionDetail_nonOwnerUser_returns403() throws Exception {
        SubmissionResponse response = new SubmissionResponse(
                "sub-1",
                "other@epam.com",
                "java",
                null,
                SubmissionStatus.QUEUED,
                null,
                null,
                null,
                null);
        when(submissionService.getSubmission("sub-1")).thenReturn(response);

        mockMvc.perform(get("/api/v1/submissions/sub-1")
                        .with(user("user@epam.com").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void submissionDetail_ownerUser_returns200() throws Exception {
        SubmissionResponse response = new SubmissionResponse(
                "sub-1",
                "user@epam.com",
                "java",
                null,
                SubmissionStatus.QUEUED,
                null,
                null,
                null,
                null);
        when(submissionService.getSubmission("sub-1")).thenReturn(response);

        mockMvc.perform(get("/api/v1/submissions/sub-1")
                        .with(user("user@epam.com").roles("USER")))
                .andExpect(status().isOk());
    }

    @Test
    void submissionDetail_adminUser_returns200() throws Exception {
        SubmissionResponse response = new SubmissionResponse(
                "sub-1",
                "admin@epam.com",
                "java",
                null,
                SubmissionStatus.QUEUED,
                null,
                null,
                null,
                null);
        when(submissionService.getSubmission("sub-1")).thenReturn(response);

        mockMvc.perform(get("/api/v1/submissions/sub-1")
                        .with(user("admin@epam.com").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void listSubmissions_nonAdminWithoutUserId_defaultsToAuthenticatedUser() throws Exception {
        PagedResponse<SubmissionResponse> emptyPage = new PagedResponse<>(List.of(), 0, 20, 0, 0);
        when(submissionService.listSubmissions(eq("user@epam.com"), eq(null), any())).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/submissions")
                        .with(user("user@epam.com").roles("USER")))
                .andExpect(status().isOk());

        verify(submissionService).listSubmissions(eq("user@epam.com"), eq(null), any());
    }

    @Test
    void listSubmissions_nonAdminWithOwnUserId_returns200() throws Exception {
        PagedResponse<SubmissionResponse> emptyPage = new PagedResponse<>(List.of(), 0, 20, 0, 0);
        when(submissionService.listSubmissions(eq("user@epam.com"), eq(null), any())).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/submissions")
                        .param("userId", "user@epam.com")
                        .with(user("user@epam.com").roles("USER")))
                .andExpect(status().isOk());
    }

    @Test
    void listSubmissions_nonAdminWithDifferentUserId_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/submissions")
                        .param("userId", "other@epam.com")
                        .with(user("user@epam.com").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void listSubmissions_adminWithoutUserId_returns200() throws Exception {
        PagedResponse<SubmissionResponse> emptyPage = new PagedResponse<>(List.of(), 0, 20, 0, 0);
        when(submissionService.listSubmissions(eq(null), eq(null), any())).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/submissions")
                        .with(user("admin@epam.com").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void deleteSubmission_nonAdminUser_returns403() throws Exception {
        mockMvc.perform(delete("/api/v1/submissions/sub-1")
                        .with(user("user@epam.com").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteSubmission_adminUser_returns204() throws Exception {
        doNothing().when(submissionService).deleteSubmission("sub-1");

        mockMvc.perform(delete("/api/v1/submissions/sub-1")
                        .with(user("admin@epam.com").roles("ADMIN")))
                .andExpect(status().isNoContent());
    }
}

