package com.epam.codevalservice.mapper;

import com.epam.codevalservice.dto.QuestionDto;
import com.epam.codevalservice.model.DifficultyLevel;
import com.epam.codevalservice.model.Question;
import com.epam.codevalservice.model.QuestionStatus;
import com.epam.codevalservice.model.QuestionType;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class QuestionMapperTest {

    private final QuestionMapper questionMapper = Mappers.getMapper(QuestionMapper.class);

    @Test
    void toEntity_validDto_mapsEnumStringsAndCollections() {
        QuestionDto dto = QuestionDto.builder()
                .title("Sorting")
            .codingQuestion("Describe merge sort")
                .questionType(QuestionType.SHORT_ANSWER)
            .difficulty(DifficultyLevel.INTERMEDIATE)
                .status(QuestionStatus.PUBLISHED)
                .language("java")
                .tags(Set.of("algorithms", "sorting"))
                .createdBy("reviewer")
                .build();

        Question entity = questionMapper.toEntity(dto);

        assertNotNull(entity);
        assertEquals("Sorting", entity.getTitle());
        assertEquals(QuestionType.SHORT_ANSWER, entity.getQuestionType());
        assertEquals(DifficultyLevel.INTERMEDIATE, entity.getDifficulty());
        assertEquals(QuestionStatus.PUBLISHED, entity.getStatus());
        assertEquals(Set.of("algorithms", "sorting"), entity.getTags());
    }

    @Test
    void toDto_validEntity_mapsEnums() {
        Question entity = Question.builder()
                .title("Trees")
            .codingQuestion("Explain AVL rotations")
                .questionType(QuestionType.MULTIPLE_CHOICE)
            .difficulty(DifficultyLevel.ADVANCED)
                .status(QuestionStatus.DEPRECATED)
                .language("java")
                .tags(Set.of("trees"))
                .createdBy("owner")
                .build();

        QuestionDto dto = questionMapper.toDto(entity);

        assertNotNull(dto);
        assertEquals(QuestionType.MULTIPLE_CHOICE, dto.getQuestionType());
        assertEquals(DifficultyLevel.ADVANCED, dto.getDifficulty());
        assertEquals(QuestionStatus.DEPRECATED, dto.getStatus());
        assertEquals(Set.of("trees"), dto.getTags());
    }

    @Test
    void patchEntity_nullFields_doNotOverrideExistingEntityValues() {
        Question entity = Question.builder()
                .title("Original Title")
            .codingQuestion("Original Description")
                .language("java")
                .questionType(QuestionType.CODE_COMPLETION)
            .difficulty(DifficultyLevel.BEGINNER)
                .status(QuestionStatus.PUBLISHED)
                .tags(Set.of("arrays"))
                .createdBy("author")
                .build();
        QuestionDto patch = QuestionDto.builder()
                .title("Updated Title")
            .codingQuestion(null)
                .language(null)
                .build();

        questionMapper.patchEntity(patch, entity);

        assertEquals("Updated Title", entity.getTitle());
    assertEquals("Original Description", entity.getCodingQuestion());
        assertEquals("java", entity.getLanguage());
        assertEquals(QuestionType.CODE_COMPLETION, entity.getQuestionType());
        assertEquals(Set.of("arrays"), entity.getTags());
    }
}