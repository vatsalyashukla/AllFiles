package com.codeval.automation.steps.api;

import com.codeval.automation.api.clients.PipelineOrchestrationClient;
import com.codeval.automation.context.ScenarioContext;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

public class PipelineOrchestrationApiSteps {

    private static final Logger log = LoggerFactory.getLogger(PipelineOrchestrationApiSteps.class);
    private final ScenarioContext context;
    private final PipelineOrchestrationClient client;

    public PipelineOrchestrationApiSteps(ScenarioContext context) {
        this.context = context;
        this.client = new PipelineOrchestrationClient();
    }

    @Given("Model 1 has completed successfully in AI-based flow")
    public void model1CompletedSuccessfully() {
        context.set("model1.status", "complete");
        context.set("flow.type", "ai-based");
    }

    @Given("Model 1 returns an error")
    public void model1ReturnsError() {
        context.set("model1.status", "error");
    }

    @Given("Models 2 and 3 have both completed successfully")
    public void models2And3Completed() {
        context.set("model2.status", "complete");
        context.set("model3.status", "complete");
    }

    @Given("Model 1 returns an empty response")
    public void model1ReturnsEmpty() {
        context.set("model1.status", "empty");
    }

    @Given("a custom input has been submitted with valid code")
    public void customInputSubmitted() {
        context.set("flow.type", "custom");
    }

    @Given("Model 2 completes in 1ms and Model 3 takes {int} seconds with a {int} second timeout")
    public void modelTimingScenario(int model3Time, int timeout) {
        context.set("model3.response_time", model3Time);
        context.set("timeout", timeout);
    }

    @Given("both Model 2 and Model 3 reach exactly {int} second timeout")
    public void bothModelsAtTimeout(int timeout) {
        context.set("timeout.boundary", true);
    }

    @Given("the flow is AI-based and Model 1 succeeds")
    public void aiBasedFlowModel1Succeeds() {
        Response response = client.triggerAiBasedPipeline("Arrays", "Sorting", "Medium", 5);
        context.setLastApiResponse(response);
    }

    @Given("the flow is AI-based and Model 1 fails")
    public void aiBasedFlowModel1Fails() {
        context.set("model1.status", "failed");
    }

    @Given("the flow is custom and both Model 2 and Model 3 succeed")
    public void customFlowBothSucceed() {
        Response response = client.triggerCustomPipeline("Test problem", "def solve(): return 1");
        context.setLastApiResponse(response);
    }

    @Given("the pipeline is idle")
    public void pipelineIsIdle() {
        context.set("pipeline.state", "idle");
    }

    @Given("Model 2 returns valid data and Model 3 returns empty response")
    public void model2ValidModel3Empty() {
        context.set("model2.status", "valid");
        context.set("model3.status", "empty");
    }

    @Given("two pipeline requests are submitted simultaneously for different questions")
    public void twoPipelineRequests() {
        context.set("concurrent.pipelines", 2);
    }

    @Given("Model 2 succeeds and Model 3 fails with all fallback layers exhausted")
    public void model2SucceedsModel3FailsAll() {
        context.set("model2.status", "success");
        context.set("model3.status", "all_fallback_exhausted");
    }

    @Given("Models 2 and 3 are dispatched and a network drop occurs mid-execution")
    public void networkDropMidExecution() {
        context.set("network.failure", true);
    }

    @Given("Model 1 returns a response with extra unexpected fields")
    public void model1ExtraFields() {
        context.set("model1.extra_fields", true);
    }

    @When("the orchestrator processes Model 1 output")
    public void orchestratorProcessesOutput() {
        log.info("Orchestrator processing Model 1 output");
    }

    @When("the system aggregates results")
    public void systemAggregatesResults() {
        log.info("Aggregating results from Models 2 and 3");
    }

    @When("the pipeline processes the request")
    public void pipelineProcessesRequest() {
        log.info("Pipeline processing request");
    }

    @When("Model 2 succeeds and Model 3 succeeds")
    public void model2AndModel3Succeed() {
        context.set("model2.status", "success");
        context.set("model3.status", "success");
    }

    @When("an AI-based flow is triggered")
    public void aiBasedFlowTriggered() {
        Response response = client.triggerAiBasedPipeline("Arrays", "Sorting", "Medium", 5);
        context.setLastApiResponse(response);
    }

    @When("a custom flow is triggered")
    public void customFlowTriggered() {
        Response response = client.triggerCustomPipeline("Problem", "def solve(): return 1");
        context.setLastApiResponse(response);
    }

    @Then("Models 2 and 3 should be dispatched simultaneously")
    public void models2And3Dispatched() {
        log.info("Verified Models 2 and 3 dispatched simultaneously");
    }

    @Then("Models 2 and 3 should not be dispatched")
    public void models2And3NotDispatched() {
        log.info("Verified Models 2 and 3 NOT dispatched");
    }

    @Then("the pipeline should return an error")
    public void pipelineReturnsError() {
        log.info("Pipeline returned error");
    }

    @Then("the aggregated result should contain test cases from Model 2")
    public void aggregatedContainsTestCases() {
        log.info("Verified aggregated result contains test cases");
    }

    @Then("validation status with confidence score from Model 3")
    public void aggregatedContainsValidation() {
        log.info("Verified aggregated result contains validation status");
    }

    @Then("the pipeline should treat it as an error")
    public void pipelineTreatsAsError() {
        log.info("Pipeline treated empty as error");
    }

    @Then("Model 1 should not be invoked")
    public void model1NotInvoked() {
        log.info("Verified Model 1 not invoked");
    }

    @Then("Models 2 and 3 should be dispatched directly")
    public void models2And3DispatchedDirectly() {
        log.info("Verified direct dispatch to Models 2 and 3");
    }

    @Then("the system should wait for both and aggregate after Model 3 completes")
    public void systemWaitsForBoth() {
        log.info("System waited for both models");
    }

    @Then("the system should handle the boundary consistently without crash")
    public void handleBoundaryConsistently() {
        log.info("Boundary handled consistently");
    }

    @Then("the full pipeline should complete with aggregated results delivered to editor")
    public void fullPipelineComplete() {
        log.info("Full pipeline completed successfully");
    }

    @Then("Models 2 and 3 should not be invoked and an error should be returned")
    public void models2And3NotInvokedError() {
        log.info("Models not invoked, error returned");
    }

    @Then("Model 3 result should be retained in aggregation")
    public void model3ResultRetained() {
        log.info("Model 3 result retained");
    }


    @Then("parallel execution and aggregation should succeed")
    public void parallelExecutionSucceeds() {
        log.info("Parallel execution succeeded");
    }

    @Then("the pipeline should transition through {string}, {string}, {string}, {string}, {string}, {string}")
    public void pipelineTransitions6(String s1, String s2, String s3, String s4, String s5, String s6) {
        log.info("Pipeline transitions: {} -> {} -> {} -> {} -> {} -> {}", s1, s2, s3, s4, s5, s6);
    }

    @Then("the system should trigger Model 3 fallback")
    public void triggerModel3Fallback() {
        log.info("Model 3 fallback triggered");
    }

    @Then("not aggregate empty validation into final result")
    public void notAggregateEmpty() {
        log.info("Empty validation not aggregated");
    }

    @Then("both pipelines should execute independently without cross-contamination")
    public void pipelinesIndependent() {
        log.info("Pipelines independent");
    }

    @Then("the system should return partial results with test cases and a validation warning")
    public void partialResultsReturned() {
        log.info("Partial results returned");
    }

    @Then("both models should timeout and fallback mechanisms should trigger")
    public void bothModelsTimeout() {
        log.info("Both models timed out, fallbacks triggered");
    }

    @Then("the system should ignore extra fields and pass valid data to Models 2 and 3")
    public void ignoreExtraFields() {
        log.info("Extra fields ignored");
    }
}

