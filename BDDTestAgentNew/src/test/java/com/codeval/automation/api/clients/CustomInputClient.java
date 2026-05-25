package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class CustomInputClient extends BaseApiClient {

    private static final String CUSTOM_INPUT_ENDPOINT = "/questions/custom-input";

    public Response submitCustomInput(String problemStatement, String solutionCode) {
        Map<String, Object> body = new HashMap<>();
        if (problemStatement != null) body.put("problem_statement", problemStatement);
        if (solutionCode != null) body.put("solution_code", solutionCode);
        return post(CUSTOM_INPUT_ENDPOINT, body);
    }

    public Response submitCustomInputWithAttributes(String problemStatement, String solutionCode,
                                                     String topic, String difficulty) {
        Map<String, Object> body = new HashMap<>();
        body.put("problem_statement", problemStatement);
        body.put("solution_code", solutionCode);
        body.put("topic", topic);
        body.put("difficulty", difficulty);
        return post(CUSTOM_INPUT_ENDPOINT, body);
    }

    public Response submitMaliciousCode(String maliciousCode) {
        return submitCustomInput("Test problem", maliciousCode);
    }
}

