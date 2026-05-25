package com.epam.codevalservice.controller;

import com.epam.codevalservice.dto.ResultResponse;
import com.epam.codevalservice.exception.GlobalExceptionHandler;
import com.epam.codevalservice.exception.ResourceNotFoundException;
import com.epam.codevalservice.model.EvaluationResult;
import com.epam.codevalservice.model.SubmissionStatus;
import com.epam.codevalservice.service.ResultService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ResultControllerTest {

    private MockMvc mockMvc;

    private ResultService resultService;

        @BeforeEach
        void setUp() {
                resultService = mock(ResultService.class);
                ResultController controller = new ResultController(resultService);
                mockMvc = MockMvcBuilders.standaloneSetup(controller)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .build();
        }

    @Test
    void getResult_validInput_returns2xx() throws Exception {
        ResultResponse response = new ResultResponse(
                "sub-1",
                SubmissionStatus.COMPLETED,
                EvaluationResult.PASSED,
                null,
                null,
                null,
                null);

        when(resultService.getResult("sub-1")).thenReturn(response);

        mockMvc.perform(get("/api/v1/results/sub-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.submissionId").value("sub-1"));
    }

    @Test
    void getResult_invalidInput_returns4xx() throws Exception {
        when(resultService.getResult("missing"))
                .thenThrow(new ResourceNotFoundException("missing"));

        mockMvc.perform(get("/api/v1/results/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void getResult_serviceThrows_returns5xx() throws Exception {
        when(resultService.getResult("sub-1")).thenThrow(new RuntimeException("unexpected"));

        mockMvc.perform(get("/api/v1/results/sub-1"))
                .andExpect(status().isInternalServerError());
    }
}
