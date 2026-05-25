package com.epam.codevalservice.integration;

import com.epam.codevalservice.config.AIServiceProperties;
import com.epam.codevalservice.dto.GenerateQuestionRequest;
import com.epam.codevalservice.dto.GeneratedQuestionResponse;
import com.epam.codevalservice.dto.TestCaseDTO;
import com.epam.codevalservice.exception.AIServiceUnavailableException;
import com.epam.codevalservice.exception.GenerationFailedException;
import com.epam.codevalservice.exception.RequestTimeoutException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AIServiceAdapterTest {

    @Mock
    private RestClient aiRestClient;

    @Mock
    private RestClient.RequestBodyUriSpec requestSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    private AIServiceProperties properties;
    private AIServiceAdapter aiServiceAdapter;

    @BeforeEach
    void setUp() {
        properties = new AIServiceProperties();
        properties.setEnabled(true);
        properties.setRetryMaxAttempts(1);
        properties.setRetryBackoffMultiplier(1.0);
        properties.setCircuitBreakerThreshold(5);
        properties.setCircuitBreakerWindowSeconds(30);
        properties.setTimeoutSeconds(5);

        aiServiceAdapter = new AIServiceAdapter(aiRestClient, properties);

        lenient().when(aiRestClient.post()).thenReturn(requestSpec);
                lenient().when(requestSpec.uri("/api/v1/question/generate")).thenReturn(requestSpec);
        lenient().when(requestSpec.contentType(MediaType.APPLICATION_JSON)).thenReturn(requestSpec);
                lenient().when(requestSpec.body(any(GenerateQuestionRequest.class))).thenReturn(requestSpec);
        lenient().when(requestSpec.retrieve()).thenReturn(responseSpec);
    }

    @Test
    void generateQuestion_disabledIntegration_throwsUnavailableException() {
        properties.setEnabled(false);

        GenerateQuestionRequest request = validRequest();
        AIServiceUnavailableException thrown = assertThrows(AIServiceUnavailableException.class,
                () -> aiServiceAdapter.generateQuestion(request));

        assertThat(thrown.getMessage()).isEqualTo("AI service integration is disabled");
        verify(aiRestClient, never()).post();
    }

    @Test
    void generateQuestion_validRequest_returnsResponse() {
        GeneratedQuestionResponse expectedResponse = GeneratedQuestionResponse.builder()
                .codingQuestion("Implement breadth-first search traversal for a binary tree.")
                .sampleCode("public List<List<Integer>> levelOrder(TreeNode root) { return result; }")
                .sampleTestCases(List.of(TestCaseDTO.builder().input("input").expectedOutput("output").explanation("sample case").build()))
                .hiddenEdgeTestCases(List.of(TestCaseDTO.builder().input("[]").expectedOutput("[]").explanation("edge case").build()))
                .validationResult("VALID")
                .confidenceScore(0.94)
                .warningMessages(List.of("Edge cases were inferred from the prompt"))
                .build();
        when(responseSpec.body(GeneratedQuestionResponse.class)).thenReturn(expectedResponse);

        GeneratedQuestionResponse response = aiServiceAdapter.generateQuestion(validRequest());
        ArgumentCaptor<GenerateQuestionRequest> requestCaptor = ArgumentCaptor.forClass(GenerateQuestionRequest.class);

        verify(requestSpec).body(requestCaptor.capture());
        assertThat(requestCaptor.getValue()).usingRecursiveComparison().isEqualTo(validRequest());
        assertThat(response).isSameAs(expectedResponse);
    }

    @Test
    void generateQuestion_nullResponse_throwsGenerationFailedException() {
        when(responseSpec.body(GeneratedQuestionResponse.class)).thenReturn(null);

        GenerateQuestionRequest request = validRequest();
        GenerationFailedException thrown = assertThrows(GenerationFailedException.class,
                () -> aiServiceAdapter.generateQuestion(request));

        assertThat(thrown.getMessage()).contains("empty response");
        verify(responseSpec).body(GeneratedQuestionResponse.class);
    }

    @Test
    void generateQuestion_clientError_throwsGenerationFailedException() {
        when(responseSpec.body(GeneratedQuestionResponse.class)).thenThrow(HttpClientErrorException.create(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8));

        GenerateQuestionRequest request = validRequest();
        GenerationFailedException thrown = assertThrows(GenerationFailedException.class,
                () -> aiServiceAdapter.generateQuestion(request));

        assertThat(thrown.getMessage()).contains("unexpected response (HTTP 400)");
        verify(responseSpec).body(GeneratedQuestionResponse.class);
    }

    @Test
    void generateQuestion_rateLimit_throwsUnavailableException() {
        when(responseSpec.body(GeneratedQuestionResponse.class)).thenThrow(HttpClientErrorException.create(
                HttpStatus.TOO_MANY_REQUESTS,
                "Too Many Requests",
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8));

        GenerateQuestionRequest request = validRequest();
        AIServiceUnavailableException thrown = assertThrows(AIServiceUnavailableException.class,
                () -> aiServiceAdapter.generateQuestion(request));

        assertThat(thrown.getMessage()).contains("rate limit exceeded");
        verify(responseSpec).body(GeneratedQuestionResponse.class);
    }

    @Test
	void generateQuestion_timeoutAfterRetries_throwsRequestTimeoutException() {
        properties.setRetryMaxAttempts(2);
        when(responseSpec.body(GeneratedQuestionResponse.class)).thenThrow(new ResourceAccessException("Read timed out"));

        GenerateQuestionRequest request = validRequest();
		RequestTimeoutException thrown = assertThrows(RequestTimeoutException.class,
                () -> aiServiceAdapter.generateQuestion(request));

        assertThat(thrown.getMessage()).contains("timed out after 5 seconds");
        verify(responseSpec, times(2)).body(GeneratedQuestionResponse.class);
    }

    @Test
    void generateQuestion_circuitBreakerOpenShortCircuitsSubsequentCalls() {
        properties.setCircuitBreakerThreshold(1);
        when(responseSpec.body(GeneratedQuestionResponse.class)).thenThrow(HttpServerErrorException.create(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Service Unavailable",
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8));

        GenerateQuestionRequest request = validRequest();
        AIServiceUnavailableException first = assertThrows(AIServiceUnavailableException.class,
                () -> aiServiceAdapter.generateQuestion(request));
        AIServiceUnavailableException second = assertThrows(AIServiceUnavailableException.class,
                () -> aiServiceAdapter.generateQuestion(request));

        assertThat(first.getMessage()).contains("Circuit breaker opened");
        assertThat(second.getMessage()).contains("Circuit breaker is OPEN");
        verify(aiRestClient, times(1)).post();
    }

    private GenerateQuestionRequest validRequest() {
        return GenerateQuestionRequest.builder()
                .topic("Graph Algorithms")
                .subtopic("Breadth First Search")
                .difficulty("INTERMEDIATE")
                .customInput("Use BFS to traverse a tree level by level")
                .numberOfTestCases(3)
                .build();
    }
}