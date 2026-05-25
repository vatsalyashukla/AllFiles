package com.epam.codevalservice.model;

import com.epam.codevalservice.converter.ScoringRulesConverter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "assessments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Assessment definition entity")
public class Assessment {

    @Id
    @Column(name = "id", length = 36)
    @Schema(description = "Unique assessment identifier")
    private String id;

    @Column(name = "title", nullable = false, unique = true, length = 255)
    @Schema(description = "Assessment title")
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    @Schema(description = "Detailed description of the assessment")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", nullable = false, length = 20)
    @Schema(description = "Difficulty level")
    private Difficulty difficulty;

    @Enumerated(EnumType.STRING)
    @Column(name = "template", nullable = false, length = 30)
    @Schema(description = "Assessment template type")
    private AssessmentTemplate template;

    @Column(name = "duration_minutes", nullable = false)
    @Schema(description = "Assessment duration in minutes")
    private Integer durationMinutes;

    @Column(name = "max_attempts", nullable = false)
    @Schema(description = "Maximum allowed attempts")
    private Integer maxAttempts;

    @Column(name = "passing_percentage", nullable = false)
    @Schema(description = "Minimum passing percentage (0.0 - 100.0)")
    private Double passingPercentage;

    @Column(name = "scoring_rules", columnDefinition = "TEXT")
    @Convert(converter = ScoringRulesConverter.class)
    @Schema(description = "JSON-serialised list of scoring rules")
    @Builder.Default
    private List<ScoringRule> scoringRules = new ArrayList<>();

    @OneToMany(mappedBy = "assessment", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sequenceOrder ASC")
    @Builder.Default
    private List<AssessmentQuestion> assessmentQuestions = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;

    @Column(name = "is_deleted", nullable = false)
    @Schema(description = "Soft-delete flag")
    private Boolean isDeleted;

    @PrePersist
    void onPrePersist() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isDeleted == null) {
            isDeleted = false;
        }
        if (passingPercentage == null) {
            passingPercentage = 70.0;
        }
        if (scoringRules == null) {
            scoringRules = new ArrayList<>();
        }
        if (assessmentQuestions == null) {
            assessmentQuestions = new ArrayList<>();
        }
    }

    @PreUpdate
    void onPreUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
