package com.epam.codevalservice.mapper;

import com.epam.codevalservice.dto.TestCaseDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.epam.codevalservice.dto.QuestionDraftDto;
import com.epam.codevalservice.model.QuestionDraft;
import com.epam.codevalservice.model.QuestionTestCase;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class QuestionDraftMapper {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    /**
     * Maps a DTO to a new QuestionDraft entity.
     * All fields are optional; enum fields map directly.
     */
    public abstract QuestionDraft toEntity(QuestionDraftDto dto);

    /**
     * Maps a QuestionDraft entity to a DTO.
     */
    public abstract QuestionDraftDto toDto(QuestionDraft entity);

    /**
     * Applies non-null fields from the DTO onto an existing draft entity (patch semantics).
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    public abstract void patchEntity(QuestionDraftDto dto, @MappingTarget QuestionDraft entity);

    @Mapping(target = "expectedOutput", expression = "java(deserializeExpectedOutput(entity.getExpectedOutput()))")
    public abstract TestCaseDTO toDto(QuestionTestCase entity);

    @Mapping(target = "expectedOutput", expression = "java(serializeExpectedOutput(dto.getExpectedOutput()))")
    public abstract QuestionTestCase toEntity(TestCaseDTO dto);

    /**
     * Serializes any JSON-compatible value (array, object, primitive) to its JSON string representation
     * for persistence. Plain strings are stored as-is.
     * The {@link Named} qualifier prevents MapStruct from using this as a general Object→String converter.
     */
    @Named("serializeExpectedOutput")
    protected String serializeExpectedOutput(Object value) {
        if (value == null) return null;
        if (value instanceof String val) return  val;
        try {
            return OBJECT_MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return String.valueOf(value);
        }
    }

    /**
     * Deserializes a stored JSON string back to its original JSON structure (array, object, primitive).
     * If the value is not valid JSON it is returned as a plain string.
     * The {@link Named} qualifier prevents MapStruct from using this as a general String→Object converter.
     */
    @Named("deserializeExpectedOutput")
    protected Object deserializeExpectedOutput(String value) {
        if (value == null) return null;
        try {
            return OBJECT_MAPPER.readValue(value, Object.class);
        } catch (Exception e) {
            return value;
        }
    }
}
