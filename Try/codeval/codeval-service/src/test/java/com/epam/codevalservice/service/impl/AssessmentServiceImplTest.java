package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.dto.AssessmentRequest;
import com.epam.codevalservice.dto.AssessmentResponse;
import com.epam.codevalservice.dto.PagedResponse;
import com.epam.codevalservice.dto.ScoringRuleDto;
import com.epam.codevalservice.exception.DuplicateQuestionException;
import com.epam.codevalservice.exception.ResourceNotFoundException;
import com.epam.codevalservice.model.Assessment;
import com.epam.codevalservice.model.AssessmentQuestion;
import com.epam.codevalservice.model.AssessmentTemplate;
import com.epam.codevalservice.model.Difficulty;
import com.epam.codevalservice.model.ScoringRule;
import com.epam.codevalservice.model.ScoringRuleType;
import com.epam.codevalservice.repository.AssessmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssessmentServiceImplTest {

    @Mock
    private AssessmentRepository assessmentRepository;

    @InjectMocks
    private AssessmentServiceImpl assessmentService;

    @Test
    void createAssessment_validInput_returnsExpected() {
        AssessmentRequest request = validRequest();
        when(assessmentRepository.save(any(Assessment.class))).thenAnswer(invocation -> {
            Assessment saved = invocation.getArgument(0);
            saved.setCreatedAt(LocalDateTime.now());
            saved.setUpdatedAt(LocalDateTime.now());
            return saved;
        });

        AssessmentResponse response = assessmentService.createAssessment(request);

        assertNotNull(response.id());
        assertEquals("Assessment One", response.title());
        assertEquals(70.0, response.passingPercentage());
        assertEquals(List.of("q-1", "q-2"), response.questionIds());
        assertEquals(1, response.scoringRules().size());
        verify(assessmentRepository, times(1)).save(argThat(saved ->
                saved.getId() != null
                        && saved.getAssessmentQuestions().size() == 2
                        && "q-1".equals(saved.getAssessmentQuestions().get(0).getQuestionId())
                        && saved.getAssessmentQuestions().get(0).getSequenceOrder() == 1
                        && "q-2".equals(saved.getAssessmentQuestions().get(1).getQuestionId())
                        && saved.getAssessmentQuestions().get(1).getSequenceOrder() == 2));
    }

    @Test
    void createAssessment_duplicateQuestionIds_throwsException() {
        AssessmentRequest request = new AssessmentRequest(
                "Assessment One",
                "Assessment description",
                Difficulty.ADVANCED,
                AssessmentTemplate.CODING,
                90,
                3,
                null,
                List.of("q-1", "q-1"),
                List.of(scoringRuleDto("sr-1", "q-1", 0.5, 0.0, 100.0)));

        assertThrows(DuplicateQuestionException.class, () -> assessmentService.createAssessment(request));
        verifyNoInteractions(assessmentRepository);
    }

    @Test
    void getAssessment_validInput_returnsExpected() {
        Assessment assessment = savedAssessment("assessment-1", "Assessment One");
        when(assessmentRepository.findById("assessment-1")).thenReturn(Optional.of(assessment));

        AssessmentResponse response = assessmentService.getAssessment("assessment-1");

        assertEquals("assessment-1", response.id());
        assertEquals("Assessment One", response.title());
        assertEquals(2, response.questionIds().size());
        verify(assessmentRepository, times(1)).findById("assessment-1");
    }

    @Test
    void getAssessment_entityNotFound_throwsException() {
        when(assessmentRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> assessmentService.getAssessment("missing"));
        verify(assessmentRepository, times(1)).findById("missing");
    }

    @Test
    void updateAssessment_validInput_returnsExpected() {
        Assessment existing = savedAssessment("assessment-1", "Old Title");
        AssessmentRequest request = new AssessmentRequest(
                "Updated Assessment",
                "Updated description",
                Difficulty.EXPERT,
                AssessmentTemplate.OPEN_ENDED,
                120,
                5,
                80.0,
                List.of("q-3", "q-4"),
                List.of(scoringRuleDto("sr-2", "q-3", 0.8, 10.0, 90.0)));

        when(assessmentRepository.findById("assessment-1")).thenReturn(Optional.of(existing));
        when(assessmentRepository.save(any(Assessment.class))).thenAnswer(invocation -> {
            Assessment saved = invocation.getArgument(0);
            saved.setUpdatedAt(LocalDateTime.now());
            return saved;
        });

        AssessmentResponse response = assessmentService.updateAssessment("assessment-1", request);

        assertEquals("Updated Assessment", response.title());
        assertEquals(Difficulty.EXPERT, response.difficulty());
        assertEquals(List.of("q-3", "q-4"), response.questionIds());
        assertEquals(80.0, response.passingPercentage());
        verify(assessmentRepository, times(1)).save(argThat(saved ->
                "Updated Assessment".equals(saved.getTitle())
                        && saved.getAssessmentQuestions().size() == 2
                        && "q-3".equals(saved.getAssessmentQuestions().get(0).getQuestionId())
                        && "q-4".equals(saved.getAssessmentQuestions().get(1).getQuestionId())));
    }

    @Test
    void updateAssessment_duplicateQuestionIds_throwsException() {
        Assessment existing = savedAssessment("assessment-1", "Old Title");
        AssessmentRequest request = new AssessmentRequest(
                "Assessment One",
                "Assessment description",
                Difficulty.ADVANCED,
                AssessmentTemplate.CODING,
                90,
                3,
                null,
                List.of("q-1", "q-1"),
                List.of(scoringRuleDto("sr-1", "q-1", 0.5, 0.0, 100.0)));
        when(assessmentRepository.findById("assessment-1")).thenReturn(Optional.of(existing));

        assertThrows(DuplicateQuestionException.class,
                () -> assessmentService.updateAssessment("assessment-1", request));
        verify(assessmentRepository, times(1)).findById("assessment-1");
    }

    @Test
    void deleteAssessment_validInput_deletesEntity() {
        Assessment assessment = savedAssessment("assessment-1", "Assessment One");
        when(assessmentRepository.findById("assessment-1")).thenReturn(Optional.of(assessment));

        assessmentService.deleteAssessment("assessment-1");

        assertTrue(assessment.getIsDeleted());
        verify(assessmentRepository, times(1)).save(assessment);
    }

    @Test
    void deleteAssessment_entityNotFound_throwsException() {
        when(assessmentRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> assessmentService.deleteAssessment("missing"));
        verify(assessmentRepository, times(1)).findById("missing");
    }

    @Test
    void listAssessments_validInput_returnsExpected() {
        Pageable pageable = PageRequest.of(0, 10);
        Assessment assessment = savedAssessment("assessment-1", "Assessment One");
        Page<String> page = new PageImpl<>(List.of("assessment-1"), pageable, 1);
        when(assessmentRepository.findAssessmentIdsByFilters(Difficulty.ADVANCED, AssessmentTemplate.CODING, pageable))
            .thenReturn(page);
        when(assessmentRepository.findAllWithQuestionsByIdIn(List.of("assessment-1")))
            .thenReturn(List.of(assessment));

        PagedResponse<AssessmentResponse> response = assessmentService.listAssessments(
                Difficulty.ADVANCED, AssessmentTemplate.CODING, pageable);

        assertEquals(1, response.content().size());
        assertEquals(1, response.totalElements());
        assertEquals("Assessment One", response.content().get(0).title());
        verify(assessmentRepository, times(1))
            .findAssessmentIdsByFilters(Difficulty.ADVANCED, AssessmentTemplate.CODING, pageable);
        verify(assessmentRepository, times(1)).findAllWithQuestionsByIdIn(List.of("assessment-1"));
    }

    @Test
    void getAssessment_deletedEntity_throwsException() {
        Assessment deleted = savedAssessment("assessment-1", "Assessment One");
        deleted.setIsDeleted(true);
        when(assessmentRepository.findById("assessment-1")).thenReturn(Optional.of(deleted));

        assertThrows(ResourceNotFoundException.class, () -> assessmentService.getAssessment("assessment-1"));
        verify(assessmentRepository, times(1)).findById("assessment-1");
    }

    private AssessmentRequest validRequest() {
        return new AssessmentRequest(
                "Assessment One",
                "Assessment description",
                Difficulty.ADVANCED,
                AssessmentTemplate.CODING,
                90,
                3,
                null,
                List.of("q-1", "q-2"),
                List.of(scoringRuleDto("sr-1", "q-1", 0.5, 0.0, 100.0)));
    }

    private Assessment savedAssessment(String id, String title) {
        Assessment assessment = Assessment.builder()
                .id(id)
                .title(title)
                .description("Assessment description")
                .difficulty(Difficulty.ADVANCED)
                .template(AssessmentTemplate.CODING)
                .durationMinutes(90)
                .maxAttempts(3)
                .passingPercentage(70.0)
                .scoringRules(new ArrayList<>(List.of(ScoringRule.builder()
                        .ruleId("sr-1")
                        .type(ScoringRuleType.WEIGHTED)
                        .weight(0.5)
                        .questionId("q-1")
                        .minScore(0.0)
                        .maxScore(100.0)
                        .build())))
                .assessmentQuestions(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        assessment.getAssessmentQuestions().add(AssessmentQuestion.builder()
                .assessmentId(id)
                .questionId("q-1")
                .sequenceOrder(1)
                .assessment(assessment)
                .build());
        assessment.getAssessmentQuestions().add(AssessmentQuestion.builder()
                .assessmentId(id)
                .questionId("q-2")
                .sequenceOrder(2)
                .assessment(assessment)
                .build());
        return assessment;
    }

    private ScoringRuleDto scoringRuleDto(
            String ruleId, String questionId, double weight, double minScore, double maxScore) {
        return new ScoringRuleDto(ruleId, ScoringRuleType.WEIGHTED, weight, questionId, minScore, maxScore);
    }
}