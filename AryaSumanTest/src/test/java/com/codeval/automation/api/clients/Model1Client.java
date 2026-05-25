package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.Map;

public class Model1Client extends BaseApiClient {

    private final String endpoint;

    public Model1Client() {
        this.endpoint = config.get("model1.endpoint");
    }

    public Response generateQuestion(Map<String, Object> attributes) {
        log.info("Invoking AI Model 1 for question generation");
        return post(endpoint, attributes);
    }

    public Response generateQuestion(String topic, String subTopic, String difficulty, int testCaseCount) {
        return generateQuestion(Map.of(
                "topic", topic,
                "sub_topic", subTopic,
                "difficulty", difficulty,
                "test_case_count", testCaseCount
        ));
    }
}

