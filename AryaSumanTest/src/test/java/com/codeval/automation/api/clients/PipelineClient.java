package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.Map;

public class PipelineClient extends BaseApiClient {

    private final String pipelineEndpoint;
    private final String customInputEndpoint;

    public PipelineClient() {
        this.pipelineEndpoint = config.get("pipeline.endpoint");
        this.customInputEndpoint = config.get("custom.input.endpoint");
    }

    public Response triggerAiFlow(Map<String, Object> attributes) {
        log.info("Triggering AI-based pipeline flow");
        return post(pipelineEndpoint, attributes);
    }

    public Response triggerCustomFlow(String problemStatement, String solutionCode) {
        log.info("Triggering custom input pipeline flow");
        return post(customInputEndpoint, Map.of(
                "problem_statement", problemStatement,
                "solution_code", solutionCode
        ));
    }

    public Response getPipelineStatus(String pipelineId) {
        log.info("Checking pipeline status: {}", pipelineId);
        return get(pipelineEndpoint + "/" + pipelineId + "/status");
    }

    public Response getAggregatedResults(String pipelineId) {
        log.info("Getting aggregated results for pipeline: {}", pipelineId);
        return get(pipelineEndpoint + "/" + pipelineId + "/results");
    }
}

