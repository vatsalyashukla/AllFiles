package com.epam.codevalservice.controller;

import com.epam.codevalservice.dto.AssessmentRequest;
import com.epam.codevalservice.dto.AssessmentResponse;
import com.epam.codevalservice.dto.PagedResponse;
import com.epam.codevalservice.dto.ScoringRuleDto;
import com.epam.codevalservice.exception.GlobalExceptionHandler;
import com.epam.codevalservice.exception.ResourceNotFoundException;
import com.epam.codevalservice.model.AssessmentTemplate;
import com.epam.codevalservice.model.Difficulty;
import com.epam.codevalservice.model.ScoringRuleType;
import com.epam.codevalservice.service.AssessmentDetailService;
import com.epam.codevalservice.service.AssessmentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skyscreamer.jsonassert.JSONAssert;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AssessmentControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Mock
    private AssessmentService assessmentService;

    @Mock
    private AssessmentDetailService assessmentDetailService;

    @BeforeEach
    void setUp() {
        AssessmentController controller = new AssessmentController(assessmentService, assessmentDetailService);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new JacksonJsonHttpMessageConverter())
                .setValidator(validator)
                .build();
    }

    @Test
    void createAssessment_validInput_returns201() throws Exception {
        AssessmentResponse response = response("assessment-1", "Assessment One");
        when(assessmentService.createAssessment(any(AssessmentRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("assessment-1"))
                .andExpect(jsonPath("$.title").value("Assessment One"));
    }

    @Test
    void createAssessment_invalidInput_returns400WithViolations() throws Exception {
        AssessmentRequest request = new AssessmentRequest(
                " ",
                "Assessment description",
                Difficulty.ADVANCED,
                AssessmentTemplate.CODING,
                90,
                3,
                70.0,
                List.of(),
                List.of(new ScoringRuleDto("sr-1", ScoringRuleType.WEIGHTED, 0.5, "q-1", 0.0, 100.0)));

        mockMvc.perform(post("/api/v1/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.violations").isArray())
                .andExpect(jsonPath("$.violations[?(@.field == 'title')]").exists());
    }

    @Test
    void createAssessment_blankQuestionIdElement_returns400WithViolations() throws Exception {
        AssessmentRequest request = new AssessmentRequest(
                "Assessment One",
                "Assessment description",
                Difficulty.ADVANCED,
                AssessmentTemplate.CODING,
                90,
                3,
                70.0,
                List.of("q-1", " "),
                List.of(new ScoringRuleDto("sr-1", ScoringRuleType.WEIGHTED, 0.5, "q-1", 0.0, 100.0)));

        mockMvc.perform(post("/api/v1/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.violations").isArray());
    }

    @Test
    void createAssessment_nullScoringRuleElement_returns400WithViolations() throws Exception {
        AssessmentRequest request = new AssessmentRequest(
                "Assessment One",
                "Assessment description",
                Difficulty.ADVANCED,
                AssessmentTemplate.CODING,
                90,
                3,
                70.0,
                List.of("q-1", "q-2"),
                java.util.Collections.singletonList(null));

        mockMvc.perform(post("/api/v1/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.violations").isArray());
    }

    @Test
    void getAssessment_validInput_returns200() throws Exception {
        when(assessmentService.getAssessment("assessment-1"))
                .thenReturn(response("assessment-1", "Assessment One"));

        mockMvc.perform(get("/api/v1/assessments/assessment-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("assessment-1"))
                .andExpect(jsonPath("$.questionIds[0]").value("q-1"));
    }

    @Test
    void getAssessment_missingAssessment_returns404() throws Exception {
        when(assessmentService.getAssessment("missing"))
                .thenThrow(new ResourceNotFoundException("Assessment not found with id: missing"));

        mockMvc.perform(get("/api/v1/assessments/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void updateAssessment_roundTripStrictJson_matchesGetResponse() throws Exception {
        AssessmentResponse response = response("assessment-1", "Updated Assessment");
        when(assessmentService.updateAssessment(eq("assessment-1"), any(AssessmentRequest.class))).thenReturn(response);
        when(assessmentService.getAssessment("assessment-1")).thenReturn(response);

        MvcResult putResult = mockMvc.perform(put("/api/v1/assessments/assessment-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isOk())
                .andReturn();

        MvcResult getResult = mockMvc.perform(get("/api/v1/assessments/assessment-1"))
                .andExpect(status().isOk())
                .andReturn();

        JSONAssert.assertEquals(
                putResult.getResponse().getContentAsString(),
                getResult.getResponse().getContentAsString(),
                true);
    }

    @Test
    void deleteAssessment_validInput_returns204() throws Exception {
        doNothing().when(assessmentService).deleteAssessment("assessment-1");

        mockMvc.perform(delete("/api/v1/assessments/assessment-1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void listAssessments_validInput_returns200() throws Exception {
        PagedResponse<AssessmentResponse> response = new PagedResponse<>(
                List.of(response("assessment-1", "Assessment One")),
                0,
                20,
                1,
                1);
        when(assessmentService.listAssessments(eq(Difficulty.ADVANCED), eq(AssessmentTemplate.CODING), any()))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/assessments")
                        .param("page", "0")
                        .param("size", "20")
                        .param("difficulty", "ADVANCED")
                        .param("template", "CODING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value("assessment-1"));
    }

    @Test
    void createAssessment_duplicateTitle_returnsSanitized409Message() throws Exception {
        when(assessmentService.createAssessment(any(AssessmentRequest.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate", new RuntimeException("UK_assessments_title")));

        mockMvc.perform(post("/api/v1/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("Constraint violation"));
    }

    private AssessmentRequest validRequest() {
        return new AssessmentRequest(
                "Assessment One",
                "Assessment description",
                Difficulty.ADVANCED,
                AssessmentTemplate.CODING,
                90,
                3,
                70.0,
                List.of("q-1", "q-2"),
                List.of(new ScoringRuleDto("sr-1", ScoringRuleType.WEIGHTED, 0.5, "q-1", 0.0, 100.0)));
    }

    private AssessmentResponse response(String id, String title) {
        return new AssessmentResponse(
                id,
                title,
                "Assessment description",
                Difficulty.ADVANCED,
                AssessmentTemplate.CODING,
                90,
                3,
                70.0,
                List.of("q-1", "q-2"),
                List.of(new ScoringRuleDto("sr-1", ScoringRuleType.WEIGHTED, 0.5, "q-1", 0.0, 100.0)),
                LocalDateTime.of(2026, 5, 8, 10, 0, 0),
                LocalDateTime.of(2026, 5, 8, 10, 5, 0));
    }
}
