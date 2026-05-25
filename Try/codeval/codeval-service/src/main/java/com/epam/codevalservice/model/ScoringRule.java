package com.epam.codevalservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScoringRule {

    private String ruleId;
    private ScoringRuleType type;
    private Double weight;
    private String questionId;
    private Double minScore;
    private Double maxScore;
}
