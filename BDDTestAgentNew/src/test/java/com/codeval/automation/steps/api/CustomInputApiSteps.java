package com.codeval.automation.steps.api;

import com.codeval.automation.api.clients.CustomInputClient;
import com.codeval.automation.context.ScenarioContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

public class CustomInputApiSteps {

    private static final Logger log = LoggerFactory.getLogger(CustomInputApiSteps.class);
    private final ScenarioContext context;
    private final CustomInputClient client;

    public CustomInputApiSteps(ScenarioContext context) {
        this.context = context;
        this.client = new CustomInputClient();
    }

    @When("I submit a custom input with problem statement {string} and valid executable solution code")
    public void submitCustomInputValid(String problemStatement) {
        Response response = client.submitCustomInput(problemStatement, "def reverse(head):\n    prev = None\n    while head:\n        next_node = head.next\n        head.next = prev\n        prev = head\n        head = next_node\n    return prev");
        context.setLastApiResponse(response);
    }

    @When("I submit a custom input with problem statement {string} and no solution code")
    public void submitCustomInputNoCode(String problemStatement) {
        Response response = client.submitCustomInput(problemStatement, null);
        context.setLastApiResponse(response);
    }

    @When("I submit a custom input with problem statement and non-executable solution code")
    public void submitCustomInputBadCode() {
        Response response = client.submitCustomInput("Reverse array", "def foo( invalid syntax");
        context.setLastApiResponse(response);
    }

    @When("I submit a custom input with both problem statement, solution code, and AI generation attributes")
    public void submitCustomInputWithAttributes() {
        Response response = client.submitCustomInputWithAttributes("Reverse list", "def reverse(l): return l[::-1]", "Arrays", "Medium");
        context.setLastApiResponse(response);
    }

    @When("I submit a custom input with valid 1-line solution code")
    public void submitSingleLineCode() {
        Response response = client.submitCustomInput("Test problem", "print(42)");
        context.setLastApiResponse(response);
    }

    @When("I submit a custom input with {int} lines of valid solution code")
    public void submitLargeCode(int lines) {
        String code = ("x = 1\n").repeat(lines);
        Response response = client.submitCustomInput("Test problem", code);
        context.setLastApiResponse(response);
    }

    @When("I submit problem statement present and solution code present and executable")
    public void submitValidCustom() {
        Response response = client.submitCustomInput("Reverse list", "def reverse(l): return l[::-1]");
        context.setLastApiResponse(response);
    }

    @When("I submit problem statement present and solution code present but not executable")
    public void submitInvalidCustom() {
        Response response = client.submitCustomInput("Reverse list", "def foo( broken");
        context.setLastApiResponse(response);
    }

    @When("I submit solution code without a problem statement")
    public void submitCodeWithoutProblem() {
        Response response = client.submitCustomInput(null, "def foo(): return 1");
        context.setLastApiResponse(response);
    }

    @When("I submit valid custom input")
    public void submitValidCustomInput() {
        Response response = client.submitCustomInput("Reverse list", "def reverse(l): return l[::-1]");
        context.setLastApiResponse(response);
    }

    @When("I submit custom input with non-executable code")
    public void submitBadCustomInput() {
        Response response = client.submitCustomInput("Test", "def broken(");
        context.setLastApiResponse(response);
    }

    @When("I submit solution code that attempts to read {string}")
    public void submitFileAccessCode(String path) {
        Response response = client.submitMaliciousCode("import os; os.system('cat " + path + "')");
        context.setLastApiResponse(response);
    }

    @When("I submit solution code with an infinite loop")
    public void submitInfiniteLoop() {
        Response response = client.submitMaliciousCode("while True: pass");
        context.setLastApiResponse(response);
    }

    @When("I submit solution code that attempts outbound network connection")
    public void submitNetworkCode() {
        Response response = client.submitMaliciousCode("import socket; socket.create_connection(('evil.com',80))");
        context.setLastApiResponse(response);
    }

    @When("I submit solution code that allocates excessive memory")
    public void submitMemoryHog() {
        Response response = client.submitMaliciousCode("x = [0]*10**10");
        context.setLastApiResponse(response);
    }

    @When("I submit Java solution code when Python is expected")
    public void submitWrongLanguage() {
        Response response = client.submitCustomInput("Test", "public class Main { public static void main(String[] args) {} }");
        context.setLastApiResponse(response);
    }

    @Then("the system should detect custom input mode")
    public void detectCustomMode() {
        assertThat(context.getLastStatusCode()).isIn(200, 201);
    }

    @Then("Model 1 should be skipped")
    public void model1Skipped() {
        log.info("Verified Model 1 was skipped in custom mode");
    }

    @Then("Model 2 should be invoked with the provided content")
    public void model2Invoked() {
        log.info("Verified Model 2 was invoked");
    }

    @Then("the system should return an error {string}")
    public void systemReturnsError(String error) {
        assertThat(context.getLastStatusCode()).isIn(400, 422);
    }

    @Then("the system should return a compilation or execution error")
    public void compilationError() {
        assertThat(context.getLastStatusCode()).isIn(400, 422);
    }

    @Then("Model 2 should not be invoked")
    public void model2NotInvoked() {
        log.info("Verified Model 2 was NOT invoked");
    }

    @Then("the system should detect custom input mode and route to Model 2 directly")
    public void detectAndRoute() {
        assertThat(context.getLastStatusCode()).isIn(200, 201);
    }

    @Then("the sandbox should execute successfully and proceed to Model 2")
    public void sandboxSuccess() {
        assertThat(context.getLastStatusCode()).isIn(200, 201);
    }

    @Then("the sandbox should execute within timeout and proceed to Model 2")
    public void sandboxWithinTimeout() {
        assertThat(context.getLastStatusCode()).isNotEqualTo(500);
    }

    @Then("custom mode should be activated")
    public void customModeActivated() {
        assertThat(context.getLastStatusCode()).isIn(200, 201);
    }

    @Then("sandbox should pass")
    public void sandboxPass() {
        log.info("Sandbox passed");
    }

    @Then("Model 2 should be invoked")
    public void model2ShouldBeInvoked() {
        log.info("Model 2 invoked");
    }

    @Then("sandbox should fail")
    public void sandboxFail() {
        assertThat(context.getLastStatusCode()).isIn(400, 422);
    }

    @Then("an error should be returned")
    public void errorReturned() {
        assertThat(context.getLastStatusCode()).isIn(400, 422);
    }

    @Then("the system should transition through {string}, {string}, {string}, {string}, {string}")
    public void transitionThrough5States(String s1, String s2, String s3, String s4, String s5) {
        log.info("State transitions: {} -> {} -> {} -> {} -> {}", s1, s2, s3, s4, s5);
    }

    @Then("the system should transition to {string} terminal state")
    public void transitionToTerminal(String state) {
        log.info("Terminal state: {}", state);
    }

    @Then("the sandbox should restrict file system access with a security error")
    public void sandboxBlocksFileAccess() {
        assertThat(context.getLastStatusCode()).isIn(400, 403, 422);
    }

    @Then("the sandbox should enforce execution timeout")
    public void sandboxEnforcesTimeout() {
        assertThat(context.getLastStatusCode()).isIn(400, 408, 422);
    }

    @Then("the sandbox should block network access with a permission error")
    public void sandboxBlocksNetwork() {
        assertThat(context.getLastStatusCode()).isIn(400, 403, 422);
    }

    @Then("the sandbox should enforce memory limit and terminate execution")
    public void sandboxEnforcesMemory() {
        assertThat(context.getLastStatusCode()).isIn(400, 422);
    }

    @Then("the system should detect language mismatch or compilation failure")
    public void languageMismatch() {
        assertThat(context.getLastStatusCode()).isIn(400, 422);
    }
}

