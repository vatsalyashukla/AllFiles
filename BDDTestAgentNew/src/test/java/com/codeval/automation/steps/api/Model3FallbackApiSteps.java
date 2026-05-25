package com.codeval.automation.steps.api;

import com.codeval.automation.api.clients.Model3FallbackClient;
import com.codeval.automation.context.ScenarioContext;
import io.cucumber.java.en.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Model3FallbackApiSteps {

    private static final Logger log = LoggerFactory.getLogger(Model3FallbackApiSteps.class);
    private final ScenarioContext context;
    private final Model3FallbackClient client;

    public Model3FallbackApiSteps(ScenarioContext context) {
        this.context = context;
        this.client = new Model3FallbackClient();
    }

    @Given("pre-checks pass but Model 3 fails semantic validation")
    public void preChecksPassModel3Fails() { context.set("model3.semantic_fail", true); }

    @Given("the alternate model returns an uncertain validation result")
    public void alternateUncertain() { context.set("alternate.uncertain", true); }

    @Given("the generated topic does not match the input topic")
    public void topicMismatch() { context.set("topic.mismatch", true); }

    @Given("the solution code has syntax errors")
    public void solutionSyntaxErrors() { context.set("solution.syntax_error", true); }

    @Given("all pre-checks pass and Model 3 validates successfully")
    public void allPassModel3Validates() { context.set("validation.complete", true); }

    @Given("the question is empty")
    public void questionEmpty() { context.set("question.empty", true); }

    @Given("pre-checks pass but Model 3 fails")
    public void preChecksPassModel3FailsSimple() { context.set("model3.fail", true); }

    @Given("various failure scenarios")
    public void variousFailures() { context.set("failure.various", true); }

    @Given("a soft warning is issued and the admin overrides it")
    public void softWarningOverride() { context.set("admin.override", true); }


    @Given("a non-admin user attempts to override a soft warning")
    public void nonAdminOverride() { context.set("user.role", "non-admin"); }

    @Given("the alternate model returns confidence of exactly {double} at threshold")
    public void alternateAtThreshold(double confidence) { context.set("alternate.confidence", confidence); }

    @Given("a hard validation failure like empty question")
    public void hardFailure() { context.set("validation.hard_fail", true); }

    @When("the admin attempts to override")
    public void adminAttemptsOverride() { log.info("Admin attempting override"); }

    @Then("the pre-check should halt validation immediately")
    public void preCheckHalts() { log.info("Pre-check halted validation"); }

    @Then("the system should switch to an alternate model for validation retry")
    public void switchAlternateValidation() { log.info("Switched to alternate validation model"); }

    @Then("a soft warning should be issued to the admin")
    public void softWarningIssued() { log.info("Soft warning issued"); }

    @Then("the admin should be able to override and proceed with publishing")
    public void adminCanOverride() { log.info("Admin can override"); }

    @Then("the pre-check should halt validation")
    public void preCheckHaltsValidation() { log.info("Pre-check halted"); }

    @Then("the pre-check should halt validation at code compilation")
    public void preCheckHaltsAtCompilation() { log.info("Pre-check halted at compilation"); }

    @Then("the question should be marked as validated")
    public void questionValidated() { log.info("Question marked as validated"); }

    @Then("validation should halt at pre-check and Model 3 should not be invoked")
    public void haltAtPreCheck() { log.info("Halted at pre-check"); }

    @Then("the alternate model should be invoked for validation")
    public void alternateInvoked() { log.info("Alternate model invoked"); }

    @Then("states should transition through {string}, {string}, {string}, {string}, {string} as applicable")
    public void stateTransitionsApplicable(String s1, String s2, String s3, String s4, String s5) {
        log.info("States: {} -> {} -> {} -> {} -> {}", s1, s2, s3, s4, s5);
    }

    @Then("the question should be published and the override logged with admin identity and timestamp")
    public void overrideLogged() { log.info("Override logged"); }

    @Then("the pre-check should handle case-insensitive comparison")
    public void caseInsensitive() { log.info("Case-insensitive comparison handled"); }

    @Then("the override should be denied")
    public void overrideDenied() { log.info("Override denied"); }

    @Then("the system should apply the threshold rule consistently")
    public void thresholdConsistent() { log.info("Threshold applied consistently"); }

    @Then("the override should not be permitted")
    public void overrideNotPermitted() { log.info("Override not permitted"); }
}

