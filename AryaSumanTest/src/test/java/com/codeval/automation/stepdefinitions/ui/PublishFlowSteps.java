package com.codeval.automation.stepdefinitions.ui;

import com.codeval.automation.hooks.Hooks;
import com.codeval.automation.pages.editor.EditorPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.testng.Assert.*;

public class PublishFlowSteps {

    private static final Logger log = LoggerFactory.getLogger(PublishFlowSteps.class);
    private EditorPage editorPage;

    private EditorPage getEditorPage() {
        if (editorPage == null) {
            editorPage = new EditorPage(Hooks.getDriver());
        }
        return editorPage;
    }

    @Given("I am viewing a validated question in the editor")
    public void iAmViewingValidatedQuestion() {
        getEditorPage().openQuestion("validated-question-id");
        log.info("Opened editor for validated question");
    }

    @Given("I am viewing a question with failed validation in the editor")
    public void iAmViewingFailedValidationQuestion() {
        getEditorPage().openQuestion("failed-validation-question-id");
        log.info("Opened editor for failed-validation question");
    }

    @Given("I am viewing a question with a soft-warning in the editor")
    public void iAmViewingSoftWarningQuestion() {
        getEditorPage().openQuestion("soft-warning-question-id");
        log.info("Opened editor for soft-warning question");
    }

    @Then("the publish button should be enabled")
    public void thePublishButtonShouldBeEnabled() {
        assertTrue(getEditorPage().isPublishButtonEnabled(), "Publish button should be enabled");
    }

    @Then("the publish button should be disabled")
    public void thePublishButtonShouldBeDisabled() {
        assertFalse(getEditorPage().isPublishButtonEnabled(), "Publish button should be disabled");
    }

    @When("I click the publish button")
    public void iClickThePublishButton() {
        getEditorPage().clickPublish();
        log.info("Clicked publish button");
    }

    @Then("a success confirmation should be displayed")
    public void aSuccessConfirmationShouldBeDisplayed() {
        assertTrue(getEditorPage().isSuccessConfirmationDisplayed(),
                "Success confirmation should be displayed");
    }

    @Then("the override option should be visible")
    public void theOverrideOptionShouldBeVisible() {
        assertTrue(getEditorPage().isOverrideOptionVisible(),
                "Admin override option should be visible");
    }

    @When("I select the admin override option")
    public void iSelectTheAdminOverrideOption() {
        getEditorPage().selectOverrideOption();
        log.info("Selected admin override option");
    }
}

