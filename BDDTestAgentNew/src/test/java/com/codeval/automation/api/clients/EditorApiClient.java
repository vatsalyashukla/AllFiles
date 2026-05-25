package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class EditorApiClient extends BaseApiClient {

    private static final String EDITOR_ENDPOINT = "/editor";

    public Response getQuestionData(String questionId) {
        return get(EDITOR_ENDPOINT + "/questions/" + questionId);
    }

    public Response publishQuestion(String questionId) {
        return post(EDITOR_ENDPOINT + "/questions/" + questionId + "/publish", "{}");
    }

    public Response overrideAndPublish(String questionId, String adminToken) {
        Map<String, Object> body = new HashMap<>();
        body.put("admin_token", adminToken);
        body.put("override", true);
        return post(EDITOR_ENDPOINT + "/questions/" + questionId + "/publish", body);
    }

    public Response updateQuestion(String questionId, String updatedContent) {
        Map<String, Object> body = new HashMap<>();
        body.put("content", updatedContent);
        return put(EDITOR_ENDPOINT + "/questions/" + questionId, body);
    }

    public Response getValidationStatus(String questionId) {
        return get(EDITOR_ENDPOINT + "/questions/" + questionId + "/validation-status");
    }
}

