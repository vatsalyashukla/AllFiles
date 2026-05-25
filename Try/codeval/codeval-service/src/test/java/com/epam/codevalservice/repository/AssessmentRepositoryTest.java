package com.epam.codevalservice.repository;

import com.epam.codevalservice.model.Assessment;
import com.epam.codevalservice.model.AssessmentQuestion;
import com.epam.codevalservice.model.AssessmentTemplate;
import com.epam.codevalservice.model.Difficulty;
import com.epam.codevalservice.model.ScoringRule;
import com.epam.codevalservice.model.ScoringRuleType;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class AssessmentRepositoryTest {

    @Autowired
    private AssessmentRepository assessmentRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void saveAssessment_existingRecord_returnsResult() {
        Assessment saved = assessmentRepository.saveAndFlush(newAssessment(
                "Assessment Repository Save",
                Difficulty.ADVANCED,
                AssessmentTemplate.CODING,
                false,
                List.of("q-1", "q-2")));

        Assessment found = assessmentRepository.findById(saved.getId()).orElseThrow();

        assertEquals("Assessment Repository Save", found.getTitle());
        assertEquals(2, found.getAssessmentQuestions().size());
        assertNotNull(found.getCreatedAt());
        assertEquals(1, found.getScoringRules().size());
        assertEquals("q-1", found.getAssessmentQuestions().get(0).getQuestionId());
    }

    @Test
    void saveAssessment_duplicateTitle_throwsConstraintViolation() {
        assessmentRepository.saveAndFlush(newAssessment(
                "Unique Assessment Title",
                Difficulty.BEGINNER,
                AssessmentTemplate.MCQ,
                false,
                List.of("q-1")));

        Assessment duplicateTitleAssessment = newAssessment(
                "Unique Assessment Title",
                Difficulty.EXPERT,
                AssessmentTemplate.CODING,
                false,
                List.of("q-2"));

        assertThrows(DataIntegrityViolationException.class,
                () -> assessmentRepository.saveAndFlush(duplicateTitleAssessment));
    }

    @Test
    void deleteAssessment_existingRecord_cascadesToQuestions() {
        Assessment saved = assessmentRepository.saveAndFlush(newAssessment(
                "Cascade Assessment",
                Difficulty.INTERMEDIATE,
                AssessmentTemplate.OPEN_ENDED,
                false,
                List.of("q-1", "q-2", "q-3")));

        assessmentRepository.deleteById(saved.getId());
        assessmentRepository.flush();

        assertFalse(assessmentRepository.findById(saved.getId()).isPresent());
        Number count = (Number) entityManager.createNativeQuery(
                        "select count(*) from assessment_questions where assessment_id = :assessmentId")
                .setParameter("assessmentId", saved.getId())
                .getSingleResult();
        assertEquals(0L, count.longValue());
    }

    @Test
    void findAllByFilters_existingRecord_returnsFilteredResult() {
        assessmentRepository.saveAndFlush(newAssessment(
                "Advanced Coding",
                Difficulty.ADVANCED,
                AssessmentTemplate.CODING,
                false,
                List.of("q-1")));
        assessmentRepository.saveAndFlush(newAssessment(
                "Beginner Interview",
                Difficulty.BEGINNER,
                AssessmentTemplate.TIMED_INTERVIEW,
                false,
                List.of("q-2")));
        assessmentRepository.saveAndFlush(newAssessment(
                "Deleted Coding",
                Difficulty.ADVANCED,
                AssessmentTemplate.CODING,
                true,
                List.of("q-3")));

        Page<Assessment> page = assessmentRepository.findAllByFilters(
                Difficulty.ADVANCED,
                AssessmentTemplate.CODING,
                PageRequest.of(0, 10));

        assertEquals(1, page.getTotalElements());
        assertEquals("Advanced Coding", page.getContent().get(0).getTitle());
        assertTrue(page.getContent().stream().noneMatch(assessment -> Boolean.TRUE.equals(assessment.getIsDeleted())));
    }

    @Test
    void findAllByFilters_noMatchingRecord_returnsEmptyPage() {
        assessmentRepository.saveAndFlush(newAssessment(
                "Page One",
                Difficulty.ADVANCED,
                AssessmentTemplate.CODING,
                false,
                List.of("q-1")));
        assessmentRepository.saveAndFlush(newAssessment(
                "Page Two",
                Difficulty.ADVANCED,
                AssessmentTemplate.CODING,
                false,
                List.of("q-2")));
        assessmentRepository.saveAndFlush(newAssessment(
                "Page Three",
                Difficulty.INTERMEDIATE,
                AssessmentTemplate.OPEN_ENDED,
                false,
                List.of("q-3")));

        Page<Assessment> firstPage = assessmentRepository.findAllByFilters(null, null, PageRequest.of(0, 2));
        Page<Assessment> secondPage = assessmentRepository.findAllByFilters(null, null, PageRequest.of(1, 2));
        Page<Assessment> noMatches = assessmentRepository.findAllByFilters(
                Difficulty.EXPERT,
                AssessmentTemplate.MCQ,
                PageRequest.of(0, 10));

        assertEquals(3, firstPage.getTotalElements());
        assertEquals(2, firstPage.getContent().size());
        assertEquals(1, secondPage.getContent().size());
        assertTrue(noMatches.isEmpty());
    }

    private Assessment newAssessment(
            String title,
            Difficulty difficulty,
            AssessmentTemplate template,
            boolean deleted,
            List<String> questionIds) {
        String id = UUID.randomUUID().toString();
        Assessment assessment = Assessment.builder()
                .id(id)
                .title(title)
                .description(title + " description")
                .difficulty(difficulty)
                .template(template)
                .durationMinutes(60)
                .maxAttempts(2)
                .passingPercentage(70.0)
                .scoringRules(new ArrayList<>(List.of(ScoringRule.builder()
                        .ruleId("sr-" + title.replace(' ', '-'))
                        .type(ScoringRuleType.WEIGHTED)
                        .weight(1.0)
                        .questionId(questionIds.get(0))
                        .minScore(0.0)
                        .maxScore(100.0)
                        .build())))
                .assessmentQuestions(new ArrayList<>())
                .isDeleted(deleted)
                .build();

        for (int index = 0; index < questionIds.size(); index++) {
            assessment.getAssessmentQuestions().add(AssessmentQuestion.builder()
                    .assessmentId(id)
                    .questionId(questionIds.get(index))
                    .sequenceOrder(index + 1)
                    .assessment(assessment)
                    .build());
        }
        return assessment;
    }
}