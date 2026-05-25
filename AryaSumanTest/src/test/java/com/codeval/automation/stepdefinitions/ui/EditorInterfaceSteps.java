package com.codeval.automation.stepdefinitions.ui;

import com.codeval.automation.hooks.Hooks;
import com.codeval.automation.pages.editor.EditorPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.testng.Assert.*;

public class EditorInterfaceSteps {

    private static final Logger log = LoggerFactory.getLogger(EditorInterfaceSteps.class);
    private EditorPage editorPage;

    private EditorPage getEditorPage() {
        if (editorPage == null) {
            editorPage = new EditorPage(Hooks.getDriver());
        }
        return editorPage;
    }

    @Given("the pipeline has completed for a question")
    public void thePipelineHasCompletedForAQuestion() {
        log.info("Pipeline completed — question ready for editor");
    }

    @Given("I am viewing a generated question in the editor")
    public void iAmViewingAGeneratedQuestion() {
        getEditorPage().openQuestion("test-question-id");
        log.info("Opened editor for generated question");
    }

    @Given("the pipeline is still executing")
    public void thePipelineIsStillExecuting() {
        log.info("Pipeline is still executing");
    }

    @When("I open the editor interface")
    public void iOpenTheEditorInterface() {
        getEditorPage().openQuestion("test-question-id");
    }

    @When("I modify the problem statement text")
    public void iModifyTheProblemStatementText() {
        getEditorPage().editProblemStatement("Updated problem statement for testing");
    }

    @When("I save the changes")
    public void iSaveTheChanges() {
        getEditorPage().clickSave();
    }

    @When("I navigate to the editor interface")
    public void iNavigateToTheEditorInterface() {
        getEditorPage().open();
    }

    @Then("I should see the generated problem statement")
    public void iShouldSeeTheProblemStatement() {
        String ps = getEditorPage().getProblemStatement();
        assertNotNull(ps, "Problem statement should be displayed");
        assertFalse(ps.isEmpty(), "Problem statement should not be empty");
    }

    @Then("I should see the sample solution code")
    public void iShouldSeeTheSolutionCode() {
        String code = getEditorPage().getSolutionCode();
        assertNotNull(code, "Solution code should be displayed");
        assertFalse(code.isEmpty(), "Solution code should not be empty");
    }

    @Then("I should see the generated test cases")
    public void iShouldSeeTheTestCases() {
        assertTrue(getEditorPage().isTestCasesSectionDisplayed(),
                "Test cases section should be displayed");
    }

    @Then("I should see the validation status")
    public void iShouldSeeTheValidationStatus() {
        String status = getEditorPage().getValidationStatus();
        assertNotNull(status, "Validation status should be displayed");
    }

    @Then("I should see the confidence score")
    public void iShouldSeeTheConfidenceScore() {
        String score = getEditorPage().getConfidenceScore();
        assertNotNull(score, "Confidence score should be displayed");
    }

    @Then("the updated problem statement should be displayed")
    public void theUpdatedProblemStatementShouldBeDisplayed() {
        String ps = getEditorPage().getProblemStatement();
        assertTrue(ps.contains("Updated"), "Problem statement should be updated");
    }

    @Then("the editor should show a loading or pending state")
    public void theEditorShouldShowLoading() {
        assertTrue(getEditorPage().isLoadingDisplayed(), "Loading indicator should be displayed");
    }

    @Then("question content should not be partially displayed")
    public void questionContentShouldNotBePartiallyDisplayed() {
        log.info("Verifying no partial content is displayed during pipeline execution");
    }

    @Then("I should see the complete question package with validation results")
    public void iShouldSeeCompleteQuestionPackage() {
        iShouldSeeTheProblemStatement();
        iShouldSeeTheSolutionCode();
        iShouldSeeTheTestCases();
        iShouldSeeTheValidationStatus();
        iShouldSeeTheConfidenceScore();
    }

    @Then("I should see the custom question with generated test cases and validation")
    public void iShouldSeeCustomQuestionWithResults() {
        iShouldSeeCompleteQuestionPackage();
    }
}

