package com.epam.codevalservice.validation;

import com.epam.codevalservice.dto.AssessmentRequest;
import com.epam.codevalservice.dto.ScoringRuleDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ScoringIntegrityValidator implements ConstraintValidator<ValidScoringIntegrity, AssessmentRequest> {

    private static final String SCORING_RULES_FIELD = "scoringRules";
    private static final double MAX_WEIGHT_SUM = 1.0;
    private static final double EPSILON = 1e-9;

    @Override
    public boolean isValid(AssessmentRequest value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        List<ScoringRuleDto> rules = value.scoringRules();
        if (rules == null || rules.isEmpty()) {
            return true;
        }

        Set<String> questionIds = value.questionIds() == null
            ? Collections.emptySet()
            : new HashSet<>(value.questionIds());

        context.disableDefaultConstraintViolation();
        boolean valid = true;

        valid &= validateNullAndDuplicateRules(rules, context);
        valid &= validateRuleConsistency(rules, questionIds, context);
        valid &= validateWeightSum(rules, context);

        return valid;
    }

    private boolean validateNullAndDuplicateRules(List<ScoringRuleDto> rules,
                                                  ConstraintValidatorContext context) {
        boolean valid = true;
        Set<String> seenRuleIds = new HashSet<>();

        for (int i = 0; i < rules.size(); i++) {
            ScoringRuleDto rule = rules.get(i);
            if (rule == null) {
                addIndexedViolation(context, i, "scoringRule must not be null", null);
                valid = false;
            } else if (rule.ruleId() != null && !seenRuleIds.add(rule.ruleId())) {
                addViolation(context, "Duplicate scoring rule ID: " + rule.ruleId());
                valid = false;
            }
        }

        return valid;
    }

    private boolean validateRuleConsistency(List<ScoringRuleDto> rules,
                                            Set<String> questionIds,
                                            ConstraintValidatorContext context) {
        boolean valid = true;
        for (int i = 0; i < rules.size(); i++) {
            ScoringRuleDto rule = rules.get(i);

            if (rule != null) {
                if (rule.maxScore() != null && rule.minScore() != null
                        && rule.maxScore() < rule.minScore()) {
                    addIndexedViolation(context, i,
                            "maxScore must be >= minScore (" + rule.minScore() + ")",
                            "maxScore");
                    valid = false;
                }

                if (rule.questionId() != null && !questionIds.contains(rule.questionId())) {
                    addIndexedViolation(context, i,
                            "scoring rule questionId must exist in questionIds",
                            "questionId");
                    valid = false;
                }
            }
        }

        return valid;
    }

    private boolean validateWeightSum(List<ScoringRuleDto> rules, ConstraintValidatorContext context) {
        double weightSum = rules.stream()
                .filter(r -> r != null)
                .filter(r -> r.weight() != null)
                .mapToDouble(ScoringRuleDto::weight)
                .sum();

        if (weightSum > MAX_WEIGHT_SUM + EPSILON) {
            addViolation(context,
                    "Sum of scoring rule weights must not exceed 1.0 (current: " + weightSum + ")");
            return false;
        }

        return true;
    }

    private void addViolation(ConstraintValidatorContext context, String message) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(SCORING_RULES_FIELD)
                .addConstraintViolation();
    }

    private void addIndexedViolation(ConstraintValidatorContext context,
                                     int index,
                                     String message,
                                     String nestedProperty) {
        var builder = context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(SCORING_RULES_FIELD)
                .inIterable().atIndex(index);
        if (nestedProperty == null) {
            builder.addConstraintViolation();
        } else {
            builder.addPropertyNode(nestedProperty).addConstraintViolation();
        }
    }
}
