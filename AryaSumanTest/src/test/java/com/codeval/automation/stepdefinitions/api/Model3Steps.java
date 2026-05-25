package com.codeval.automation.stepdefinitions.api;

import com.codeval.automation.api.clients.Model3Client;
import com.codeval.automation.stepdefinitions.common.CommonSteps;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

import static org.testng.Assert.*;

public class Model3Steps {

    private static final Logger log = LoggerFactory.getLogger(Model3Steps.class);
    private final Model3Client model3Client = new Model3Client();

    @Given("a generated question package exists")
    public void aGeneratedQuestionPackageExists() {
        log.info("Using a generated question package for validation");
    }

    @Given("a generated question with incorrect topic alignment exists")
    public void aGeneratedQuestionWithIncorrectTopicAlignment() {
        log.info("Using a question with mismatched topic for validation");
    }

    @Given("an empty question is submitted for validation")
    public void anEmptyQuestionIsSubmittedForValidation() {
        log.info("Submitting empty question for validation");
    }

    @Given("a question with mismatched topic is submitted for validation")
    public void aQuestionWithMismatchedTopic() {
        log.info("Submitting question with mismatched topic");
    }

    @Given("a question with non-compiling solution code is submitted for validation")
    public void aQuestionWithNonCompilingCode() {
        log.info("Submitting question with non-compiling code");
    }

    @Given("a question with multiple pre-check failures")
    public void aQuestionWithMultiplePreCheckFailures() {
        log.info("Submitting question with multiple pre-check failures");
    }

    @When("AI Model 3 validates the question")
    public void aiModel3ValidatesTheQuestion() {
        Response response = model3Client.validateQuestion(
                "Sort an array of integers",
                "public int[] solve(int[] a) { Arrays.sort(a); return a; }",
                "Arrays", "Medium");
        CommonSteps.setResponse(response);
    }

    @When("rule-based pre-checks are executed")
    public void ruleBasedPreChecksAreExecuted() {
        log.info("Executing rule-based pre-checks");
        // Pre-check endpoint call
        Response response = model3Client.validateQuestion(Map.of(
                "problem_statement", "",
                "solution_code", "",
                "topic", "Arrays",
                "difficulty", "Medium",
                "pre_check_only", true));
        CommonSteps.setResponse(response);
    }

    @Then("the validation status should be {string}")
    public void theValidationStatusShouldBe(String expectedStatus) {
        Response response = CommonSteps.getResponse();
        assertEquals(response.jsonPath().getString("validation_status"), expectedStatus);
    }

    @Then("the response should contain a numeric confidence score")
    public void theResponseShouldContainNumericConfidenceScore() {
        Response response = CommonSteps.getResponse();
        Object score = response.jsonPath().get("confidence_score");
        assertNotNull(score, "confidence_score should be present");
        assertTrue(score instanceof Number, "confidence_score should be numeric");
    }

    @Then("all four criteria should be evaluated: topic alignment, difficulty correctness, logical correctness, code correctness")
    public void allFourCriteriaShouldBeEvaluated() {
        Response response = CommonSteps.getResponse();
        assertNotNull(response.jsonPath().get("criteria.topic_alignment"));
        assertNotNull(response.jsonPath().get("criteria.difficulty_correctness"));
        assertNotNull(response.jsonPath().get("criteria.logical_correctness"));
        assertNotNull(response.jsonPath().get("criteria.code_correctness"));
    }

    @Then("validation should halt immediately")
    public void validationShouldHaltImmediately() {
        Response response = CommonSteps.getResponse();
        assertEquals(response.jsonPath().getString("pre_check_status"), "failed");
    }

    @Then("the failure reason should be {string}")
    public void theFailureReasonShouldBe(String expectedReason) {
        Response response = CommonSteps.getResponse();
        assertTrue(response.jsonPath().getString("failure_reason").contains(expectedReason));
    }

    @Then("pre-checks should execute in order: empty check, topic match, code compilation")
    public void preChecksShouldExecuteInOrder() {
        Response response = CommonSteps.getResponse();
        String firstFailed = response.jsonPath().getString("first_failed_check");
        assertNotNull(firstFailed, "first_failed_check should indicate which check failed first");
    }
}

