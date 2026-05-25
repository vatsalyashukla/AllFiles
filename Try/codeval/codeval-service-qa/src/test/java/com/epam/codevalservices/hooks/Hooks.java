package com.epam.codevalservices.hooks;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.epam.codevalservices.api.clients.AuthApiClient;
import com.epam.codevalservices.reporting.ReportManager;
import com.epam.codevalservices.utils.ConfigReader;
import com.epam.codevalservices.utils.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;

import java.util.concurrent.atomic.AtomicBoolean;

public class Hooks {

    private final AuthApiClient authApiClient = new AuthApiClient();

    /**
     * Ensures test users are signed up exactly once per JVM run.
     * Uses AtomicBoolean so it is thread-safe and fires only for the first scenario.
     */
    private static final AtomicBoolean usersRegistered = new AtomicBoolean(false);

    private void ensureTestUsersExist() {
        if (usersRegistered.compareAndSet(false, true)) {
            registerUser(ConfigReader.getProperty("test.user.email"),
                    ConfigReader.getProperty("test.user.password"), "USER");
            registerUser(ConfigReader.getProperty("test.admin.email"),
                    ConfigReader.getProperty("test.admin.password"), "ADMIN");
            // Extra users needed by multi-user profile scenarios
            registerUser("usera@epam.com", "UserAPass123!", "USERA");
            registerUser("userb@epam.com", "UserBPass123!", "USERB");
        }
    }

    private void registerUser(String email, String password, String role) {
        try {
            Response response = authApiClient.signup(email, password);
            int status = response.getStatusCode();
            String body = response.getBody().asString();
            if (status == 201 || status == 200) {
                System.out.println("[Hooks] Registered " + role + " user: " + email);
            } else if (status == 409
                    || (status == 400 && body.toLowerCase().contains("already exist"))) {
                System.out.println("[Hooks] " + role + " user already exists: " + email);
            } else {
                System.out.println("[Hooks] WARNING — signup returned " + status
                        + " for " + email + ": " + body);
            }
        } catch (Exception e) {
            System.err.println("[Hooks] ERROR registering " + email + ": " + e.getMessage());
        }
    }

    @Before
    public void beforeScenario(Scenario scenario) {
        // Step 1 — register test users if not done yet
        ensureTestUsersExist();

        // Step 2 — reporting setup
        ExtentTest test = ReportManager.getExtentReports()
                .createTest(scenario.getName());
        for (String tag : scenario.getSourceTagNames()) {
            test.assignCategory(tag);
        }
        ReportManager.setExtentTest(test);

        // Step 3 — auto-login: get a fresh JWT before every scenario
        try {
            String email    = ConfigReader.getProperty("test.user.email");
            String password = ConfigReader.getProperty("test.user.password");
            Response loginResponse = authApiClient.login(email, password);
            if (loginResponse.getStatusCode() == 200) {
                String jwt = loginResponse.jsonPath().getString("token");
                if (jwt != null && !jwt.isBlank()) {
                    ScenarioContext.setJwt(jwt);
                }
            }
        } catch (Exception e) {
            System.err.println("[Hooks] WARNING — auto-login failed before scenario '"
                    + scenario.getName() + "': " + e.getMessage());
        }
    }

    @After
    public void afterScenario(Scenario scenario) {
        ExtentTest test = ReportManager.getExtentTest();
        if (test != null) {
            boolean isKnownBug = scenario.getSourceTagNames().contains("@known-bug");
            if (scenario.isFailed()) {
                if (isKnownBug) {
                    // Bug is still present — test correctly detects the defect.
                    // Mark FAIL in the report with a clear "[KNOWN BUG]" prefix so
                    // the team knows this is a tracked defect, not a surprise regression.
                    test.log(Status.FAIL,
                            "[KNOWN BUG] Scenario FAILED — defect not yet fixed: "
                                    + scenario.getName());
                    test.fail("[KNOWN BUG] See linked Jira ticket. "
                            + "This failure is expected until the defect is resolved.");
                } else {
                    test.log(Status.FAIL, "Scenario FAILED: " + scenario.getName());
                    test.fail("Scenario failed — see Cucumber report for details");
                }
            } else {
                if (isKnownBug) {
                    // Bug was fixed — the scenario now passes. Prompt the team to clean up.
                    test.log(Status.PASS,
                            "[KNOWN BUG FIXED] Scenario now PASSES — remove @known-bug tag "
                                    + "and close the Jira ticket: " + scenario.getName());
                } else {
                    test.log(Status.PASS, "Scenario PASSED: " + scenario.getName());
                }
            }
            ReportManager.removeExtentTest();
        }
        ScenarioContext.clear();
    }
}

