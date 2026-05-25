package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class PromptEngineClient extends BaseApiClient {

    private static final String PROMPT_ENDPOINT = "/prompt-engine";

    public Response generatePrompt(String model, String topic, String subTopic, String difficulty, int count) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("topic", topic);
        body.put("sub_topic", subTopic);
        body.put("difficulty", difficulty);
        body.put("test_case_count", count);
        return post(PROMPT_ENDPOINT + "/generate", body);
    }

    public Response getPromptTemplate(String model) {
        return get(PROMPT_ENDPOINT + "/templates/" + model);
    }

    public Response validateResponse(String model, String responseBody) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("response_body", responseBody);
        return post(PROMPT_ENDPOINT + "/validate-response", body);
    }
}

