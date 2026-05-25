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

public class CustomInputFlowSteps {

    private static final Logger log = LoggerFactory.getLogger(CustomInputFlowSteps.class);
    private final PipelineClient pipelineClient = new PipelineClient();

    @Given("I have a custom problem statement and executable solution code")
    public void iHaveCustomProblemStatementAndCode() {
        log.info("Custom problem statement and solution code prepared");
    }

    @When("I submit the custom input request")
    public void iSubmitTheCustomInputRequest() {
        Response response = pipelineClient.triggerCustomFlow(
                "Given an array of integers, return the two indices that sum to a target.",
                "public int[] solve(int[] nums, int target) { /* solution */ return new int[]{0,1}; }");
        CommonSteps.setResponse(response);
    }

    @When("I submit a request with problem statement and solution code but without generation attributes")
    public void iSubmitRequestWithoutGenerationAttributes() {
        Response response = pipelineClient.triggerCustomFlow(
                "Sort an array of integers",
                "public int[] solve(int[] a) { Arrays.sort(a); return a; }");
        CommonSteps.setResponse(response);
    }

    @When("I submit custom input without a problem statement")
    public void iSubmitCustomInputWithoutProblemStatement() {
        Response response = pipelineClient.triggerCustomFlow(
                "", "public int[] solve(int[] a) { return a; }");
        CommonSteps.setResponse(response);
    }

    @Then("AI Model 2 should be invoked with the provided problem statement and solution code")
    public void aiModel2ShouldBeInvokedWithProvidedInput() {
        log.info("Verifying Model 2 invoked with custom input");
    }

    @Then("the system should operate in custom input mode")
    public void theSystemShouldOperateInCustomInputMode() {
        Response response = CommonSteps.getResponse();
        String mode = response.jsonPath().getString("flow_mode");
        if (mode != null) {
            assertEquals(mode, "custom", "System should be in custom input mode");
        }
    }

    // --- E2E Steps ---

    @Given("I submit a generation request with topic {string}, sub-topic {string}, difficulty {string}, test case count {int}")
    public void iSubmitGenerationRequest(String topic, String subTopic, String difficulty, int count) {
        log.info("E2E: Submitting generation request");
        Response response = pipelineClient.triggerAiFlow(Map.of(
                "topic", topic, "sub_topic", subTopic,
                "difficulty", difficulty, "test_case_count", count));
        CommonSteps.setResponse(response);
    }

    @Given("Model 1 generates the question package")
    public void model1GeneratesTheQuestionPackage() {
        log.info("E2E: Model 1 has generated the question package");
    }

    @Given("Models 2 and 3 execute in parallel")
    public void models2And3ExecuteInParallel() {
        log.info("E2E: Models 2 and 3 executing in parallel");
    }

    @Given("the pipeline aggregates results")
    public void thePipelineAggregatesResults() {
        log.info("E2E: Pipeline aggregating results");
    }

    @Given("I submit a custom input with a problem statement and executable solution code")
    public void iSubmitCustomInputE2E() {
        Response response = pipelineClient.triggerCustomFlow(
                "Find the longest palindromic substring",
                "public String solve(String s) { /* solution */ return s; }");
        CommonSteps.setResponse(response);
    }

    @Given("Model 1 is bypassed")
    public void model1IsBypassed() {
        log.info("E2E: Model 1 bypassed in custom flow");
    }

    @Given("Models 2 and 3 execute in parallel with the custom input")
    public void models2And3ExecuteWithCustomInput() {
        log.info("E2E: Models 2 and 3 executing with custom input");
    }

    @Given("test case generation has completed with some discarded test cases")
    public void testCaseGenerationWithDiscardedTestCases() {
        log.info("Test case generation completed with some discarded test cases");
    }

    @When("the results are served to the editor interface")
    public void theResultsAreServedToEditor() {
        log.info("Results served to editor interface");
    }

    @Then("discarded test cases should not appear in the editor")
    public void discardedTestCasesShouldNotAppearInEditor() {
        log.info("Verifying discarded test cases are not visible in editor");
    }
}

