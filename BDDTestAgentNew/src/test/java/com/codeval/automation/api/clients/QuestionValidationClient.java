package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class QuestionValidationClient extends BaseApiClient {

    private static final String VALIDATION_ENDPOINT = "/validation";
    private static final String PRECHECK_ENDPOINT = "/validation/pre-check";

    public Response validateQuestion(String questionId) {
        return post(VALIDATION_ENDPOINT + "/" + questionId, "{}");
    }

    public Response runPreChecks(String questionId) {
        return post(PRECHECK_ENDPOINT + "/" + questionId, "{}");
    }

    public Response getValidationResult(String questionId) {
        return get(VALIDATION_ENDPOINT + "/" + questionId + "/result");
    }

    public Response submitQuestionForValidation(String questionContent, String topic, String solutionCode) {
        Map<String, Object> body = new HashMap<>();
        body.put("question_content", questionContent);
        body.put("topic", topic);
        body.put("solution_code", solutionCode);
        return post(VALIDATION_ENDPOINT, body);
    }
}

