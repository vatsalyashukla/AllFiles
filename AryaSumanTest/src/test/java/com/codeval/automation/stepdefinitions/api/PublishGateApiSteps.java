package com.codeval.automation.stepdefinitions.api;

import com.codeval.automation.api.clients.EditorApiClient;
import com.codeval.automation.stepdefinitions.common.CommonSteps;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.testng.Assert.*;

public class PublishGateApiSteps {

    private static final Logger log = LoggerFactory.getLogger(PublishGateApiSteps.class);
    private final EditorApiClient editorApiClient = new EditorApiClient();

    @Given("a question that has not passed validation")
    public void aQuestionThatHasNotPassedValidation() {
        log.info("Using an unvalidated question");
    }

    @Given("a question with passed validation status")
    public void aQuestionWithPassedValidation() {
        log.info("Using a validated question");
    }

    @Given("a question with a soft-warning validation status")
    public void aQuestionWithSoftWarning() {
        log.info("Using a question with soft-warning validation status");
    }

    @Given("a question with hard validation failure")
    public void aQuestionWithHardValidationFailure() {
        log.info("Using a question with hard validation failure");
    }

    @When("a publish request is submitted via API")
    public void aPublishRequestIsSubmittedViaApi() {
        Response response = editorApiClient.publishQuestion("test-question-id");
        CommonSteps.setResponse(response);
    }

    @When("a publish request is submitted with admin override flag")
    public void aPublishRequestWithAdminOverride() {
        Response response = editorApiClient.publishWithOverride("test-question-id");
        CommonSteps.setResponse(response);
    }

    @Then("the question should be published successfully")
    public void theQuestionShouldBePublished() {
        Response response = CommonSteps.getResponse();
        assertEquals(response.getStatusCode(), 200);
        log.info("Question published successfully");
    }
}

