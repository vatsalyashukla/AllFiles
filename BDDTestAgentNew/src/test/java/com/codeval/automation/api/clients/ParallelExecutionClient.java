package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class ParallelExecutionClient extends BaseApiClient {

    private static final String PARALLEL_ENDPOINT = "/pipeline/parallel";

    public Response dispatchParallelModels(String pipelineId) {
        return post(PARALLEL_ENDPOINT + "/dispatch/" + pipelineId, "{}");
    }

    public Response getParallelStatus(String pipelineId) {
        return get(PARALLEL_ENDPOINT + "/status/" + pipelineId);
    }

    public Response configureTimeout(String model, int timeoutSeconds) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("timeout_seconds", timeoutSeconds);
        return post(PARALLEL_ENDPOINT + "/configure-timeout", body);
    }

    public Response cancelExecution(String pipelineId) {
        return post(PARALLEL_ENDPOINT + "/cancel/" + pipelineId, "{}");
    }
}

