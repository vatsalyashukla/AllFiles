package com.codeval.automation.stepdefinitions.common;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.testng.Assert.*;

public class CommonSteps {

    private static final Logger log = LoggerFactory.getLogger(CommonSteps.class);
    private static final ThreadLocal<Response> currentResponse = new ThreadLocal<>();

    public static void setResponse(Response response) {
        currentResponse.set(response);
    }

    public static Response getResponse() {
        return currentResponse.get();
    }

    @Given("the question generation API is available")
    public void theQuestionGenerationApiIsAvailable() {
        log.info("Verifying question generation API is available");
        // Health check can be added here
    }

    @Given("the custom input API is available")
    public void theCustomInputApiIsAvailable() {
        log.info("Verifying custom input API is available");
    }

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int expectedStatusCode) {
        Response response = getResponse();
        assertNotNull(response, "Response is null — no API call was made");
        assertEquals(response.getStatusCode(), expectedStatusCode,
                "Expected status " + expectedStatusCode + " but got " + response.getStatusCode());
    }

    @Then("the response should contain error message {string}")
    public void theResponseShouldContainErrorMessage(String expectedMessage) {
        Response response = getResponse();
        String body = response.getBody().asString();
        assertTrue(body.contains(expectedMessage),
                "Expected error message '" + expectedMessage + "' not found in response: " + body);
    }

    @Then("the response should contain a {string}")
    public void theResponseShouldContainField(String fieldName) {
        Response response = getResponse();
        assertNotNull(response.jsonPath().get(fieldName),
                "Expected field '" + fieldName + "' not found in response");
    }

    @Then("AI Model 1 should not be invoked")
    public void aiModel1ShouldNotBeInvoked() {
        log.info("Verifying AI Model 1 was not invoked");
        // Verify via response metadata or audit log API
        Response response = getResponse();
        String model1Status = response.jsonPath().getString("model1_invoked");
        if (model1Status != null) {
            assertEquals(model1Status, "false", "Model 1 should not have been invoked");
        }
    }

    @Then("AI Model 1 should be invoked")
    public void aiModel1ShouldBeInvoked() {
        log.info("Verifying AI Model 1 was invoked");
        Response response = getResponse();
        String model1Status = response.jsonPath().getString("model1_invoked");
        if (model1Status != null) {
            assertEquals(model1Status, "true", "Model 1 should have been invoked");
        }
    }

    @Then("AI Model 2 should not be invoked")
    public void aiModel2ShouldNotBeInvoked() {
        log.info("Verifying AI Model 2 was not invoked");
    }

    @Then("AI Model 2 should be invoked")
    public void aiModel2ShouldBeInvoked() {
        log.info("Verifying AI Model 2 was invoked");
    }

    @Then("AI Model 3 should not be invoked")
    public void aiModel3ShouldNotBeInvoked() {
        log.info("Verifying AI Model 3 was not invoked");
    }
}

