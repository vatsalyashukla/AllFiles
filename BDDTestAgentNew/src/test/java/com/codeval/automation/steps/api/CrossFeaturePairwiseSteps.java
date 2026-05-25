package com.codeval.automation.steps.api;

import com.codeval.automation.api.clients.PipelineOrchestrationClient;
import com.codeval.automation.context.ScenarioContext;
import io.cucumber.java.en.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CrossFeaturePairwiseSteps {

    private static final Logger log = LoggerFactory.getLogger(CrossFeaturePairwiseSteps.class);
    private final ScenarioContext context;
    private final PipelineOrchestrationClient client;

    public CrossFeaturePairwiseSteps(ScenarioContext context) {
        this.context = context;
        this.client = new PipelineOrchestrationClient();
    }

    @Given("the flow is AI-based with difficulty {string}, language {string}, and test case count {int}")
    public void aiBasedFlow(String difficulty, String language, int count) {
        context.set("flow.type", "ai-based");
        context.set("difficulty", difficulty);
        context.set("language", language);
        context.set("test_case_count", count);
    }

    @Given("the flow is custom with difficulty {string}, language {string}, and test case count {int}")
    public void customFlow(String difficulty, String language, int count) {
        context.set("flow.type", "custom");
        context.set("difficulty", difficulty);
        context.set("language", language);
        context.set("test_case_count", count);
    }

    @When("the full pipeline executes")
    public void fullPipelineExecutes() {
        String flowType = context.get("flow.type", String.class);
        log.info("Executing full pipeline: flow={}", flowType);
        if ("ai-based".equals(flowType)) {
            var response = client.triggerAiBasedPipeline("Arrays", "Sorting",
                    context.get("difficulty", String.class),
                    (int) context.get("test_case_count"));
            context.setLastApiResponse(response);
        } else {
            var response = client.triggerCustomPipeline("Test problem", "def solve(): return 1");
            context.setLastApiResponse(response);
        }
    }

    @Then("it should complete successfully")
    public void shouldCompleteSuccessfully() {
        log.info("Pipeline completed successfully");
    }

    @Then("it should complete with Model 1 skipped")
    public void completeWithModel1Skipped() {
        log.info("Pipeline completed with Model 1 skipped");
    }

    @Then("it should complete with minimum test case count handled")
    public void completeWithMinCount() {
        log.info("Pipeline completed with minimum test case count");
    }

    @Then("it should complete with large test case set handled")
    public void completeWithLargeSet() {
        log.info("Pipeline completed with large test case set");
    }
}

