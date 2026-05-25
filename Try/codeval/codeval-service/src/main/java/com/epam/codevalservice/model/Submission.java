package com.epam.codevalservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "submissions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Code submission entity")
public class Submission {

    @Id
    @Column(name = "id", length = 50)
    @Schema(description = "Unique submission identifier")
    private String id;

    @Column(name = "user_id", nullable = false, length = 36)
    @Schema(description = "ID of the user who submitted the code")
    private String userId;

    @Column(name = "language", nullable = false, length = 50)
    @Schema(description = "Programming language of the submission")
    private String language;

    @Column(name = "code", columnDefinition = "LONGTEXT", nullable = false)
    @Schema(description = "Source code submitted for evaluation")
    private String code;

    @Column(name = "code_hash", unique = true, length = 255)
    @Schema(description = "SHA-256 hash of the submitted code for deduplication")
    private String codeHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    @Schema(description = "Current evaluation status of the submission")
    private SubmissionStatus status;

    @Column(name = "challenge_id", length = 100)
    @Schema(description = "Associated challenge identifier")
    private String challengeId;

    @Column(name = "submission_metadata", columnDefinition = "TEXT")
    @Schema(description = "Additional metadata as JSON string")
    private String submissionMetadata;

    @Column(name = "created_at")
    @Schema(description = "Submission creation timestamp")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;

    @Column(name = "is_deleted")
    @Schema(description = "Soft-delete flag for GDPR compliance")
    private boolean deleted;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = SubmissionStatus.QUEUED;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
