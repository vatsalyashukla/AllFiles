package com.epam.codevalservice.repository;

import com.epam.codevalservice.model.DifficultyLevel;
import com.epam.codevalservice.model.Question;
import com.epam.codevalservice.model.QuestionFilterCriteria;
import com.epam.codevalservice.model.QuestionStatus;
import com.epam.codevalservice.model.QuestionType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class QuestionRepositoryTest {

    @Autowired
    private QuestionRepository questionRepository;

    @Test
    void findByTitle_existingQuestion_returnsMatch() {
        Question question = saveQuestion("Binary Trees", QuestionStatus.PUBLISHED, Set.of("trees"), "java");

        Question result = questionRepository.findByTitle("Binary Trees").orElseThrow();

        assertEquals(question.getId(), result.getId());
    }

    @Test
    void findByStatus_existingQuestions_returnsOnlyMatchingStatus() {
        saveQuestion("Published Question", QuestionStatus.PUBLISHED, Set.of("algorithms"), "java");
        saveQuestion("Deprecated Question", QuestionStatus.DEPRECATED, Set.of("legacy"), "java");

        var results = questionRepository.findByStatus(QuestionStatus.PUBLISHED);

        assertEquals(1, results.size());
        assertEquals("Published Question", results.getFirst().getTitle());
    }

    @Test
    void findByTagsContaining_existingTag_returnsDistinctQuestions() {
        saveQuestion("Streams", QuestionStatus.PUBLISHED, Set.of("java", "streams"), "java");
        saveQuestion("Collectors", QuestionStatus.PUBLISHED, Set.of("java", "streams"), "java");

        Page<Question> results = questionRepository.findByTagsContaining("streams", PageRequest.of(0, 10));

        assertEquals(2, results.getTotalElements());
    }

    @Test
    void findAll_withMultipleCriteria_filtersByTagsLanguageDatesAndDeprecatedFlag() {
        Instant now = Instant.now();

        saveQuestion(
                Question.builder()
                        .title("Java Streams")
                    .codingQuestion("Use streams effectively")
                        .questionType(QuestionType.SHORT_ANSWER)
                    .difficulty(DifficultyLevel.INTERMEDIATE)
                        .tags(Set.of("java", "streams"))
                        .status(QuestionStatus.PUBLISHED)
                        .language("Java")
                        .createdAt(now.minusSeconds(60))
                        .updatedAt(now.minusSeconds(60))
                        .createdBy("author")
                        .build());
        saveQuestion(
                Question.builder()
                        .title("Legacy Streams")
                    .codingQuestion("Deprecated practice")
                        .questionType(QuestionType.SHORT_ANSWER)
                    .difficulty(DifficultyLevel.INTERMEDIATE)
                        .tags(Set.of("java", "streams"))
                        .status(QuestionStatus.DEPRECATED)
                        .language("Java")
                        .createdAt(now.minusSeconds(30))
                        .updatedAt(now.minusSeconds(30))
                        .createdBy("author")
                        .build());
        saveQuestion(
                Question.builder()
                        .title("Python Streams")
                    .codingQuestion("Different language")
                        .questionType(QuestionType.SHORT_ANSWER)
                    .difficulty(DifficultyLevel.INTERMEDIATE)
                        .tags(Set.of("python", "streams"))
                        .status(QuestionStatus.PUBLISHED)
                        .language("Python")
                        .createdAt(now.minusSeconds(30))
                        .updatedAt(now.minusSeconds(30))
                        .createdBy("author")
                        .build());

        QuestionFilterCriteria criteria = QuestionFilterCriteria.builder()
                .questionType(QuestionType.SHORT_ANSWER)
            .difficulty(DifficultyLevel.INTERMEDIATE)
                .tags(Set.of("java", "streams"))
                .language("java")
                .searchText("streams")
                .createdAfter(now.minusSeconds(120))
            .createdBefore(now.plusSeconds(60))
                .build();

        Page<Question> results = questionRepository.findAll(
                QuestionSpecifications.byMultipleCriteria(criteria),
                PageRequest.of(0, 10));

        assertEquals(1, results.getTotalElements());
        assertEquals("Java Streams", results.getContent().getFirst().getTitle());
    }

    @Test
    void findAll_withIncludeDeprecatedTrue_keepsDeprecatedQuestions() {
        saveQuestion("Deprecated Java", QuestionStatus.DEPRECATED, Set.of("java"), "java");

        QuestionFilterCriteria criteria = QuestionFilterCriteria.builder()
                .tags(Set.of("java"))
                .includeDeprecated(true)
                .build();

        Page<Question> results = questionRepository.findAll(
                QuestionSpecifications.byMultipleCriteria(criteria),
                PageRequest.of(0, 10));

        assertEquals(1, results.getTotalElements());
        assertEquals(QuestionStatus.DEPRECATED, results.getContent().getFirst().getStatus());
    }

    @Test
    void findAll_withoutExplicitStatus_excludesArchivedAndDeprecatedQuestions() {
    saveQuestion("Published Java", QuestionStatus.PUBLISHED, Set.of("java"), "java");
    saveQuestion("Archived Java", QuestionStatus.ARCHIVED, Set.of("java"), "java");
    saveQuestion("Deprecated Java", QuestionStatus.DEPRECATED, Set.of("java"), "java");

    QuestionFilterCriteria criteria = QuestionFilterCriteria.builder()
        .tags(Set.of("java"))
        .build();

    Page<Question> results = questionRepository.findAll(
        QuestionSpecifications.byMultipleCriteria(criteria),
        PageRequest.of(0, 10));

    assertEquals(1, results.getTotalElements());
    assertEquals(QuestionStatus.PUBLISHED, results.getContent().getFirst().getStatus());
    }

    @Test
    void findAll_withExplicitArchivedStatus_returnsArchivedQuestions() {
    saveQuestion("Archived Java", QuestionStatus.ARCHIVED, Set.of("java"), "java");
    saveQuestion("Published Java", QuestionStatus.PUBLISHED, Set.of("java"), "java");

    QuestionFilterCriteria criteria = QuestionFilterCriteria.builder()
        .status(QuestionStatus.ARCHIVED)
        .build();

    Page<Question> results = questionRepository.findAll(
        QuestionSpecifications.byMultipleCriteria(criteria),
        PageRequest.of(0, 10));

    assertEquals(1, results.getTotalElements());
    assertEquals(QuestionStatus.ARCHIVED, results.getContent().getFirst().getStatus());
    }

    private Question saveQuestion(String title, QuestionStatus status, Set<String> tags, String language) {
        return saveQuestion(Question.builder()
                .title(title)
            .codingQuestion(title + " description")
                .questionType(QuestionType.MULTIPLE_CHOICE)
            .difficulty(DifficultyLevel.BEGINNER)
                .tags(tags)
                .status(status)
                .language(language)
                .createdBy("tester")
                .build());
    }

    private Question saveQuestion(Question question) {
        return questionRepository.saveAndFlush(question);
    }
}