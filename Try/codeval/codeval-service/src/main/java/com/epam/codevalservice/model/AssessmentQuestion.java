package com.epam.codevalservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.FetchType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "assessment_questions")
@IdClass(AssessmentQuestionId.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Join entity mapping questions to an assessment")
public class AssessmentQuestion {

    @Id
    @Column(name = "assessment_id", length = 36)
    @Schema(description = "Assessment identifier")
    private String assessmentId;

    @Id
    @Column(name = "question_id", length = 36)
    @Schema(description = "Question identifier")
    private String questionId;

    @Column(name = "sequence_order", nullable = false)
    @Schema(description = "Ordering position of this question within the assessment")
    private Integer sequenceOrder;

    @Column(name = "weight")
    @Schema(description = "Optional weight contribution of this question")
    private Double weight;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", insertable = false, updatable = false)
    private Assessment assessment;
}
