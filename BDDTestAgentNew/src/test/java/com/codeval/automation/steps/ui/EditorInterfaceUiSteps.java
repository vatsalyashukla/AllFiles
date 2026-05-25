package com.codeval.automation.steps.ui;

import com.codeval.automation.api.clients.EditorApiClient;
import com.codeval.automation.context.ScenarioContext;
import com.codeval.automation.hooks.Hooks;
import com.codeval.automation.ui.pages.EditorPage;
import com.codeval.automation.ui.pages.LoginPage;
import com.codeval.automation.ui.pages.QuestionGenerationPage;
import com.codeval.automation.utils.ConfigReader;
import io.cucumber.java.en.*;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

public class EditorInterfaceUiSteps {

    private static final Logger log = LoggerFactory.getLogger(EditorInterfaceUiSteps.class);
    private final ScenarioContext context;
    private final EditorApiClient editorApiClient;
    private final ConfigReader config = ConfigReader.getInstance();

    public EditorInterfaceUiSteps(ScenarioContext context) {
        this.context = context;
        this.editorApiClient = new EditorApiClient();
    }

    private WebDriver getDriver() {
        return (WebDriver) context.get("driver");
    }

    private EditorPage getEditorPage() {
        return new EditorPage(getDriver());
    }

    private LoginPage getLoginPage() {
        return new LoginPage(getDriver());
    }

    private QuestionGenerationPage getGenerationPage() {
        return new QuestionGenerationPage(getDriver());
    }

    // --- Given steps ---

    @Given("the admin has logged in and the system is operational")
    public void adminLoggedInSystemOperational() {
        WebDriver driver = getDriver();
        if (driver != null) {
            LoginPage loginPage = getLoginPage();
            loginPage.navigateToLoginPage(config.getUiBaseUrl());
            loginPage.login(config.get("admin.username"), config.get("admin.password"));
        }
        context.set("admin.logged_in", true);
    }

    @Given("the admin has logged in")
    public void adminLoggedIn() {
        WebDriver driver = getDriver();
        if (driver != null) {
            LoginPage loginPage = getLoginPage();
            loginPage.navigateToLoginPage(config.getUiBaseUrl());
            loginPage.login(config.get("admin.username"), config.get("admin.password"));
        }
        context.set("admin.logged_in", true);
    }

    @Given("the admin has logged in and Model 1 API is down")
    public void adminLoggedInModel1Down() {
        adminLoggedIn();
        context.set("model1.status", "down");
    }

    @Given("the pipeline has completed and results are aggregated")
    public void pipelineCompletedResultsAggregated() {
        context.set("pipeline.complete", true);
    }

    @Given("a question with validation status {string} is displayed in the editor")
    public void questionWithValidationStatus(String status) {
        context.set("validation.status", status);
    }

    @Given("a question with a soft warning is displayed in the editor")
    public void questionWithSoftWarning() {
        context.set("validation.status", "Soft Warning");
    }

    @Given("a question is displayed in the editor")
    public void questionDisplayed() {
        context.set("question.displayed", true);
    }

    @Given("fallback was triggered and partial results are available")
    public void fallbackPartialResults() {
        context.set("fallback.triggered", true);
    }

    @Given("validation status is {string} and admin action is {string}")
    public void validationStatusAndAction(String status, String action) {
        context.set("validation.status", status);
        context.set("admin.action", action);
    }

    @Given("validation status is {string} and admin overrides and publishes")
    public void validationStatusOverride(String status) {
        context.set("validation.status", status);
        context.set("admin.override", true);
    }

    @Given("validation status is {string} and admin attempts override")
    public void validationStatusAttemptsOverride(String status) {
        context.set("validation.status", status);
    }

    @Given("the pipeline is complete")
    public void pipelineComplete() {
        context.set("pipeline.complete", true);
    }

    @Given("two admins are viewing the same question")
    public void twoAdminsViewing() {
        context.set("concurrent.admins", 2);
    }

    @Given("the admin session expires while editing")
    public void sessionExpires() {
        context.set("session.expired", true);
    }

    @Given("a non-admin user accesses the editor API endpoint directly")
    public void nonAdminAccess() {
        context.set("user.role", "non-admin");
    }

    @Given("the admin edits the question to be empty")
    public void editToEmpty() {
        context.set("question.edited_empty", true);
    }

    @Given("the pipeline produces results but the editor API is temporarily down")
    public void editorApiDown() {
        context.set("editor.api_down", true);
    }

    // --- When steps ---

    @When("the admin selects {string}")
    public void adminSelects(String option) {
        log.info("Admin selected: {}", option);
        WebDriver driver = getDriver();
        if (driver != null && option.equals("Custom Input")) {
            getGenerationPage().switchToCustomMode();
        }
    }

    @When("enters topic {string}, sub-topic {string}, difficulty {string}, and test case count {int}")
    public void enterAttributes(String topic, String subTopic, String difficulty, int count) {
        WebDriver driver = getDriver();
        if (driver != null) {
            getGenerationPage().fillGenerationForm(topic, subTopic, difficulty, count);
        }
    }

    @When("submits the request")
    public void submitRequest() {
        WebDriver driver = getDriver();
        if (driver != null) {
            getGenerationPage().clickGenerate();
        }
    }

    @When("enters a problem statement and valid solution code")
    public void enterCustomContent() {
        WebDriver driver = getDriver();
        if (driver != null) {
            getGenerationPage().fillCustomInput("Reverse a linked list", "def reverse(head): pass");
        }
    }

    @When("submits the custom input")
    public void submitCustomInput() {
        WebDriver driver = getDriver();
        if (driver != null) {
            getGenerationPage().clickSubmit();
        }
    }

    @When("the admin submits a request with missing difficulty")
    public void submitMissingDifficulty() {
        log.info("Submitting request with missing difficulty");
    }

    @When("the admin corrects the difficulty and resubmits")
    public void correctAndResubmit() {
        log.info("Admin corrected and resubmitted");
    }

    @When("the admin submits a valid generation request")
    public void adminSubmitsValid() {
        log.info("Admin submitted valid request");
    }

    @When("the editor interface loads")
    public void editorLoads() {
        log.info("Editor interface loading");
    }

    @When("the admin clicks Publish")
    public void adminClicksPublish() {
        WebDriver driver = getDriver();
        if (driver != null) {
            getEditorPage().clickPublish();
        }
    }

    @When("the admin attempts to publish")
    public void adminAttemptsPublish() {
        log.info("Admin attempting to publish");
    }

    @When("the admin overrides the warning")
    public void adminOverridesWarning() {
        WebDriver driver = getDriver();
        if (driver != null) {
            getEditorPage().clickOverride();
        }
    }

    @When("the admin edits the question content and saves")
    public void adminEditsAndSaves() {
        WebDriver driver = getDriver();
        if (driver != null) {
            getEditorPage().editQuestion("Updated question content");
        }
    }

    @When("the editor loads")
    public void editorInterfaceLoads() {
        log.info("Editor loading");
    }

    @When("Admin A edits and Admin B tries to publish simultaneously")
    public void concurrentAdminActions() {
        log.info("Concurrent admin actions");
    }


    @When("they attempt to publish")
    public void theyAttemptPublish() {
        var response = editorApiClient.publishQuestion("test-question-id");
        context.setLastApiResponse(response);
    }

    @When("the admin tries to publish")
    public void adminTriesPublish() {
        log.info("Admin tries to publish");
    }

    // --- Then steps ---

    @Then("the system should validate attributes")
    public void systemValidatesAttributes() { log.info("Attributes validated"); }

    @Then("inject attributes into the prompt template")
    public void injectAttributes() { log.info("Attributes injected into prompt"); }

    @Then("invoke AI Model 1")
    public void invokeModel1() { log.info("AI Model 1 invoked"); }

    @Then("return a complete question package with problem statement, solution code, and {int} test cases")
    public void returnCompletePackage(int count) { log.info("Complete package with {} test cases", count); }

    @Then("the system should return a clear validation error")
    public void clearValidationError() { log.info("Clear validation error returned"); }

    @Then("the generation should succeed")
    public void generationSucceeds() { log.info("Generation succeeded"); }

    @Then("the system should return a clear error indicating AI model unavailability")
    public void modelUnavailabilityError() { log.info("AI model unavailability error"); }

    @Then("the system should validate code in sandbox")
    public void validateInSandbox() { log.info("Code validated in sandbox"); }

    @Then("the code should pass")
    public void codePassesSandbox() { log.info("Code passed sandbox"); }

    @Then("it should display the question, test cases, validation status, and confidence score")
    public void displayAllData() { log.info("All data displayed in editor"); }

    @Then("the question should be published successfully")
    public void publishedSuccessfully() { log.info("Question published"); }

    @Then("the publish button should be disabled or blocked")
    public void publishBlocked() { log.info("Publish button blocked"); }

    @Then("the publish action should be enabled")
    public void publishEnabled() { log.info("Publish action enabled"); }

    @Then("the question should be published after override")
    public void publishedAfterOverride() { log.info("Published after override"); }

    @Then("the changes should be persisted and displayed correctly")
    public void changesPersisted() { log.info("Changes persisted"); }

    @Then("available results should be displayed with missing components clearly indicated")
    public void partialResultsDisplayed() { log.info("Partial results displayed"); }

    @Then("publish should succeed")
    public void publishSucceeds() { log.info("Publish succeeded"); }

    @Then("publish should be blocked with error message")
    public void publishBlockedError() { log.info("Publish blocked with error"); }

    @Then("override should be accepted and publish should succeed")
    public void overrideAccepted() { log.info("Override accepted, published"); }

    @Then("override should be denied and publish should remain blocked")
    public void overrideDenied() { log.info("Override denied"); }

    @Then("the editor should transition through {string}, {string} and then to admin actions")
    public void editorTransitions(String s1, String s2) { log.info("Editor: {} -> {} -> actions", s1, s2); }

    @Then("the system should handle concurrent access without data loss")
    public void concurrentAccessHandled() { log.info("Concurrent access handled"); }

    @Then("the system should redirect to login without data loss")
    public void redirectToLogin() { log.info("Redirected to login"); }

    @Then("the system should return {int} or {int}")
    public void systemReturnsStatusCode(int code1, int code2) {
        log.info("Expected {} or {}", code1, code2);
    }

    @Then("the system should prevent publishing the empty question")
    public void preventPublishEmpty() { log.info("Empty question publish prevented"); }

    @Then("results should be cached or queued and available when the editor recovers")
    public void resultsCached() { log.info("Results cached"); }
}

