package com.codeval.automation.ui.pages;

import com.codeval.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class QuestionGenerationPage extends BasePage {

    private static final By TOPIC_INPUT = By.id("topic");
    private static final By SUB_TOPIC_INPUT = By.id("sub-topic");
    private static final By DIFFICULTY_SELECT = By.id("difficulty");
    private static final By TEST_CASE_COUNT_INPUT = By.id("test-case-count");
    private static final By CUSTOM_INPUT_FIELD = By.id("custom-input");
    private static final By GENERATE_BUTTON = By.id("generate-btn");
    private static final By CUSTOM_MODE_TAB = By.id("custom-mode-tab");
    private static final By PROBLEM_STATEMENT_INPUT = By.id("problem-statement");
    private static final By SOLUTION_CODE_INPUT = By.id("solution-code-input");
    private static final By SUBMIT_BUTTON = By.id("submit-btn");
    private static final By VALIDATION_ERROR = By.cssSelector(".validation-error");
    private static final By LOADING_INDICATOR = By.cssSelector(".loading-spinner");

    public QuestionGenerationPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToGenerationPage(String baseUrl) {
        driver.get(baseUrl + "/generate");
        log.info("Navigated to question generation page");
    }

    public void fillGenerationForm(String topic, String subTopic, String difficulty, int testCaseCount) {
        type(TOPIC_INPUT, topic);
        type(SUB_TOPIC_INPUT, subTopic);
        click(DIFFICULTY_SELECT);
        click(By.xpath("//option[text()='" + difficulty + "']"));
        type(TEST_CASE_COUNT_INPUT, String.valueOf(testCaseCount));
    }

    public void clickGenerate() {
        click(GENERATE_BUTTON);
        log.info("Clicked Generate button");
    }

    public void switchToCustomMode() {
        click(CUSTOM_MODE_TAB);
        log.info("Switched to Custom Input mode");
    }

    public void fillCustomInput(String problemStatement, String solutionCode) {
        type(PROBLEM_STATEMENT_INPUT, problemStatement);
        type(SOLUTION_CODE_INPUT, solutionCode);
    }

    public void clickSubmit() {
        click(SUBMIT_BUTTON);
        log.info("Clicked Submit button");
    }

    public boolean isValidationErrorDisplayed() {
        return isDisplayed(VALIDATION_ERROR);
    }

    public String getValidationErrorText() {
        return getText(VALIDATION_ERROR);
    }

    public boolean isLoadingIndicatorDisplayed() {
        return isDisplayed(LOADING_INDICATOR);
    }
}

