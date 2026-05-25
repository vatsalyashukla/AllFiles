package com.codeval.automation.pages.editor;

import com.codeval.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EditorPage extends BasePage {

    // Locators
    private static final By PROBLEM_STATEMENT = By.id("problem-statement");
    private static final By SOLUTION_CODE = By.id("solution-code");
    private static final By TEST_CASES_SECTION = By.id("test-cases");
    private static final By VALIDATION_STATUS = By.id("validation-status");
    private static final By CONFIDENCE_SCORE = By.id("confidence-score");
    private static final By PROBLEM_STATEMENT_EDITOR = By.id("problem-statement-editor");
    private static final By SAVE_BUTTON = By.id("save-btn");
    private static final By LOADING_INDICATOR = By.id("loading-indicator");
    private static final By PUBLISH_BUTTON = By.id("publish-btn");
    private static final By OVERRIDE_OPTION = By.id("admin-override-option");
    private static final By SUCCESS_CONFIRMATION = By.id("publish-success");

    public EditorPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        navigateTo("/editor");
    }

    public void openQuestion(String questionId) {
        navigateTo("/editor/" + questionId);
    }

    public String getProblemStatement() { return getText(PROBLEM_STATEMENT); }
    public String getSolutionCode() { return getText(SOLUTION_CODE); }
    public boolean isTestCasesSectionDisplayed() { return isDisplayed(TEST_CASES_SECTION); }
    public String getValidationStatus() { return getText(VALIDATION_STATUS); }
    public String getConfidenceScore() { return getText(CONFIDENCE_SCORE); }
    public boolean isLoadingDisplayed() { return isDisplayed(LOADING_INDICATOR); }

    public void editProblemStatement(String newText) {
        type(PROBLEM_STATEMENT_EDITOR, newText);
    }

    public void clickSave() { click(SAVE_BUTTON); }

    public boolean isPublishButtonEnabled() { return isEnabled(PUBLISH_BUTTON); }
    public void clickPublish() { click(PUBLISH_BUTTON); }

    public boolean isOverrideOptionVisible() { return isDisplayed(OVERRIDE_OPTION); }
    public void selectOverrideOption() { click(OVERRIDE_OPTION); }

    public boolean isSuccessConfirmationDisplayed() { return isDisplayed(SUCCESS_CONFIRMATION); }
}

