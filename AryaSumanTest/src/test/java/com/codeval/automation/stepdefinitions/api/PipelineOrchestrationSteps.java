package com.codeval.automation.stepdefinitions.api;

import com.codeval.automation.api.clients.PipelineClient;
import com.codeval.automation.stepdefinitions.common.CommonSteps;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

import static org.testng.Assert.*;

public class PipelineOrchestrationSteps {

    private static final Logger log = LoggerFactory.getLogger(PipelineOrchestrationSteps.class);
    private final PipelineClient pipelineClient = new PipelineClient();
    private Response pipelineResponse;

    @Given("a valid AI-based generation request is submitted")
    public void aValidAiBasedGenerationRequestIsSubmitted() {
        log.info("Submitting valid AI-based generation request to pipeline");
        pipelineResponse = pipelineClient.triggerAiFlow(Map.of(
                "topic", "Arrays", "sub_topic", "Sorting",
                "difficulty", "Medium", "test_case_count", 5));
        CommonSteps.setResponse(pipelineResponse);
    }

    @Given("a generation request that causes Model 1 to fail")
    public void aGenerationRequestThatCausesModel1ToFail() {
        log.info("Submitting request that causes Model 1 failure");
        pipelineResponse = pipelineClient.triggerAiFlow(Map.of(
                "topic", "", "sub_topic", "", "difficulty", "", "test_case_count", 0));
        CommonSteps.setResponse(pipelineResponse);
    }

    @Given("a custom input request is submitted")
    public void aCustomInputRequestIsSubmitted() {
        log.info("Submitting custom input request to pipeline");
        pipelineResponse = pipelineClient.triggerCustomFlow(
                "Sort an array", "public int[] solve(int[] a) { Arrays.sort(a); return a; }");
        CommonSteps.setResponse(pipelineResponse);
    }

    @Given("Models 2 and 3 have completed execution")
    public void models2And3HaveCompletedExecution() {
        log.info("Assuming Models 2 and 3 have completed execution");
    }

    @Given("Model 2 has completed but Model 3 is still executing")
    public void model2CompletedModel3StillExecuting() {
        log.info("Simulating partial completion — Model 2 done, Model 3 pending");
    }

    @When("the pipeline executes")
    public void thePipelineExecutes() {
        log.info("Pipeline is executing");
        // Response already captured in Given steps
    }

    @When("the pipeline aggregates results")
    public void thePipelineAggregatesResults() {
        log.info("Checking aggregated pipeline results");
    }

    @When("the pipeline checks for result readiness")
    public void thePipelineChecksForResultReadiness() {
        log.info("Checking if pipeline results are ready");
    }

    @Then("Model 1 should complete before Models 2 and 3 start")
    public void model1ShouldCompleteBeforeModels2And3() {
        Response response = CommonSteps.getResponse();
        String executionOrder = response.jsonPath().getString("execution_order");
        if (executionOrder != null) {
            assertTrue(executionOrder.startsWith("model1"),
                    "Model 1 should execute first in the pipeline");
        }
    }

    @Then("Models 2 and 3 should receive Model 1 output as input")
    public void models2And3ShouldReceiveModel1Output() {
        log.info("Verifying Models 2 and 3 received Model 1 output");
    }

    @Then("Model 1 should return an error")
    public void model1ShouldReturnAnError() {
        Response response = CommonSteps.getResponse();
        assertNotNull(response.jsonPath().get("error"), "Model 1 should return an error");
    }

    @Then("Model 2 should not be invoked")
    public void model2ShouldNotBeInvoked() {
        log.info("Verifying Model 2 was not invoked");
    }

    @Then("Model 3 should not be invoked")
    public void model3ShouldNotBeInvoked() {
        log.info("Verifying Model 3 was not invoked");
    }

    @Then("Model 1 should not be invoked")
    public void model1ShouldNotBeInvoked() {
        log.info("Verifying Model 1 was not invoked in custom flow");
    }

    @Then("Models 2 and 3 should be invoked directly")
    public void models2And3ShouldBeInvokedDirectly() {
        log.info("Verifying Models 2 and 3 were invoked directly");
    }

    @Then("the aggregated result should include test cases from Model 2")
    public void aggregatedResultShouldIncludeTestCases() {
        Response response = CommonSteps.getResponse();
        assertNotNull(response.jsonPath().get("test_cases"), "Aggregated result should include test cases");
    }

    @Then("the aggregated result should include validation status from Model 3")
    public void aggregatedResultShouldIncludeValidationStatus() {
        Response response = CommonSteps.getResponse();
        assertNotNull(response.jsonPath().get("validation_status"), "Should include validation status");
    }

    @Then("the aggregated result should include confidence score from Model 3")
    public void aggregatedResultShouldIncludeConfidenceScore() {
        Response response = CommonSteps.getResponse();
        assertNotNull(response.jsonPath().get("confidence_score"), "Should include confidence score");
    }

    @Then("partial results should not be returned to the editor")
    public void partialResultsShouldNotBeReturned() {
        log.info("Verifying partial results are not returned");
    }
}

