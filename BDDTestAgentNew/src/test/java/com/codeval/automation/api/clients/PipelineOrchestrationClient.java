package com.codeval.automation.api.clients;

import com.codeval.automation.base.BaseApiClient;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class PipelineOrchestrationClient extends BaseApiClient {

    private static final String PIPELINE_TRIGGER = "/pipeline/trigger";
    private static final String PIPELINE_STATUS = "/pipeline/status";

    public Response triggerAiBasedPipeline(String topic, String subTopic, String difficulty, int testCaseCount) {
        Map<String, Object> body = new HashMap<>();
        body.put("flow_type", "ai-based");
        body.put("topic", topic);
        body.put("sub_topic", subTopic);
        body.put("difficulty", difficulty);
        body.put("test_case_count", testCaseCount);
        return post(PIPELINE_TRIGGER, body);
    }

    public Response triggerCustomPipeline(String problemStatement, String solutionCode) {
        Map<String, Object> body = new HashMap<>();
        body.put("flow_type", "custom");
        body.put("problem_statement", problemStatement);
        body.put("solution_code", solutionCode);
        return post(PIPELINE_TRIGGER, body);
    }

    public Response getPipelineStatus(String pipelineId) {
        return get(PIPELINE_STATUS + "/" + pipelineId);
    }

    public Response getAggregatedResults(String pipelineId) {
        return get("/pipeline/" + pipelineId + "/results");
    }
}

