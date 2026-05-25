package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class Model2FallbackClient extends BaseApiClient {

    private static final String FALLBACK_ENDPOINT = "/fallback/model2";

    public Response triggerFallback(String questionId, String failureReason) {
        Map<String, Object> body = new HashMap<>();
        body.put("question_id", questionId);
        body.put("failure_reason", failureReason);
        return post(FALLBACK_ENDPOINT + "/trigger", body);
    }

    public Response getFallbackStatus(String questionId) {
        return get(FALLBACK_ENDPOINT + "/status/" + questionId);
    }

    public Response retryWithRefinedPrompt(String questionId) {
        return post(FALLBACK_ENDPOINT + "/retry/" + questionId, "{}");
    }

    public Response switchToAlternateModel(String questionId) {
        return post(FALLBACK_ENDPOINT + "/alternate/" + questionId, "{}");
    }
}

