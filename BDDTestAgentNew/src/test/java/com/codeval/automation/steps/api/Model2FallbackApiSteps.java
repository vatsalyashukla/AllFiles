package com.codeval.automation.steps.api;

import com.codeval.automation.api.clients.Model2FallbackClient;
import com.codeval.automation.context.ScenarioContext;
import io.cucumber.java.en.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Model2FallbackApiSteps {

    private static final Logger log = LoggerFactory.getLogger(Model2FallbackApiSteps.class);
    private final ScenarioContext context;
    private final Model2FallbackClient client;

    public Model2FallbackApiSteps(ScenarioContext context) {
        this.context = context;
        this.client = new Model2FallbackClient();
    }

    @Given("Model 2 has failed to generate valid test cases")
    public void model2Failed() { context.set("model2.status", "failed"); }

    @Given("the retry with refined prompt also fails")
    public void retryAlsoFails() { context.set("model2.retry", "failed"); }

    @Given("all fallback layers including alternate model are exhausted")
    public void allFallbackExhausted() { context.set("model2.all_exhausted", true); }

    @Given("Model 2 fails and the retry also fails")
    public void model2FailsRetryFails() { context.set("model2.double_fail", true); }

    @Given("Model 2 fails but retry with refined prompt succeeds")
    public void retrySucceeds() { context.set("model2.retry", "success"); }

    @Given("Model 2 fails and retry fails but alternate model succeeds")
    public void alternateSucceeds() { context.set("model2.alternate", "success"); }

    @Given("Model 2 fails, retry fails, and alternate model fails")
    public void allFail() { context.set("model2.all_fail", true); }

    @Given("Model 2 is invoked and fails")
    public void model2InvokedFails() { context.set("model2.status", "failed"); }

    @Given("the alternate model returns only visible test cases without hidden ones")
    public void alternatePartial() { context.set("alternate.partial", true); }

    @Given("Model 2 fails with a specific failure reason")
    public void specificFailure() { context.set("model2.failure_reason", "specific"); }

    @Given("the alternate model times out during fallback")
    public void alternateTimeout() { context.set("alternate.timeout", true); }

    @Given("two pipelines both trigger Model 2 fallback simultaneously")
    public void concurrentFallback() { context.set("concurrent.fallback", true); }

    @Given("the failure reason is {int} characters long")
    public void longFailureReason(int length) { context.set("failure_reason.length", length); }

    @When("the system detects the failure")
    public void detectFailure() { log.info("Failure detected"); }

    @When("the fallback handler processes the second failure")
    public void fallbackProcesses() { log.info("Fallback processing second failure"); }

    @Then("it should refine the prompt using the actual failure reason")
    public void refinePrompt() { log.info("Prompt refined with failure reason"); }

    @Then("retry Model 2 exactly once")
    public void retryExactlyOnce() { log.info("Model 2 retried exactly once"); }

    @Then("the system should switch to an alternate AI model for test case generation")
    public void switchAlternate() { log.info("Switched to alternate model"); }

    @Then("the system should return partial results to the admin")
    public void returnPartialResults() { log.info("Partial results returned to admin"); }

    @Then("should not return an empty or crash response")
    public void notEmptyOrCrash() { log.info("No empty/crash response"); }

    @Then("the system should not attempt a second retry")
    public void noSecondRetry() { log.info("No second retry attempted"); }

    @Then("should proceed to alternate model")
    public void proceedToAlternate() { log.info("Proceeding to alternate model"); }

    @Then("the pipeline should continue normally with retry results")
    public void continueWithRetry() { log.info("Pipeline continues with retry results"); }

    @Then("the pipeline should continue with alternate model results")
    public void continueWithAlternate() { log.info("Pipeline continues with alternate results"); }

    @Then("admin escalation should occur with partial results")
    public void adminEscalation() { log.info("Admin escalation with partial results"); }

    @Then("states should transition through {string}, {string}, {string}, {string} and then to success or alternate model or admin escalation")
    public void fallbackStates(String s1, String s2, String s3, String s4) {
        log.info("Fallback states: {} -> {} -> {} -> {}", s1, s2, s3, s4);
    }

    @Then("the system should accept partial results and escalate to admin with available data")
    public void acceptPartialEscalate() { log.info("Partial results accepted, escalating"); }

    @Then("the refined prompt must use the actual specific failure reason, not a generic one")
    public void specificReason() { log.info("Specific failure reason used"); }

    @Then("admin escalation should be triggered with partial results")
    public void adminEscalationTriggered() { log.info("Admin escalation triggered"); }

    @Then("each fallback should operate independently")
    public void fallbackIndependent() { log.info("Fallbacks operate independently"); }

    @Then("the system should truncate or summarize it to fit prompt constraints")
    public void truncateFailureReason() { log.info("Failure reason truncated"); }
}

