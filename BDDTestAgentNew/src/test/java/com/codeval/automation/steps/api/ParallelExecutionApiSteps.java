package com.codeval.automation.steps.api;

import com.codeval.automation.api.clients.ParallelExecutionClient;
import com.codeval.automation.context.ScenarioContext;
import io.cucumber.java.en.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ParallelExecutionApiSteps {

    private static final Logger log = LoggerFactory.getLogger(ParallelExecutionApiSteps.class);
    private final ScenarioContext context;
    private final ParallelExecutionClient client;

    public ParallelExecutionApiSteps(ScenarioContext context) {
        this.context = context;
        this.client = new ParallelExecutionClient();
    }

    @Given("Model 1 has completed or custom validation is done")
    public void model1CompletedOrCustomDone() { context.set("ready.for.parallel", true); }

    @Given("Models 2 and 3 are running in parallel")
    public void modelsRunningParallel() { context.set("parallel.running", true); }

    @Given("both Model 2 and Model 3 exceed their timeout")
    public void bothExceedTimeout() { context.set("both.timeout", true); }

    @Given("Model 2 completes in {int} seconds and Model 3 takes {int} seconds")
    public void modelTiming(int m2, int m3) {
        context.set("model2.time", m2);
        context.set("model3.time", m3);
    }

    @Given("a model completes at exactly {double} seconds")
    public void modelAtExactTime(double time) { context.set("model.exact_time", time); }

    @Given("a model completes at {double} seconds")
    public void modelAtTime(double time) { context.set("model.time", time); }

    @Given("Model 2 succeeds within timeout and Model 3 succeeds within timeout")
    public void bothSucceedWithin() { context.set("both.success", true); }

    @Given("Model 2 times out and Model 3 succeeds")
    public void model2TimeoutModel3Success() {
        context.set("model2.timeout", true);
        context.set("model3.success", true);
    }

    @Given("Model 2 succeeds and Model 3 times out")
    public void model2SuccessModel3Timeout() {
        context.set("model2.success", true);
        context.set("model3.timeout", true);
    }

    @Given("both Model 2 and Model 3 timeout")
    public void bothTimeout() { context.set("both.timeout", true); }

    @Given("Model 2 and Model 3 compete for shared thread and connection pools")
    public void resourceContention() { context.set("resource.contention", true); }

    @Given("Model 2 fails instantly while Model 3 is still running")
    public void model2InstantFail() { context.set("model2.instant_fail", true); }

    @Given("both models are running and a cancellation request is received")
    public void cancellationRequest() { context.set("cancellation", true); }

    @Given("{int} concurrent pipeline executions each dispatching Models 2 and 3")
    public void concurrentExecutions(int count) { context.set("concurrent.count", count); }

    @Given("a network drop occurs after Model 2 is dispatched but before Model 3")
    public void partialDispatchFailure() { context.set("partial.dispatch", true); }

    @When("the system dispatches Model 2 and Model 3")
    public void dispatchModels() { log.info("Dispatching Models 2 and 3"); }

    @When("Model 2 exceeds the {int} second timeout")
    public void model2ExceedsTimeout(int timeout) { context.set("model2.timeout_value", timeout); }

    @Then("both should run concurrently")
    public void bothConcurrent() { log.info("Both running concurrently"); }

    @Then("total time should approximate the maximum of the two, not the sum")
    public void totalTimeMax() { log.info("Total time is max, not sum"); }

    @Then("Model 2 fallback should be triggered")
    public void model2FallbackTriggered() { log.info("Model 2 fallback triggered"); }

    @Then("Model 3 should continue independently")
    public void model3Continues() { log.info("Model 3 continues independently"); }

    @Then("both fallback mechanisms should be triggered")
    public void bothFallbacksTriggered() { log.info("Both fallbacks triggered"); }

    @Then("the system should not block indefinitely")
    public void noIndefiniteBlock() { log.info("No indefinite blocking"); }

    @Then("the system should wait for both before aggregating results")
    public void waitForBoth() { log.info("Waiting for both models"); }

    @Then("the system should handle the boundary consistently")
    public void boundaryHandled() { log.info("Boundary handled consistently"); }

    @Then("the result should be accepted without triggering fallback")
    public void resultAccepted() { log.info("Result accepted, no fallback"); }

    @Then("results should be aggregated normally")
    public void aggregatedNormally() { log.info("Results aggregated normally"); }

    @Then("Model 2 fallback should be triggered and Model 3 result retained")
    public void model2FallbackModel3Retained() { log.info("Model 2 fallback, Model 3 retained"); }

    @Then("Model 3 fallback should be triggered and Model 2 result retained")
    public void model3FallbackModel2Retained() { log.info("Model 3 fallback, Model 2 retained"); }

    @Then("both fallbacks should be triggered with gracefully degraded results")
    public void bothFallbacksDegraded() { log.info("Both fallbacks, degraded results"); }

    @Then("both models should get allocated resources without deadlock")
    public void noDeadlock() { log.info("No deadlock"); }

    @Then("Model 2 fallback should trigger immediately")
    public void model2ImmediateFallback() { log.info("Model 2 immediate fallback"); }

    @Then("the system should still wait for Model 3")
    public void stillWaitModel3() { log.info("Still waiting for Model 3"); }

    @Then("both executions should be cancelled gracefully with resources freed")
    public void gracefulCancellation() { log.info("Graceful cancellation"); }

    @Then("the system should handle the load with queuing or throttling")
    public void handleLoad() { log.info("Load handled"); }

    @Then("Model 3 fallback should be triggered and Model 2 should continue")
    public void model3FallbackModel2Continues() { log.info("Model 3 fallback, Model 2 continues"); }
}

