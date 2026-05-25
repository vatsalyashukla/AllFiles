package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

public class TestCaseGenerationClient extends BaseApiClient {

    private static final String TEST_CASES_ENDPOINT = "/test-cases";

    public Response getGeneratedTestCases(String questionId) {
        return get(TEST_CASES_ENDPOINT + "/" + questionId);
    }

    public Response validateTestCases(String questionId) {
        return post(TEST_CASES_ENDPOINT + "/" + questionId + "/validate", "{}");
    }

    public Response getVisibleTestCases(String questionId) {
        return get(TEST_CASES_ENDPOINT + "/" + questionId + "/visible");
    }

    public Response getHiddenTestCases(String questionId) {
        return get(TEST_CASES_ENDPOINT + "/" + questionId + "/hidden");
    }
}

