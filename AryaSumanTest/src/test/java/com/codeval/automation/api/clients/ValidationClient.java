package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class ValidationClient extends BaseApiClient {

    private final String validationEndpoint;

    public ValidationClient() {
        this.validationEndpoint = config.get("validation.endpoint");
    }

    public Response validateInputAttributes(Map<String, Object> attributes) {
        log.info("Validating input attributes");
        return post(validationEndpoint + "/attributes", attributes);
    }

    public Response validateCustomCode(String solutionCode) {
        log.info("Validating custom solution code executability");
        return post(validationEndpoint + "/code", Map.of("solution_code", solutionCode));
    }

    public Response submitGenerationRequestWithout(String missingField,
                                                    String topic, String subTopic,
                                                    String difficulty, int testCaseCount) {
        Map<String, Object> payload = new HashMap<>();
        if (!"topic".equals(missingField)) payload.put("topic", topic);
        if (!"sub-topic".equals(missingField)) payload.put("sub_topic", subTopic);
        if (!"difficulty level".equals(missingField)) payload.put("difficulty", difficulty);
        if (!"test case count".equals(missingField)) payload.put("test_case_count", testCaseCount);
        return post(config.get("model1.endpoint"), payload);
    }
}

