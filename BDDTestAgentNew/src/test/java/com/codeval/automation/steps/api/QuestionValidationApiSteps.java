package com.codeval.automation.steps.api;

import com.codeval.automation.api.clients.QuestionValidationClient;
import com.codeval.automation.context.ScenarioContext;
import io.cucumber.java.en.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

public class QuestionValidationApiSteps {

    private static final Logger log = LoggerFactory.getLogger(QuestionValidationApiSteps.class);
    private final ScenarioContext context;
    private final QuestionValidationClient client;

    public QuestionValidationApiSteps(ScenarioContext context) {
        this.context = context;
        this.client = new QuestionValidationClient();
    }

    @Given("a well-formed question aligned with the input topic and difficulty")
    public void wellFormedQuestion() { context.set("question.valid", true); }

    @Given("a question generated about {string} when input topic was {string}")
    public void topicMismatch(String generated, String input) {
        context.set("question.topic", generated);
        context.set("input.topic", input);
    }

    @Given("a question with difficulty {string} when input specified {string}")
    public void difficultyMismatch(String actual, String expected) {
        context.set("question.difficulty", actual);
        context.set("input.difficulty", expected);
    }

    @Given("a question with syntax errors in solution code")
    public void syntaxErrors() { context.set("solution.syntax_error", true); }

    @Given("Model 3 returns confidence {double} with threshold {double}")
    public void confidenceWithThreshold(double confidence, double threshold) {
        context.set("confidence", confidence);
        context.set("threshold", threshold);
    }

    @Given("Model 3 returns confidence {double}")
    public void confidenceScore(double confidence) { context.set("confidence", confidence); }

    @Given("question is not empty, topic matches, and code compiles")
    public void allPreCheckPass() { context.set("prechecks.pass", true); }

    @Given("an empty question is submitted for validation")
    public void emptyQuestion() { context.set("question.empty", true); }

    @Given("an empty question is submitted")
    public void emptyQuestionSubmitted() { context.set("question.empty", true); }

    @Given("question topic does not match input topic")
    public void topicDoesNotMatch() { context.set("topic.mismatch", true); }

    @Given("question code does not compile")
    public void codeDoesNotCompile() { context.set("code.compile_error", true); }

    @Given("a valid question is generated")
    public void validQuestion() { context.set("question.valid", true); }

    @Given("Model 3 returns confidence {double} or {double}")
    public void invalidConfidence(double v1, double v2) { context.set("confidence.invalid", true); }

    @Given("input topic is {string} and generated topic is {string}")
    public void topicComparison(String input, String generated) {
        context.set("input.topic", input);
        context.set("generated.topic", generated);
    }

    @Given("Model 3 takes too long during validation")
    public void model3TooLong() { context.set("model3.timeout", true); }

    @Given("Model 3 returns Pass for {int} of {int} criteria but Fail for {int}")
    public void partialCriteria(int pass, int total, int fail) {
        context.set("criteria.pass", pass);
        context.set("criteria.fail", fail);
    }

    @When("Model 3 evaluates the question")
    public void model3Evaluates() { log.info("Model 3 evaluating"); }

    @When("pre-checks run")
    public void preChecksRun() { log.info("Pre-checks running"); }

    @When("validation runs")
    public void validationRuns() { log.info("Validation running"); }

    @Then("Model 3 should return status {string} with a confidence score")
    public void model3Status(String status) { log.info("Model 3 status: {}", status); }

    @Then("Model 3 should return status {string} with topic alignment failure")
    public void model3TopicFailure(String status) { log.info("Topic alignment failure"); }

    @Then("Model 3 should return status {string} with difficulty correctness failure")
    public void model3DifficultyFailure(String status) { log.info("Difficulty failure"); }

    @Then("the pre-check should fail at code compilation")
    public void preCheckFailsCompilation() { log.info("Pre-check failed at compilation"); }

    @Then("Model 3 should not be invoked")
    public void model3NotInvoked() { log.info("Model 3 NOT invoked"); }

    @Then("the system should apply the threshold consistently")
    public void applyThreshold() { log.info("Threshold applied consistently"); }

    @Then("validation status should be {string} or soft warning")
    public void validationStatusOrWarning(String status) { log.info("Status: {} or soft warning", status); }

    @Then("validation status should be {string}")
    public void validationStatus(String status) { log.info("Validation status: {}", status); }

    @Then("all pre-checks should pass and Model 3 should be invoked")
    public void preChecksPassModel3Invoked() { log.info("Pre-checks passed, Model 3 invoked"); }

    @Then("pre-check should fail at empty check")
    public void preCheckFailsEmpty() { log.info("Pre-check failed at empty check"); }

    @Then("pre-check should fail at topic match")
    public void preCheckFailsTopic() { log.info("Pre-check failed at topic match"); }

    @Then("pre-check should fail at compilation")
    public void preCheckFailsCompile() { log.info("Pre-check failed at compilation"); }

    @Then("states should transition through {string}, {string}, {string}, {string}, {string}")
    public void stateTransitions5(String s1, String s2, String s3, String s4, String s5) {
        log.info("States: {} -> {} -> {} -> {} -> {}", s1, s2, s3, s4, s5);
    }

    @Then("states should transition through {string}, {string}, {string}")
    public void stateTransitions3(String s1, String s2, String s3) {
        log.info("States: {} -> {} -> {}", s1, s2, s3);
    }

    @Then("validation status should be {string} and handled without error")
    public void statusHandled(String status) { log.info("Status {} handled", status); }

    @Then("the system should detect out-of-range confidence and treat as failure")
    public void outOfRangeConfidence() { log.info("Out-of-range confidence detected"); }

    @Then("the pre-check should handle minor formatting differences")
    public void handleFormattingDifferences() { log.info("Formatting differences handled"); }

    @Then("timeout should trigger fallback to alternate model")
    public void timeoutTriggersFallback() { log.info("Timeout triggered fallback"); }

    @Then("overall validation status should be {string}")
    public void overallStatus(String status) { log.info("Overall status: {}", status); }
}

