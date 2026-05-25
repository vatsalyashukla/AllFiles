package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.Map;

public class EditorApiClient extends BaseApiClient {

    private final String editorEndpoint;
    private final String publishEndpoint;

    public EditorApiClient() {
        this.editorEndpoint = config.get("editor.endpoint");
        this.publishEndpoint = config.get("publish.endpoint");
    }

    public Response getQuestionData(String questionId) {
        log.info("Getting question data for editor: {}", questionId);
        return get(editorEndpoint + "/" + questionId);
    }

    public Response publishQuestion(String questionId) {
        log.info("Publishing question: {}", questionId);
        return post(publishEndpoint, Map.of("question_id", questionId));
    }

    public Response publishWithOverride(String questionId) {
        log.info("Publishing question with admin override: {}", questionId);
        return post(publishEndpoint, Map.of(
                "question_id", questionId,
                "admin_override", true
        ));
    }

    public Response updateQuestion(String questionId, Map<String, Object> updates) {
        log.info("Updating question: {}", questionId);
        return put(editorEndpoint + "/" + questionId, updates);
    }
}

