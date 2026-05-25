package com.epam.codevalservice.dto;

import com.epam.codevalservice.model.QuestionStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Schema(description = "API payload representing a persisted coding question")
public class QuestionDto extends BaseQuestionPayloadDto {

    @Schema(description = "Lifecycle status", example = "PUBLISHED")
    private QuestionStatus status;
}
