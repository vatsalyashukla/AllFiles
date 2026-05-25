package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.Map;

public class Model3Client extends BaseApiClient {

    private final String endpoint;

    public Model3Client() {
        this.endpoint = config.get("model3.endpoint");
    }

    public Response validateQuestion(Map<String, Object> questionPackage) {
        log.info("Invoking AI Model 3 for question validation");
        return post(endpoint, questionPackage);
    }

    public Response validateQuestion(String problemStatement, String solutionCode, String topic, String difficulty) {
        return validateQuestion(Map.of(
                "problem_statement", problemStatement,
                "solution_code", solutionCode,
                "topic", topic,
                "difficulty", difficulty
        ));
    }
}

