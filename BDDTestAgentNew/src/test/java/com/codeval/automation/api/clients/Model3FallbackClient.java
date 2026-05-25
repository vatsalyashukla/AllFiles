package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class Model3FallbackClient extends BaseApiClient {

    private static final String FALLBACK_ENDPOINT = "/fallback/model3";

    public Response triggerFallback(String questionId, String failureReason) {
        Map<String, Object> body = new HashMap<>();
        body.put("question_id", questionId);
        body.put("failure_reason", failureReason);
        return post(FALLBACK_ENDPOINT + "/trigger", body);
    }

    public Response getFallbackStatus(String questionId) {
        return get(FALLBACK_ENDPOINT + "/status/" + questionId);
    }

    public Response overrideSoftWarning(String questionId, String adminToken) {
        Map<String, Object> body = new HashMap<>();
        body.put("question_id", questionId);
        body.put("admin_token", adminToken);
        return post(FALLBACK_ENDPOINT + "/override", body);
    }
}

