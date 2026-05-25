package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class QuestionGenerationClient extends BaseApiClient {

    private static final String GENERATE_ENDPOINT = "/questions/generate";
    private static final String VALIDATE_ATTRIBUTES_ENDPOINT = "/questions/validate-attributes";

    public Response generateQuestion(String topic, String subTopic, String difficulty, Integer testCaseCount) {
        Map<String, Object> body = new HashMap<>();
        if (topic != null) body.put("topic", topic);
        if (subTopic != null) body.put("sub_topic", subTopic);
        if (difficulty != null) body.put("difficulty", difficulty);
        if (testCaseCount != null) body.put("test_case_count", testCaseCount);
        return post(GENERATE_ENDPOINT, body);
    }

    public Response generateQuestionWithCustomInput(String topic, String subTopic, String difficulty,
                                                     Integer testCaseCount, String customInput) {
        Map<String, Object> body = new HashMap<>();
        body.put("topic", topic);
        body.put("sub_topic", subTopic);
        body.put("difficulty", difficulty);
        body.put("test_case_count", testCaseCount);
        body.put("custom_input", customInput);
        return post(GENERATE_ENDPOINT, body);
    }

    public Response generateWithAllMissing() {
        return post(GENERATE_ENDPOINT, "{}");
    }

    public Response getQuestionById(String questionId) {
        return get("/questions/" + questionId);
    }

    public Response generateWithLongTopic(int length) {
        String longTopic = "A".repeat(length);
        return generateQuestion(longTopic, "Sorting", "Easy", 5);
    }
}

