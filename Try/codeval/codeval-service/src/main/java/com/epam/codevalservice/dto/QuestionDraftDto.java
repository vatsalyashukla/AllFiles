package com.epam.codevalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Schema(description = "API payload representing an in-progress question draft")
public class QuestionDraftDto extends BaseQuestionPayloadDto {

    @Schema(description = "Linked question identifier if the draft belongs to an existing question")
    private UUID questionId;

    @Schema(description = "Draft workflow status", example = "IN_PROGRESS")
    private String draftStatus;

    @Schema(description = "Identifier of the user who most recently modified the draft", example = "user-42")
    private String lastModifiedBy;
}
