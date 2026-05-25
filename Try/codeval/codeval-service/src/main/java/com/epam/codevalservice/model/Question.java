package com.epam.codevalservice.model;

import java.util.HashSet;
import java.util.List;
import java.util.Set;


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
import jakarta.persistence.AttributeOverride;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "questions")
@AttributeOverride(name = "title", column = @Column(nullable = false, unique = true))
@AttributeOverride(name = "codingQuestion", column = @Column(columnDefinition = "TEXT", nullable = false))
@AttributeOverride(name = "questionType", column = @Column(nullable = false))
@AttributeOverride(name = "difficulty", column = @Column(nullable = false))
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class Question extends BaseQuestionContent {

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "question_sample_test_cases", joinColumns = @JoinColumn(name = "question_id"))
    @OrderColumn(name = "position")
    @Builder.Default
    private List<QuestionTestCase> sampleTestCases = new java.util.ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "question_hidden_edge_test_cases", joinColumns = @JoinColumn(name = "question_id"))
    @OrderColumn(name = "position")
    @Builder.Default
    private List<QuestionTestCase> hiddenEdgeTestCases = new java.util.ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "question_warning_messages", joinColumns = @JoinColumn(name = "question_id"))
    @Column(name = "warning_message", columnDefinition = "TEXT")
    @OrderColumn(name = "position")
    @Builder.Default
    private List<String> warningMessages = new java.util.ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "question_tags", joinColumns = @JoinColumn(name = "question_id"))
    @Column(name = "tag")
    @Builder.Default
    private Set<String> tags = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionStatus status;
}
