package com.codeval.automation.ui.pages;

import com.codeval.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EditorPage extends BasePage {

    private static final By QUESTION_CONTENT = By.id("question-content");
    private static final By SOLUTION_CODE = By.id("solution-code");
    private static final By TEST_CASES_LIST = By.id("test-cases-list");
    private static final By VALIDATION_STATUS = By.id("validation-status");
    private static final By CONFIDENCE_SCORE = By.id("confidence-score");
    private static final By PUBLISH_BUTTON = By.id("publish-btn");
    private static final By OVERRIDE_BUTTON = By.id("override-btn");
    private static final By EDIT_BUTTON = By.id("edit-btn");
    private static final By SAVE_BUTTON = By.id("save-btn");
    private static final By QUESTION_EDITOR = By.id("question-editor");
    private static final By SUCCESS_MESSAGE = By.cssSelector(".success-message");
    private static final By ERROR_MESSAGE = By.cssSelector(".error-message");
    private static final By WARNING_MESSAGE = By.cssSelector(".warning-message");
    private static final By PARTIAL_RESULTS_INDICATOR = By.cssSelector(".partial-results-warning");

    public EditorPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToEditor(String baseUrl, String questionId) {
        driver.get(baseUrl + "/editor/questions/" + questionId);
        log.info("Navigated to editor for question: {}", questionId);
    }

    public String getQuestionContent() {
        return getText(QUESTION_CONTENT);
    }

    public String getValidationStatus() {
        return getText(VALIDATION_STATUS);
    }

    public String getConfidenceScore() {
        return getText(CONFIDENCE_SCORE);
    }

    public boolean isPublishButtonEnabled() {
        return isEnabled(PUBLISH_BUTTON);
    }

    public void clickPublish() {
        click(PUBLISH_BUTTON);
        log.info("Clicked Publish button");
    }

    public void clickOverride() {
        click(OVERRIDE_BUTTON);
        log.info("Clicked Override button");
    }

    public void editQuestion(String newContent) {
        click(EDIT_BUTTON);
        type(QUESTION_EDITOR, newContent);
        click(SAVE_BUTTON);
        log.info("Edited and saved question content");
    }

    public boolean isSuccessMessageDisplayed() {
        return isDisplayed(SUCCESS_MESSAGE);
    }

    public boolean isErrorMessageDisplayed() {
        return isDisplayed(ERROR_MESSAGE);
    }

    public boolean isWarningDisplayed() {
        return isDisplayed(WARNING_MESSAGE);
    }

    public boolean isPartialResultsIndicatorDisplayed() {
        return isDisplayed(PARTIAL_RESULTS_INDICATOR);
    }

    public boolean isTestCasesListDisplayed() {
        return isDisplayed(TEST_CASES_LIST);
    }

    public boolean isOverrideButtonDisplayed() {
        return isDisplayed(OVERRIDE_BUTTON);
    }
}

