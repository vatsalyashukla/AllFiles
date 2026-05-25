package com.epam.codevalservice.model;


import java.time.Instant;
import java.util.Set;

import org.springframework.data.domain.Pageable;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class QuestionFilterCriteria {

    private QuestionType questionType;
    private DifficultyLevel difficulty;
    private Set<String> tags;
    private QuestionStatus status;
    private String language;
    private String searchText;
    private Instant createdAfter;
    private Instant createdBefore;
    private Pageable pageable;

    @Builder.Default
    private boolean includeDeprecated = false;
}
