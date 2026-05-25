package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.dto.GenerateQuestionRequest;
import com.epam.codevalservice.dto.GeneratedQuestionResponse;
import com.epam.codevalservice.dto.TestCaseDTO;
import com.epam.codevalservice.exception.AIServiceUnavailableException;
import com.epam.codevalservice.integration.AIServiceAdapter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuestionGenerationServiceImplTest {

    @Mock
    private AIServiceAdapter aiServiceAdapter;

    @InjectMocks
    private QuestionGenerationServiceImpl questionGenerationService;

    @Test
    void generateQuestion_validInput_returnsExpected() {
        GenerateQuestionRequest request = validRequest();
        GeneratedQuestionResponse aiResponse = GeneratedQuestionResponse.builder()
            .codingQuestion("Implement breadth-first search traversal for a binary tree.")
            .sampleCode("public List<List<Integer>> levelOrder(TreeNode root) { return levels; }")
            .sampleTestCases(List.of(TestCaseDTO.builder()
                .input("[3,9,20,null,null,15,7]")
                .expectedOutput("[[3],[9,20],[15,7]]")
                .explanation("Sample traversal")
                .build()))
            .hiddenEdgeTestCases(List.of(TestCaseDTO.builder()
                .input("[]")
                .expectedOutput("[]")
                .explanation("Empty tree edge case")
                .build()))
            .validationResult("VALID")
            .confidenceScore(0.94)
            .warningMessages(List.of("Edge cases were inferred from the prompt"))
            .build();

        when(aiServiceAdapter.generateQuestion(request)).thenReturn(aiResponse);

        GeneratedQuestionResponse response = questionGenerationService.generateQuestion(request);

        assertThat(response).isSameAs(aiResponse);
        verify(aiServiceAdapter).generateQuestion(request);
    }

    @Test
    void generateQuestion_proxyResponseWithNullCollections_returnsSameResponse() {
        GenerateQuestionRequest request = validRequest();
        GeneratedQuestionResponse aiResponse = GeneratedQuestionResponse.builder()
            .codingQuestion("Rotate an array to the right by k steps.")
            .sampleCode("public int[] rotate(int[] nums, int k) { return rotated; }")
            .build();

        when(aiServiceAdapter.generateQuestion(request)).thenReturn(aiResponse);

        GeneratedQuestionResponse response = questionGenerationService.generateQuestion(request);

        assertThat(response).isSameAs(aiResponse);
        verify(aiServiceAdapter).generateQuestion(request);
    }

    @Test
    void generateQuestion_adapterThrowsException_propagatesException() {
        GenerateQuestionRequest request = validRequest();
        AIServiceUnavailableException exception = new AIServiceUnavailableException("AI service down");

        when(aiServiceAdapter.generateQuestion(request)).thenThrow(exception);

        AIServiceUnavailableException thrown = assertThrows(AIServiceUnavailableException.class,
                () -> questionGenerationService.generateQuestion(request));

        assertThat(thrown).isSameAs(exception);
        verify(aiServiceAdapter).generateQuestion(request);
    }

    @Test
    void generateQuestion_nullRequest_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> questionGenerationService.generateQuestion(null));

        verifyNoInteractions(aiServiceAdapter);
    }

    private GenerateQuestionRequest validRequest() {
        return GenerateQuestionRequest.builder()
                .topic("Tree Traversal")
                .subtopic("BFS")
                .difficulty("INTERMEDIATE")
                .customInput("Breadth-first traversal")
                .numberOfTestCases(3)
                .build();
    }
}

