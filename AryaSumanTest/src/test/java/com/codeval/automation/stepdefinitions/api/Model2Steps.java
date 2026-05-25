package com.codeval.automation.stepdefinitions.api;

import com.codeval.automation.api.clients.Model2Client;
import com.codeval.automation.stepdefinitions.common.CommonSteps;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.*;

public class Model2Steps {

    private static final Logger log = LoggerFactory.getLogger(Model2Steps.class);
    private final Model2Client model2Client = new Model2Client();

    @Given("a valid problem statement and solution code exist")
    public void aValidProblemStatementAndSolutionCodeExist() {
        log.info("Using valid problem statement and solution code for Model 2");
    }

    @When("AI Model 2 is invoked for test case generation")
    public void aiModel2IsInvokedForTestCaseGeneration() {
        Response response = model2Client.generateTestCases(
                "Given an array of integers, return the sorted array.",
                "public int[] solve(int[] arr) { Arrays.sort(arr); return arr; }");
        CommonSteps.setResponse(response);
    }

    @When("AI Model 2 generates test cases")
    public void aiModel2GeneratesTestCases() {
        aiModel2IsInvokedForTestCaseGeneration();
    }

    @When("AI Model 2 generates test cases including some invalid ones")
    public void aiModel2GeneratesTestCasesIncludingInvalid() {
        Response response = model2Client.generateTestCases(Map.of(
                "problem_statement", "Given an array, return sorted array.",
                "solution_code", "public int[] solve(int[] arr) { Arrays.sort(arr); return arr; }",
                "include_invalid", true));
        CommonSteps.setResponse(response);
    }

    @Then("the response should contain at least {int} visible sample test case")
    public void responseShouldContainVisibleTestCases(int minCount) {
        Response response = CommonSteps.getResponse();
        List<?> visible = response.jsonPath().getList("visible_test_cases");
        assertNotNull(visible, "visible_test_cases field missing");
        assertTrue(visible.size() >= minCount,
                "Expected at least " + minCount + " visible test cases but got " + visible.size());
    }

    @Then("the response should contain at least {int} hidden edge test case")
    public void responseShouldContainHiddenTestCases(int minCount) {
        Response response = CommonSteps.getResponse();
        List<?> hidden = response.jsonPath().getList("hidden_test_cases");
        assertNotNull(hidden, "hidden_test_cases field missing");
        assertTrue(hidden.size() >= minCount,
                "Expected at least " + minCount + " hidden test cases but got " + hidden.size());
    }

    @Then("hidden test cases should include boundary condition scenarios")
    public void hiddenTestCasesShouldIncludeBoundaryConditions() {
        Response response = CommonSteps.getResponse();
        List<Map<String, Object>> hidden = response.jsonPath().getList("hidden_test_cases");
        boolean hasBoundary = hidden.stream()
                .anyMatch(tc -> "boundary".equals(tc.get("type")) || "edge".equals(tc.get("type")));
        assertTrue(hasBoundary, "Hidden test cases should include boundary condition scenarios");
    }

    @Then("all test cases should be executed against the sample solution code")
    public void allTestCasesShouldBeExecuted() {
        log.info("Verifying all test cases were executed against solution code");
        Response response = CommonSteps.getResponse();
        assertNotNull(response.jsonPath().get("execution_results"),
                "execution_results should be present");
    }

    @Then("all test cases should pass execution")
    public void allTestCasesShouldPassExecution() {
        Response response = CommonSteps.getResponse();
        List<Map<String, Object>> results = response.jsonPath().getList("execution_results");
        boolean allPassed = results.stream().allMatch(r -> "pass".equals(r.get("status")));
        assertTrue(allPassed, "All test cases should pass execution");
    }

    @Then("invalid test cases should be automatically removed from the output")
    public void invalidTestCasesShouldBeRemoved() {
        Response response = CommonSteps.getResponse();
        List<Map<String, Object>> testCases = response.jsonPath().getList("test_cases");
        boolean anyInvalid = testCases.stream().anyMatch(tc -> "fail".equals(tc.get("execution_status")));
        assertFalse(anyInvalid, "Invalid test cases should have been removed from output");
    }

    @Then("only successfully executed test cases should be in the final output")
    public void onlySuccessfulTestCasesInFinalOutput() {
        invalidTestCasesShouldBeRemoved();
    }
}

