package com.epam.codevalservice.controller;

import com.epam.codevalservice.dto.PagedResponse;
import com.epam.codevalservice.dto.SubmissionRequest;
import com.epam.codevalservice.dto.SubmissionResponse;
import com.epam.codevalservice.exception.GlobalExceptionHandler;
import com.epam.codevalservice.exception.ResourceNotFoundException;
import com.epam.codevalservice.model.SubmissionStatus;
import com.epam.codevalservice.service.SubmissionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SubmissionControllerTest {

    private MockMvc mockMvc;

        private final ObjectMapper objectMapper = new ObjectMapper();

    private SubmissionService submissionService;

        @BeforeEach
        void setUp() {
                submissionService = mock(SubmissionService.class);
                SubmissionController controller = new SubmissionController(submissionService);
                mockMvc = MockMvcBuilders.standaloneSetup(controller)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .build();
        }

    @Test
    void createSubmission_validInput_returns2xx() throws Exception {
        SubmissionRequest request = new SubmissionRequest("java", "class Main {}\n", null, "user-1", null);

        SubmissionResponse response = new SubmissionResponse(
                "sub-1",
                "user-1",
                "java",
                null,
                SubmissionStatus.QUEUED,
                null,
                null,
                null,
                null);

        when(submissionService.createSubmission(any(SubmissionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.submissionId").value("sub-1"));
    }

    @Test
    void createSubmission_invalidInput_returns4xx() throws Exception {
        SubmissionRequest request = new SubmissionRequest("", "", null, "", null);

        mockMvc.perform(post("/api/v1/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createSubmission_serviceThrows_returns5xx() throws Exception {
        SubmissionRequest request = new SubmissionRequest("java", "class Main {}\n", null, "user-1", null);

        when(submissionService.createSubmission(any(SubmissionRequest.class)))
                .thenThrow(new RuntimeException("unexpected"));

        mockMvc.perform(post("/api/v1/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("INTERNAL_ERROR"));
    }

    @Test
    void getSubmission_validInput_returns2xx() throws Exception {
        SubmissionResponse response = new SubmissionResponse(
                "sub-1",
                null,
                null,
                null,
                SubmissionStatus.COMPLETED,
                null,
                null,
                null,
                null);

        when(submissionService.getSubmission("sub-1")).thenReturn(response);

        mockMvc.perform(get("/api/v1/submissions/sub-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.submissionId").value("sub-1"));
    }

    @Test
    void getSubmission_invalidInput_returns4xx() throws Exception {
        when(submissionService.getSubmission("missing"))
                .thenThrow(new ResourceNotFoundException("not found"));

        mockMvc.perform(get("/api/v1/submissions/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void getSubmission_serviceThrows_returns5xx() throws Exception {
        when(submissionService.getSubmission("sub-1"))
                .thenThrow(new RuntimeException("unexpected"));

        mockMvc.perform(get("/api/v1/submissions/sub-1"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void listSubmissions_validInput_returns2xx() throws Exception {
        SubmissionResponse row = new SubmissionResponse("sub-1", null, null, null, null, null, null, null, null);
        PagedResponse<SubmissionResponse> response = new PagedResponse<>(
                List.of(row),
                0,
                20,
                1,
                1);

        when(submissionService.listSubmissions(anyString(), any(), any())).thenReturn(response);

        mockMvc.perform(get("/api/v1/submissions")
                        .param("userId", "user-1")
                        .param("status", "QUEUED")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void listSubmissions_invalidInput_returns4xx() throws Exception {
        mockMvc.perform(get("/api/v1/submissions")
                        .param("status", "UNKNOWN"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
        }

        @Test
        void listSubmissions_invalidPagination_returns4xx() throws Exception {
                mockMvc.perform(get("/api/v1/submissions")
                                                .param("page", "-1")
                                                .param("size", "0"))
                                .andExpect(status().isBadRequest())
                                        .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void listSubmissions_serviceThrows_returns5xx() throws Exception {
        when(submissionService.listSubmissions(any(), any(), any()))
                .thenThrow(new RuntimeException("unexpected"));

        mockMvc.perform(get("/api/v1/submissions")
                        .param("status", "QUEUED"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void deleteSubmission_validInput_returns2xx() throws Exception {
        doNothing().when(submissionService).deleteSubmission("sub-1");

        mockMvc.perform(delete("/api/v1/submissions/sub-1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteSubmission_invalidInput_returns4xx() throws Exception {
        doThrow(new ResourceNotFoundException("not found"))
                .when(submissionService).deleteSubmission("missing");

        mockMvc.perform(delete("/api/v1/submissions/missing"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteSubmission_serviceThrows_returns5xx() throws Exception {
        doThrow(new RuntimeException("unexpected"))
                .when(submissionService).deleteSubmission("sub-1");

        mockMvc.perform(delete("/api/v1/submissions/sub-1"))
                .andExpect(status().isInternalServerError());
    }
}
