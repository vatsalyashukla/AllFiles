package com.epam.codevalservice.controller;

import com.epam.codevalservice.dto.GenerateQuestionRequest;
import com.epam.codevalservice.dto.GeneratedQuestionResponse;
import com.epam.codevalservice.dto.TestCaseDTO;
import com.epam.codevalservice.exception.AIServiceUnavailableException;
import com.epam.codevalservice.exception.GlobalExceptionHandler;
import com.epam.codevalservice.service.QuestionGenerationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class QuestionGenerationControllerTest {

    private MockMvc mockMvc;

        private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

        @Mock
    private QuestionGenerationService questionGenerationService;

        @InjectMocks
        private QuestionGenerationController questionGenerationController;

        @BeforeEach
        void setUp() {
                LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
                validator.afterPropertiesSet();

                mockMvc = MockMvcBuilders.standaloneSetup(questionGenerationController)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .setMessageConverters(new JacksonJsonHttpMessageConverter())
                                .setValidator(validator)
                                .build();
        }

    @Test
    void generateQuestion_validInput_returnsOk() throws Exception {
        GeneratedQuestionResponse response = GeneratedQuestionResponse.builder()
                .codingQuestion("Implement breadth-first search traversal for a binary tree.")
                .sampleCode("public List<List<Integer>> levelOrder(TreeNode root) { return result; }")
                .sampleTestCases(List.of(TestCaseDTO.builder()
                        .input("[3,9,20,null,null,15,7]")
                        .expectedOutput("[[3],[9,20],[15,7]]")
                        .explanation("Level-order traversal")
                        .build()))
                .hiddenEdgeTestCases(List.of(TestCaseDTO.builder()
                        .input("[]")
                        .expectedOutput("[]")
                        .explanation("Empty tree")
                        .build()))
                .validationResult("VALID")
                .confidenceScore(0.94)
                .warningMessages(List.of("Edge cases were inferred from the prompt"))
                .build();

        when(questionGenerationService.generateQuestion(any(GenerateQuestionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/question/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codingQuestion").value("Implement breadth-first search traversal for a binary tree."))
                .andExpect(jsonPath("$.validationResult").value("VALID"))
                .andExpect(jsonPath("$.sampleTestCases[0].expectedOutput").value("[[3],[9,20],[15,7]]"))
                .andExpect(jsonPath("$.hiddenEdgeTestCases[0].expectedOutput").value("[]"));

        verify(questionGenerationService).generateQuestion(any(GenerateQuestionRequest.class));
    }

    @Test
    void generateQuestion_invalidInput_returnsBadRequest() throws Exception {
        GenerateQuestionRequest request = validRequest();
                request.setDifficulty(null);

        mockMvc.perform(post("/api/v1/question/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.violations").isArray());

        verifyNoInteractions(questionGenerationService);
    }

    @Test
    void generateQuestion_serviceThrows_returnsServiceUnavailable() throws Exception {
        when(questionGenerationService.generateQuestion(any(GenerateQuestionRequest.class)))
                .thenThrow(new AIServiceUnavailableException("AI service temporarily unavailable"));

        mockMvc.perform(post("/api/v1/question/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().string("Retry-After", "60"))
                .andExpect(jsonPath("$.error").value("AI_SERVICE_UNAVAILABLE"))
                .andExpect(jsonPath("$.message").value("AI service temporarily unavailable"));

        verify(questionGenerationService).generateQuestion(any(GenerateQuestionRequest.class));
    }

    private GenerateQuestionRequest validRequest() {
        return GenerateQuestionRequest.builder()
                .topic("Graph Algorithms")
                .subtopic("BFS")
                .difficulty("INTERMEDIATE")
                .customInput("Use BFS on a binary tree")
                .numberOfTestCases(3)
                .build();
    }
}