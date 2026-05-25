package com.codeval.automation.api.builders;

import java.util.HashMap;
import java.util.Map;

public class PayloadBuilder {

    private final Map<String, Object> payload = new HashMap<>();

    public static PayloadBuilder create() {
        return new PayloadBuilder();
    }

    public PayloadBuilder with(String key, Object value) {
        payload.put(key, value);
        return this;
    }

    public PayloadBuilder topic(String topic) { return with("topic", topic); }
    public PayloadBuilder subTopic(String subTopic) { return with("sub_topic", subTopic); }
    public PayloadBuilder difficulty(String difficulty) { return with("difficulty", difficulty); }
    public PayloadBuilder testCaseCount(int count) { return with("test_case_count", count); }
    public PayloadBuilder problemStatement(String ps) { return with("problem_statement", ps); }
    public PayloadBuilder solutionCode(String code) { return with("solution_code", code); }
    public PayloadBuilder adminOverride(boolean override) { return with("admin_override", override); }
    public PayloadBuilder questionId(String id) { return with("question_id", id); }

    public Map<String, Object> build() {
        return new HashMap<>(payload);
    }
}

