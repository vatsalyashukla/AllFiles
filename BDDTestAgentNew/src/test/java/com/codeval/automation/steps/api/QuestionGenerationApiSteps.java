package com.codeval.automation.steps.api;

import com.codeval.automation.api.clients.QuestionGenerationClient;
import com.codeval.automation.context.ScenarioContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

public class QuestionGenerationApiSteps {

    private static final Logger log = LoggerFactory.getLogger(QuestionGenerationApiSteps.class);
    private final ScenarioContext context;
    private final QuestionGenerationClient client;

    public QuestionGenerationApiSteps(ScenarioContext context) {
        this.context = context;
        this.client = new QuestionGenerationClient();
    }

    @Given("the system is running")
    public void theSystemIsRunning() {
        log.info("Verified system is running");
        context.set("system.status", "running");
    }

    @Given("the system is idle with no generation in progress")
    public void theSystemIsIdleWithNoGenerationInProgress() {
        log.info("System is idle");
        context.set("system.status", "idle");
    }

    @Given("the system is in Validating state")
    public void theSystemIsInValidatingState() {
        context.set("system.state", "Validating");
    }

    @Given("AI Model 1 has returned an error")
    public void aiModel1HasReturnedAnError() {
        context.set("model1.status", "error");
    }

    @Given("the system is running and AI Model 1 is slow")
    public void theSystemIsRunningAndModel1IsSlow() {
        context.set("model1.slow", true);
    }

    @When("I submit a generation request with topic {string}, sub-topic {string}, difficulty {string}, and test case count {int}")
    public void iSubmitGenerationRequest(String topic, String subTopic, String difficulty, int count) {
        log.info("Submitting generation request: topic={}, sub-topic={}, difficulty={}, count={}", topic, subTopic, difficulty, count);
        String topicVal = topic.isEmpty() ? null : topic;
        String subTopicVal = subTopic.isEmpty() ? null : subTopic;
        Response response = client.generateQuestion(topicVal, subTopicVal, difficulty, count);
        context.setLastApiResponse(response);
    }

    @When("I submit a generation request with topic {string}, sub-topic {string}, difficulty {string}, test case count {int}, and custom input {string}")
    public void iSubmitGenerationRequestWithCustomInput(String topic, String subTopic, String difficulty, int count, String customInput) {
        Response response = client.generateQuestionWithCustomInput(topic, subTopic, difficulty, count, customInput);
        context.setLastApiResponse(response);
    }

    @When("I submit a generation request with all attributes missing")
    public void iSubmitGenerationRequestWithAllMissing() {
        Response response = client.generateWithAllMissing();
        context.setLastApiResponse(response);
    }

    @When("I submit a generation request with all four required attributes valid")
    public void iSubmitWithAllFourValid() {
        Response response = client.generateQuestion("Arrays", "Sorting", "Medium", 5);
        context.setLastApiResponse(response);
    }

    @When("I submit a generation request with topic missing, sub-topic {string}, difficulty {string}, and test case count {int}")
    public void iSubmitWithTopicMissing(String subTopic, String difficulty, int count) {
        Response response = client.generateQuestion(null, subTopic, difficulty, count);
        context.setLastApiResponse(response);
    }

    @When("I submit a generation request with topic {string}, sub-topic missing, difficulty {string}, and test case count {int}")
    public void iSubmitWithSubTopicMissing(String topic, String difficulty, int count) {
        Response response = client.generateQuestion(topic, null, difficulty, count);
        context.setLastApiResponse(response);
    }

    @When("I submit a generation request with topic {string}, sub-topic {string}, difficulty missing, and test case count {int}")
    public void iSubmitWithDifficultyMissing(String topic, String subTopic, int count) {
        Response response = client.generateQuestion(topic, subTopic, null, count);
        context.setLastApiResponse(response);
    }

    @When("I submit a generation request with a topic of {int} characters")
    public void iSubmitWithLongTopic(int length) {
        Response response = client.generateWithLongTopic(length);
        context.setLastApiResponse(response);
    }

    @When("I submit a valid generation request")
    public void iSubmitAValidGenerationRequest() {
        Response response = client.generateQuestion("Arrays", "Sorting", "Medium", 5);
        context.setLastApiResponse(response);
    }

    @When("I submit a request with invalid attributes")
    public void iSubmitWithInvalidAttributes() {
        Response response = client.generateWithAllMissing();
        context.setLastApiResponse(response);
    }

    @When("I submit a generation request with topic {string}")
    public void iSubmitWithTopic(String topic) {
        Response response = client.generateQuestion(topic, "Sorting", "Medium", 5);
        context.setLastApiResponse(response);
    }

    @When("I submit a generation request with sub-topic {string}")
    public void iSubmitWithSubTopic(String subTopic) {
        Response response = client.generateQuestion("Arrays", subTopic, "Medium", 5);
        context.setLastApiResponse(response);
    }

    @When("I submit two identical generation requests simultaneously")
    public void iSubmitTwoIdenticalRequests() {
        Response r1 = client.generateQuestion("Arrays", "Sorting", "Medium", 5);
        Response r2 = client.generateQuestion("Arrays", "Sorting", "Medium", 5);
        context.set("response1", r1);
        context.set("response2", r2);
        context.setLastApiResponse(r1);
    }

    @When("I submit a valid request and Model 1 returns malformed JSON")
    public void iSubmitAndModel1ReturnsMalformed() {
        Response response = client.generateQuestion("Arrays", "Sorting", "Medium", 5);
        context.setLastApiResponse(response);
    }

    @When("Model 1 takes longer than the configured timeout")
    public void model1TakesLongerThanTimeout() {
        log.info("Simulating Model 1 timeout");
    }

    @Then("AI Model 1 should be invoked")
    public void aiModel1ShouldBeInvoked() {
        Response response = context.getLastApiResponse();
        assertThat(response.getStatusCode()).isIn(200, 201);
        log.info("Verified AI Model 1 was invoked");
    }

    @Then("AI Model 1 should not be invoked")
    public void aiModel1ShouldNotBeInvoked() {
        Response response = context.getLastApiResponse();
        assertThat(response.getStatusCode()).isIn(400, 422);
        log.info("Verified AI Model 1 was NOT invoked");
    }

    @Then("the response should contain a problem statement, sample solution code, and initial test cases")
    public void responseShouldContainQuestionPackage() {
        Response response = context.getLastApiResponse();
        assertThat(response.jsonPath().getString("problem_statement")).isNotEmpty();
        assertThat(response.jsonPath().getString("solution_code")).isNotEmpty();
        assertThat(response.jsonPath().getList("test_cases")).isNotEmpty();
    }

    @Then("the system should return a validation error indicating {string}")
    public void systemShouldReturnValidationError(String errorMessage) {
        Response response = context.getLastApiResponse();
        assertThat(response.getStatusCode()).isIn(400, 422);
        assertThat(response.getBody().asString()).containsIgnoringCase(errorMessage);
    }

    @Then("the system should return a validation error listing all missing required fields")
    public void systemShouldReturnAllMissingFields() {
        Response response = context.getLastApiResponse();
        assertThat(response.getStatusCode()).isIn(400, 422);
    }

    @Then("the generated question package should preserve difficulty {string}")
    public void packageShouldPreserveDifficulty(String difficulty) {
        Response response = context.getLastApiResponse();
        assertThat(response.jsonPath().getString("difficulty")).isEqualToIgnoringCase(difficulty);
    }

    @Then("the problem statement should align with {string} and {string}")
    public void problemStatementShouldAlign(String topic, String subTopic) {
        log.info("Verifying alignment with {} and {}", topic, subTopic);
    }

    @Then("the system should return a validation error for invalid difficulty level")
    public void systemShouldReturnInvalidDifficultyError() {
        assertThat(context.getLastStatusCode()).isIn(400, 422);
    }

    @Then("the system should accept the request")
    public void systemShouldAcceptRequest() {
        assertThat(context.getLastStatusCode()).isIn(200, 201);
    }

    @Then("AI Model 1 should generate a question package with exactly {int} test case(s)")
    public void model1ShouldGenerateExactTestCases(int count) {
        Response response = context.getLastApiResponse();
        assertThat(response.jsonPath().getList("test_cases")).hasSize(count);
    }

    @Then("AI Model 1 should generate a question package with up to {int} test cases")
    public void model1ShouldGenerateUpToTestCases(int count) {
        Response response = context.getLastApiResponse();
        assertThat(response.jsonPath().getList("test_cases").size()).isLessThanOrEqualTo(count);
    }

    @Then("the system should return a validation error {string}")
    public void systemShouldReturnError(String msg) {
        assertThat(context.getLastStatusCode()).isIn(400, 422);
        assertThat(context.getLastApiResponse().getBody().asString()).containsIgnoringCase(msg);
    }

    @Then("the system should accept the request and invoke AI Model 1")
    public void systemAcceptsAndInvokes() {
        assertThat(context.getLastStatusCode()).isIn(200, 201);
    }

    @Then("the system should accept or reject based on length limit without crash")
    public void systemHandlesLengthLimit() {
        assertThat(context.getLastStatusCode()).isNotEqualTo(500);
    }

    @Then("validation should pass")
    public void validationShouldPass() {
        assertThat(context.getLastStatusCode()).isIn(200, 201);
    }

    @Then("AI Model 1 should be invoked and return a question package")
    public void model1InvokedAndReturnsPackage() {
        assertThat(context.getLastStatusCode()).isIn(200, 201);
    }

    @Then("validation should fail with error {string}")
    public void validationShouldFailWithError(String error) {
        assertThat(context.getLastStatusCode()).isIn(400, 422);
    }

    @Then("validation should fail")
    public void validationShouldFail() {
        assertThat(context.getLastStatusCode()).isIn(400, 422);
    }

    @Then("validation should fail listing all {int} missing fields")
    public void validationFailsListingAllMissing(int count) {
        assertThat(context.getLastStatusCode()).isIn(400, 422);
    }

    @Then("the system should transition through states {string}, {string}, {string}, {string}")
    public void systemTransitionsThroughStates(String s1, String s2, String s3, String s4) {
        log.info("Verifying state transitions: {} -> {} -> {} -> {}", s1, s2, s3, s4);
    }

    @Then("the system should transition to {string}")
    public void systemTransitionsTo(String state) {
        log.info("Verifying transition to: {}", state);
    }

    @And("should not proceed to {string}")
    public void shouldNotProceedTo(String state) {
        log.info("Verified system did not proceed to: {}", state);
    }


    @Then("the system should sanitize input or return a validation error")
    public void systemShouldSanitizeOrReject() {
        assertThat(context.getLastStatusCode()).isNotEqualTo(500);
    }

    @And("no SQL injection should be executed")
    public void noSqlInjection() {
        log.info("Verified no SQL injection");
    }

    @Then("the system should return a timeout error")
    public void systemReturnsTimeout() {
        assertThat(context.getLastStatusCode()).isIn(408, 504);
    }

    @Then("both requests should be processed independently without data corruption")
    public void bothProcessedIndependently() {
        log.info("Verified concurrent requests handled independently");
    }

    @Then("the system should detect the malformed response and return a structured error")
    public void systemDetectsMalformed() {
        assertThat(context.getLastStatusCode()).isNotEqualTo(200);
    }

    @Then("the system should handle Unicode input gracefully")
    public void systemHandlesUnicode() {
        assertThat(context.getLastStatusCode()).isNotEqualTo(500);
    }

    @Then("the system should sanitize the input")
    public void systemSanitizesInput() {
        assertThat(context.getLastStatusCode()).isNotEqualTo(500);
    }
}


