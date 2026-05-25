package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.Map;

public class Model2Client extends BaseApiClient {

    private final String endpoint;

    public Model2Client() {
        this.endpoint = config.get("model2.endpoint");
    }

    public Response generateTestCases(String problemStatement, String solutionCode) {
        log.info("Invoking AI Model 2 for test case generation");
        return post(endpoint, Map.of(
                "problem_statement", problemStatement,
                "solution_code", solutionCode
        ));
    }

    public Response generateTestCases(Map<String, Object> payload) {
        log.info("Invoking AI Model 2 for test case generation");
        return post(endpoint, payload);
    }
}

