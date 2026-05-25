package com.epam.codevalservice.mapper;

import com.epam.codevalservice.dto.QuestionDraftDto;
import com.epam.codevalservice.model.DifficultyLevel;
import com.epam.codevalservice.model.DraftStatus;
import com.epam.codevalservice.model.QuestionDraft;
import com.epam.codevalservice.model.QuestionType;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class QuestionDraftMapperTest {

    private final QuestionDraftMapper questionDraftMapper = Mappers.getMapper(QuestionDraftMapper.class);

    @Test
    void toEntity_validDto_mapsOptionalEnums() {
        UUID questionId = UUID.randomUUID();
        QuestionDraftDto dto = QuestionDraftDto.builder()
                .questionId(questionId)
                .title("Draft Title")
            .codingQuestion("Draft Description")
                .questionType(QuestionType.CODE_COMPLETION)
            .difficulty(DifficultyLevel.ADVANCED)
                .draftStatus("READY_FOR_REVIEW")
                .language("java")
                .tags(Set.of("streams"))
                .createdBy("author")
                .lastModifiedBy("editor")
                .build();

        QuestionDraft entity = questionDraftMapper.toEntity(dto);

        assertNotNull(entity);
        assertEquals(questionId, entity.getQuestionId());
        assertEquals(QuestionType.CODE_COMPLETION, entity.getQuestionType());
        assertEquals(DifficultyLevel.ADVANCED, entity.getDifficulty());
        assertEquals(DraftStatus.READY_FOR_REVIEW, entity.getDraftStatus());
        assertEquals(Set.of("streams"), entity.getTags());
    }

    @Test
    void toDto_validEntity_mapsEnums() {
        QuestionDraft entity = QuestionDraft.builder()
                .title("Draft")
                .questionType(QuestionType.SHORT_ANSWER)
            .difficulty(DifficultyLevel.INTERMEDIATE)
                .draftStatus(DraftStatus.REJECTED)
                .tags(Set.of("collections"))
                .build();

        QuestionDraftDto dto = questionDraftMapper.toDto(entity);

        assertNotNull(dto);
        assertEquals(QuestionType.SHORT_ANSWER, dto.getQuestionType());
        assertEquals(DifficultyLevel.INTERMEDIATE, dto.getDifficulty());
        assertEquals("REJECTED", dto.getDraftStatus());
        assertEquals(Set.of("collections"), dto.getTags());
    }

    @Test
    void patchEntity_nullFields_doNotOverrideExistingDraftValues() {
        QuestionDraft entity = QuestionDraft.builder()
                .title("Existing Draft")
            .codingQuestion("Existing Description")
                .language("java")
                .questionType(QuestionType.MULTIPLE_CHOICE)
            .difficulty(DifficultyLevel.BEGINNER)
                .draftStatus(DraftStatus.IN_PROGRESS)
                .tags(Set.of("basics"))
                .lastModifiedBy("owner")
                .build();
        QuestionDraftDto patch = QuestionDraftDto.builder()
                .title("Revised Draft")
            .codingQuestion(null)
                .language(null)
                .build();

        questionDraftMapper.patchEntity(patch, entity);

        assertEquals("Revised Draft", entity.getTitle());
    assertEquals("Existing Description", entity.getCodingQuestion());
        assertEquals("java", entity.getLanguage());
        assertEquals(DraftStatus.IN_PROGRESS, entity.getDraftStatus());
        assertEquals(Set.of("basics"), entity.getTags());
    }
}