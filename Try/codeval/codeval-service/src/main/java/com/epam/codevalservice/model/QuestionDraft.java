package com.epam.codevalservice.model;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "question_drafts")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class QuestionDraft extends BaseQuestionContent {

    @Column(nullable = true)
    private UUID questionId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "question_draft_sample_test_cases", joinColumns = @JoinColumn(name = "draft_id"))
    @OrderColumn(name = "position")
    @Builder.Default
    private List<QuestionTestCase> sampleTestCases = new java.util.ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "question_draft_hidden_edge_test_cases", joinColumns = @JoinColumn(name = "draft_id"))
    @OrderColumn(name = "position")
    @Builder.Default
    private List<QuestionTestCase> hiddenEdgeTestCases = new java.util.ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "question_draft_warning_messages", joinColumns = @JoinColumn(name = "draft_id"))
    @Column(name = "warning_message", columnDefinition = "TEXT")
    @OrderColumn(name = "position")
    @Builder.Default
    private List<String> warningMessages = new java.util.ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "question_draft_tags", joinColumns = @JoinColumn(name = "draft_id"))
    @Column(name = "tag")
    @Builder.Default
    private Set<String> tags = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DraftStatus draftStatus;

    private String lastModifiedBy;
}
