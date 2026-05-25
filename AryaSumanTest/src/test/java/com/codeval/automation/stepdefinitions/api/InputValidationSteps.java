package com.codeval.automation.stepdefinitions.api;

import com.codeval.automation.api.builders.PayloadBuilder;
import com.codeval.automation.api.clients.ValidationClient;
import com.codeval.automation.stepdefinitions.common.CommonSteps;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InputValidationSteps {

    private static final Logger log = LoggerFactory.getLogger(InputValidationSteps.class);
    private final ValidationClient validationClient = new ValidationClient();

    @When("I submit a generation request without a {string}")
    public void iSubmitGenerationRequestWithoutField(String missingField) {
        log.info("Submitting generation request without field: {}", missingField);
        Response response = validationClient.submitGenerationRequestWithout(
                missingField, "Arrays", "Sorting", "Medium", 5);
        CommonSteps.setResponse(response);
    }

    @When("I submit a valid generation request with all required attributes")
    public void iSubmitValidGenerationRequestWithAllAttributes() {
        log.info("Submitting valid generation request with all required attributes");
        var payload = PayloadBuilder.create()
                .topic("Arrays").subTopic("Sorting")
                .difficulty("Medium").testCaseCount(5).build();
        Response response = validationClient.validateInputAttributes(payload);
        CommonSteps.setResponse(response);
    }

    @When("I submit custom input with non-executable solution code")
    public void iSubmitCustomInputWithNonExecutableCode() {
        log.info("Submitting custom input with non-executable solution code");
        Response response = validationClient.validateCustomCode("invalid code {{{{");
        CommonSteps.setResponse(response);
    }

    @When("I submit custom input with valid executable solution code")
    public void iSubmitCustomInputWithValidCode() {
        log.info("Submitting custom input with valid executable solution code");
        Response response = validationClient.validateCustomCode(
                "public class Solution { public int solve(int[] arr) { return arr.length; } }");
        CommonSteps.setResponse(response);
    }
}

