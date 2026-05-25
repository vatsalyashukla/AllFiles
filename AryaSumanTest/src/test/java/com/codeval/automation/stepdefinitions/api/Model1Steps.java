package com.codeval.automation.stepdefinitions.api;

import com.codeval.automation.api.clients.Model1Client;
import com.codeval.automation.stepdefinitions.common.CommonSteps;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.testng.Assert.*;

public class Model1Steps {

    private static final Logger log = LoggerFactory.getLogger(Model1Steps.class);
    private final Model1Client model1Client = new Model1Client();

    private String topic, subTopic, difficulty;
    private int testCaseCount;

    @Given("I have valid attributes: topic {string}, sub-topic {string}, difficulty {string}, test case count {int}")
    public void iHaveValidAttributes(String topic, String subTopic, String difficulty, int testCaseCount) {
        this.topic = topic;
        this.subTopic = subTopic;
        this.difficulty = difficulty;
        this.testCaseCount = testCaseCount;
        log.info("Set attributes: topic={}, sub-topic={}, difficulty={}, count={}",
                topic, subTopic, difficulty, testCaseCount);
    }

    @When("I submit the generation request")
    public void iSubmitTheGenerationRequest() {
        log.info("Submitting generation request to Model 1");
        Response response = model1Client.generateQuestion(topic, subTopic, difficulty, testCaseCount);
        CommonSteps.setResponse(response);
    }

    @Then("the response should contain {string}")
    public void theResponseShouldContainField(String fieldName) {
        Response response = CommonSteps.getResponse();
        assertNotNull(response.jsonPath().get(fieldName),
                "Expected field '" + fieldName + "' in response");
    }

    @Then("the difficulty in the response should be {string}")
    public void theDifficultyInResponseShouldBe(String expectedDifficulty) {
        Response response = CommonSteps.getResponse();
        assertEquals(response.jsonPath().getString("difficulty"), expectedDifficulty,
                "Difficulty mismatch in response");
    }
}

