package com.epam.codevalservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "results")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Evaluation result entity")
public class Result {

    @Id
    @Column(name = "id", length = 50)
    @Schema(description = "Unique result identifier")
    private String id;

    @Column(name = "submission_id", unique = true, nullable = false, length = 50)
    @Schema(description = "Associated submission identifier")
    private String submissionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "overall_result", nullable = false, length = 20)
    @Schema(description = "Overall evaluation result")
    private EvaluationResult overallResult;

    @Column(name = "test_results", columnDefinition = "TEXT")
    @Schema(description = "JSON array of individual test results")
    private String testResults;

    @Column(name = "total_execution_time_ms")
    @Schema(description = "Total execution time in milliseconds")
    private Integer totalExecutionTimeMs;

    @Column(name = "memory_used_mb")
    @Schema(description = "Memory used during execution in MB")
    private Integer memoryUsedMb;

    @Column(name = "error_message")
    @Schema(description = "Error message if evaluation failed")
    private String errorMessage;

    @Column(name = "completed_at")
    @Schema(description = "Timestamp when evaluation completed")
    private LocalDateTime completedAt;

    @Column(name = "created_at")
    @Schema(description = "Record creation timestamp")
    private LocalDateTime createdAt;

    @Column(name = "is_deleted")
    @Schema(description = "Soft-delete flag")
    private boolean deleted;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
