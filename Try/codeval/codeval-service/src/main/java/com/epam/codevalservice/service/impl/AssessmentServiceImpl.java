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
import com.epam.codevalservice.repository.AssessmentRepository;
import com.epam.codevalservice.service.AssessmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRepository assessmentRepository;

    @Override
    @Transactional
    public AssessmentResponse createAssessment(AssessmentRequest request) {
        checkDuplicateQuestionIds(request.questionIds());

        String id = UUID.randomUUID().toString();

        Assessment assessment = Assessment.builder()
                .id(id)
                .title(request.title())
                .description(request.description())
                .difficulty(request.difficulty())
                .template(request.template())
                .durationMinutes(request.durationMinutes())
                .maxAttempts(request.maxAttempts())
                .passingPercentage(request.passingPercentage() != null
                        ? request.passingPercentage() : 70.0)
                .scoringRules(mapScoringRuleDtoListToModel(request.scoringRules()))
                .isDeleted(false)
                .build();

        List<AssessmentQuestion> questions = buildQuestions(assessment, request.questionIds());
        assessment.setAssessmentQuestions(questions);

        Assessment saved = assessmentRepository.save(assessment);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AssessmentResponse getAssessment(String assessmentId) {
        Assessment assessment = findActiveById(assessmentId);
        return mapToResponse(assessment);
    }

    @Override
    @Transactional
    public AssessmentResponse updateAssessment(String assessmentId, AssessmentRequest request) {
        Assessment assessment = findActiveById(assessmentId);
        checkDuplicateQuestionIds(request.questionIds());

        assessment.setTitle(request.title());
        assessment.setDescription(request.description());
        assessment.setDifficulty(request.difficulty());
        assessment.setTemplate(request.template());
        assessment.setDurationMinutes(request.durationMinutes());
        assessment.setMaxAttempts(request.maxAttempts());
        assessment.setPassingPercentage(request.passingPercentage() != null
                ? request.passingPercentage() : 70.0);
        assessment.setScoringRules(mapScoringRuleDtoListToModel(request.scoringRules()));

        assessment.getAssessmentQuestions().clear();
        List<AssessmentQuestion> newQuestions = buildQuestions(assessment, request.questionIds());
        assessment.getAssessmentQuestions().addAll(newQuestions);

        Assessment saved = assessmentRepository.save(assessment);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public void deleteAssessment(String assessmentId) {
        Assessment assessment = findActiveById(assessmentId);
        assessment.setIsDeleted(true);
        assessmentRepository.save(assessment);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AssessmentResponse> listAssessments(
            Difficulty difficulty, AssessmentTemplate template, Pageable pageable) {
        Page<String> idPage = assessmentRepository.findAssessmentIdsByFilters(difficulty, template, pageable);

        List<Assessment> assessments;
        if (idPage.hasContent()) {
            List<Assessment> fetched = assessmentRepository.findAllWithQuestionsByIdIn(idPage.getContent());
            Map<String, Assessment> byId = new HashMap<>();
            for (Assessment assessment : fetched) {
            byId.put(assessment.getId(), assessment);
            }
            assessments = idPage.getContent().stream()
                .map(byId::get)
                .filter(java.util.Objects::nonNull)
                .toList();
        } else {
            assessments = new ArrayList<>();
        }

        List<AssessmentResponse> content = assessments.stream()
                .map(this::mapToResponse)
            .toList();
        return new PagedResponse<>(
                content,
                idPage.getNumber(),
                idPage.getSize(),
                idPage.getTotalElements(),
                idPage.getTotalPages());
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private Assessment findActiveById(String assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Assessment not found with id: " + assessmentId));
        if (Boolean.TRUE.equals(assessment.getIsDeleted())) {
            throw new ResourceNotFoundException("Assessment not found with id: " + assessmentId);
        }
        return assessment;
    }

    private void checkDuplicateQuestionIds(List<String> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            return;
        }
        Set<String> seen = new HashSet<>();
        List<String> duplicates = questionIds.stream()
                .filter(id -> !seen.add(id))
                .distinct()
            .toList();
        if (!duplicates.isEmpty()) {
            throw new DuplicateQuestionException(
                    "Duplicate question IDs detected in assessment: " + duplicates);
        }
    }

    private List<AssessmentQuestion> buildQuestions(Assessment assessment, List<String> questionIds) {
        if (questionIds == null) {
            return new ArrayList<>();
        }
        List<AssessmentQuestion> questions = new ArrayList<>();
        for (int i = 0; i < questionIds.size(); i++) {
            questions.add(AssessmentQuestion.builder()
                    .assessmentId(assessment.getId())
                    .questionId(questionIds.get(i))
                    .sequenceOrder(i + 1)
                    .assessment(assessment)
                    .build());
        }
        return questions;
    }

    private List<ScoringRule> mapScoringRuleDtoListToModel(List<ScoringRuleDto> dtos) {
        if (dtos == null) {
            return new ArrayList<>();
        }
        return dtos.stream()
                .map(dto -> ScoringRule.builder()
                        .ruleId(dto.ruleId())
                        .type(dto.type())
                        .weight(dto.weight())
                        .questionId(dto.questionId())
                        .minScore(dto.minScore())
                        .maxScore(dto.maxScore())
                        .build())
            .toList();
    }

    private List<ScoringRuleDto> mapScoringRuleModelListToDto(List<ScoringRule> rules) {
        if (rules == null) {
            return new ArrayList<>();
        }
        return rules.stream()
                .map(rule -> new ScoringRuleDto(
                        rule.getRuleId(),
                        rule.getType(),
                        rule.getWeight(),
                        rule.getQuestionId(),
                        rule.getMinScore(),
                        rule.getMaxScore()))
            .toList();
    }

    private AssessmentResponse mapToResponse(Assessment assessment) {
        List<String> questionIds = assessment.getAssessmentQuestions() == null
                ? new ArrayList<>()
                : assessment.getAssessmentQuestions().stream()
                        .map(AssessmentQuestion::getQuestionId)
                .toList();

        return new AssessmentResponse(
                assessment.getId(),
                assessment.getTitle(),
                assessment.getDescription(),
                assessment.getDifficulty(),
                assessment.getTemplate(),
                assessment.getDurationMinutes(),
                assessment.getMaxAttempts(),
                assessment.getPassingPercentage(),
                questionIds,
                mapScoringRuleModelListToDto(assessment.getScoringRules()),
                assessment.getCreatedAt(),
                assessment.getUpdatedAt());
    }
}
