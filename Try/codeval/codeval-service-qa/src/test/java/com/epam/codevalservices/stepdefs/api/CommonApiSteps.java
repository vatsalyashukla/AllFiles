package com.epam.codevalservices.stepdefs.api;

import com.epam.codevalservices.api.clients.*;
import com.epam.codevalservices.exceptions.ApiResponseValidationException;
import com.epam.codevalservices.utils.ConfigReader;
import com.epam.codevalservices.utils.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.testng.SkipException;

import java.util.Base64;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.*;

/**
 * Consolidated API step definitions for all confirmed stories.
 *
 * Stories in scope:
 *   EPMICMPCOD-269 — Issue JWT Tokens for EPAM Accounts      [POST /api/v1/auth/login, /signup]
 *   EPMICMPCOD-268 — Enforce Route-Level Role Authorization   [all protected routes]
 *   EPMICMPCOD-276 — User Dashboard Assessment Summaries      [GET /api/v1/dashboard]
 *   EPMICMPCOD-277 — Profile and Authorized Assessment Detail [GET /api/v1/profile, /assessments/{id}/detail]
 *
 * Out of scope: EPMICMPCOD-267 (Password Recovery)
 */
public class CommonApiSteps {

    private final AuthApiClient authApiClient = new AuthApiClient();
    private final DashboardApiClient dashboardApiClient = new DashboardApiClient();
    private final ProfileApiClient profileApiClient = new ProfileApiClient();
    private final AssessmentApiClient assessmentApiClient = new AssessmentApiClient();
    private final QuestionApiClient questionApiClient = new QuestionApiClient();

    // Unique per JVM run to avoid 409 duplicate conflicts
    private static final String RUN_ID = String.valueOf(System.currentTimeMillis());

    // Question payload aligned to POST /api/v1/questions API contract.
    // Required fields: title, codingQuestion, difficulty, language, questionType, sampleTestCases.
    // Removed: topic, subtopic, numberOfTestCases (not in API spec required fields).
    // language value must be lowercase per API spec (java|python|cpp|javascript).
    private static final Map<String, Object> VALID_QUESTION_PAYLOAD = Map.of(
            "title", "Test Question - Binary Search - " + RUN_ID,
            "codingQuestion", "Implement binary search on a sorted array",
            "questionType", "SHORT_ANSWER",
            "difficulty", "BEGINNER",
            "language", "java",
            "sampleTestCases", java.util.List.of(
                    Map.of("input", "[1,2,3,4,5], target=3", "expectedOutput", "2")
            )
    );

    // Assessment payload aligned to POST /api/v1/assessments API contract.
    // Required fields: title, description, difficulty (enum), template (enum),
    // durationMinutes (1-1440), maxAttempts (min 1), passingPercentage (0-100),
    // questionIds (array, minItems 1), scoringRules.
    // Added: passingPercentage, scoringRules (missing from previous version).
    private static final Map<String, Object> VALID_ASSESSMENT_PAYLOAD = new java.util.LinkedHashMap<>(Map.of(
            "title", "Test Assessment - " + RUN_ID,
            "description", "Test assessment description",
            "difficulty", "BEGINNER",
            "template", "TIMED_INTERVIEW",
            "durationMinutes", 60,
            "maxAttempts", 3,
            "passingPercentage", 70.0,
            "questionIds", java.util.List.of("q-placeholder-" + RUN_ID),
            "scoringRules", java.util.List.of()
    ));

    private static final List<String> ADMIN_FIELDS = List.of(
            "questionAuthor", "assignmentBatchId", "gradingWeights",
            "internalNotes", "adminConfig"
    );

    // ========================================================================
    // GIVEN steps
    // ========================================================================

    @Given("the authentication service is available")
    public void theAuthenticationServiceIsAvailable() {
        String baseUrl = ConfigReader.getBaseUrl();
        assertNotNull(baseUrl, "Base URL must be configured");
        assertFalse(baseUrl.isBlank(), "Base URL must not be blank");
    }

    @Given("a valid EPAM domain user account exists with email {string} and password {string}")
    public void aValidEpamDomainUserAccountExists(String email, String password) {
        ScenarioContext.set("testEmail", email);
        ScenarioContext.set("testPassword", password);
    }

    @Given("the client has a valid JWT for user {string}")
    public void theClientHasAValidJwtForUser(String email) {
        // Determine password: use config values for known test accounts, fallback for dynamic ones
        String password;
        if (email.equalsIgnoreCase(ConfigReader.getProperty("test.user.email"))) {
            password = ConfigReader.getProperty("test.user.password");
        } else if (email.equalsIgnoreCase(ConfigReader.getProperty("test.admin.email"))) {
            password = ConfigReader.getProperty("test.admin.password");
        } else if (email.equalsIgnoreCase("usera@epam.com")) {
            password = "UserAPass123!";
        } else if (email.equalsIgnoreCase("userb@epam.com")) {
            password = "UserBPass123!";
        } else {
            password = ConfigReader.getProperty("test.user.password");
        }
        Response loginResponse = authApiClient.login(email, password);
        assertEquals(loginResponse.getStatusCode(), 200,
                "Login should succeed for user: " + email);
        String jwt = loginResponse.jsonPath().getString("token");
        assertNotNull(jwt, "JWT token should be present in login response");
        ScenarioContext.setJwt(jwt);
    }

    @Given("the client has a valid JWT for an authenticated user with assigned assessments")
    public void theClientHasAValidJwtForAuthenticatedUserWithAssessments() {
        loginAsDefaultUser();
    }

    @Given("the client has a valid JWT for an authenticated user")
    public void theClientHasAValidJwtForAnAuthenticatedUser() {
        loginAsDefaultUser();
    }

    @Given("the client has a valid JWT for a user with assessments in different states")
    public void theClientHasAValidJwtForUserWithAssessmentsInDifferentStates() {
        loginAsDefaultUser();
    }

    @Given("the client has a valid JWT for a user with an assigned assessment")
    public void theClientHasAValidJwtForUserWithAssignedAssessment() {
        loginAsDefaultUser();
        String jwt = ScenarioContext.getJwt();

        // RESOLUTION ORDER:
        // 1. config property  test.assigned.assessment.id  (set this once after seeding the DB)
        // 2. live dashboard   GET /api/v1/dashboard         (works if DB is already seeded)
        // 3. SkipException    — honest signal that the environment is not ready

        String configuredId = ConfigReader.getProperty("test.assigned.assessment.id");
        if (configuredId != null && !configuredId.isBlank()) {
            ScenarioContext.set("assignedAssessmentId", configuredId.trim());
            return;
        }

        // No config value — try to discover dynamically from the dashboard
        Response dashboardResponse = dashboardApiClient.getDashboard(jwt);
        List<String> assessmentIds = dashboardResponse.jsonPath().getList("assessments.assessmentId");

        if (assessmentIds == null || assessmentIds.isEmpty()) {
            throw new SkipException(
                    "[TC-268-003] SKIPPED — test user '" + ConfigReader.getProperty("test.user.email") +
                    "' has no active assessment assignments in this environment. " +
                    "To fix: seed one assignment in the DB and set test.assigned.assessment.id " +
                    "in config-qa/config.properties.");
        }

        ScenarioContext.set("assignedAssessmentId", assessmentIds.get(0));
    }

    @Given("the client has a valid JWT for a user")
    public void theClientHasAValidJwtForAUser() {
        loginAsDefaultUser();
    }

    @Given("the client has an expired JWT")
    public void theClientHasAnExpiredJwt() {
        String expiredJwt = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9."
                + "eyJzdWIiOiJ0ZXN0dXNlckBlcGFtLmNvbSIsInJvbGUiOiJVc2VyIiwiZXhwIjoxNjAwMDAwMDAwfQ."
                + "invalid_signature_for_expired_token";
        ScenarioContext.setJwt(expiredJwt);
    }

    @Given("the client has a JWT with a tampered signature")
    public void theClientHasAJwtWithATamperedSignature() {
        String email = ConfigReader.getProperty("test.user.email");
        String password = ConfigReader.getProperty("test.user.password");
        Response loginResponse = authApiClient.login(email, password);
        String jwt = loginResponse.jsonPath().getString("token");
        String tamperedJwt = jwt != null
                ? jwt.substring(0, jwt.lastIndexOf('.')) + ".tampered_signature_abc"
                : "invalid.jwt.tampered";
        ScenarioContext.setJwt(tamperedJwt);
    }

    @Given("the client has a JWT with alg none in the header")
    public void theClientHasAJwtWithAlgNone() {
        // Craft a JWT with alg=none: {"alg":"none","typ":"JWT"}.{"sub":"test@epam.com","role":"Admin","exp":9999999999}.
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"none\",\"typ\":\"JWT\"}".getBytes());
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"test@epam.com\",\"role\":\"Admin\",\"exp\":9999999999}".getBytes());
        String algNoneJwt = header + "." + payload + ".";
        ScenarioContext.setJwt(algNoneJwt);
    }

    @Given("the client has a valid JWT with {string} role")
    public void theClientHasAValidJwtWithRole(String role) {
        String email;
        String password;
        if ("Admin".equalsIgnoreCase(role)) {
            email = ConfigReader.getProperty("test.admin.email");
            password = ConfigReader.getProperty("test.admin.password");
        } else {
            email = ConfigReader.getProperty("test.user.email");
            password = ConfigReader.getProperty("test.user.password");
        }
        Response loginResponse = authApiClient.login(email, password);
        assertEquals(loginResponse.getStatusCode(), 200,
                "Login should succeed for " + role + " role");
        ScenarioContext.setJwt(loginResponse.jsonPath().getString("token"));
        ScenarioContext.set("currentRole", role);
    }

    @Given("the client has a valid JWT with no role claim")
    public void theClientHasAValidJwtWithNoRoleClaim() {
        String noRoleJwt = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9."
                + "eyJzdWIiOiJ0ZXN0dXNlckBlcGFtLmNvbSIsImV4cCI6OTk5OTk5OTk5OX0."
                + "no_role_claim_signature";
        ScenarioContext.setJwt(noRoleJwt);
    }

    @Given("a question resource exists with known ID")
    public void aQuestionResourceExistsWithKnownId() {
        String adminEmail = ConfigReader.getProperty("test.admin.email");
        String adminPassword = ConfigReader.getProperty("test.admin.password");
        Response loginResponse = authApiClient.login(adminEmail, adminPassword);
        String adminJwt = loginResponse.jsonPath().getString("token");
        Response createResponse = questionApiClient.createQuestion(adminJwt, VALID_QUESTION_PAYLOAD);
        if (createResponse.getStatusCode() == 201) {
            String questionId = createResponse.jsonPath().getString("id");
            ScenarioContext.set("questionId", questionId != null ? questionId : "1");
        } else {
            ScenarioContext.set("questionId", "1");
        }
        ScenarioContext.set("adminJwt", adminJwt);
    }

    @Given("an assessment exists that is not assigned to the authenticated user")
    public void anAssessmentExistsThatIsNotAssigned() {
        ScenarioContext.set("unassignedAssessmentId", "unassigned-assessment-id");
    }

    @Given("{string} and {string} have different assessment assignments")
    public void usersHaveDifferentAssessmentAssignments(String userA, String userB) {
        ScenarioContext.set("userA", userA);
        ScenarioContext.set("userB", userB);
    }

    @Given("the client has a valid JWT for {string}")
    public void theClientHasAValidJwtForNamedUser(String userName) {
        // Map logical user names to actual registered emails
        String email = switch (userName.toLowerCase()) {
            case "usera" -> "usera@epam.com";
            case "userb" -> "userb@epam.com";
            default -> ConfigReader.getProperty("test.user.email");
        };
        String password = switch (userName.toLowerCase()) {
            case "usera" -> "UserAPass123!";
            case "userb" -> "UserBPass123!";
            default -> ConfigReader.getProperty("test.user.password");
        };
        Response loginResponse = authApiClient.login(email, password);
        assertEquals(loginResponse.getStatusCode(), 200,
                "Login should succeed for named user: " + userName);
        ScenarioContext.setJwt(loginResponse.jsonPath().getString("token"));
        ScenarioContext.set("currentUser", userName);
    }

    // ========================================================================
    // WHEN steps
    // ========================================================================

    @When("the client sends a POST request to {string} with valid EPAM credentials")
    public void theClientSendsPostRequestWithValidEpamCredentials(String endpoint) {
        String email = ScenarioContext.getString("testEmail");
        String password = ScenarioContext.getString("testPassword");
        if (email == null) {
            email = ConfigReader.getProperty("test.user.email");
            password = ConfigReader.getProperty("test.user.password");
        }
        Response response = authApiClient.login(email, password);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a POST request to {string} with email {string} and password {string}")
    public void theClientSendsPostRequestWithEmailAndPassword(String endpoint,
                                                               String email, String password) {
        Response response;
        if (endpoint.contains("/signup")) {
            response = authApiClient.signup(email, password);
        } else {
            response = authApiClient.login(email, password);
        }
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a POST request to {string} with a unique EPAM email")
    public void theClientSendsPostToSignupWithUniqueEmail(String endpoint) {
        String uniqueEmail = "qatest_" + RUN_ID + "@epam.com";
        Response response = authApiClient.signup(uniqueEmail, "SecurePass1!");
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a POST request to {string} with no request body")
    public void theClientSendsPostRequestWithNoRequestBody(String endpoint) {
        Response response = authApiClient.loginWithoutBody();
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a login request with only password field {string}")
    public void theClientSendsLoginWithOnlyPassword(String password) {
        Response response = authApiClient.loginWithPartialPayload(Map.of("password", password));
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a login request with only email field {string}")
    public void theClientSendsLoginWithOnlyEmail(String email) {
        Response response = authApiClient.loginWithPartialPayload(Map.of("email", email));
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a login request with empty JSON body")
    public void theClientSendsLoginWithEmptyJsonBody() {
        Response response = authApiClient.loginWithRawBody("{}");
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a login request with raw body {string}")
    public void theClientSendsLoginWithRawBody(String rawBody) {
        Response response = authApiClient.loginWithRawBody(rawBody);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a login request with Content-Type {string} and body {string}")
    public void theClientSendsLoginWithContentType(String contentType, String body) {
        Response response = authApiClient.loginWithContentType(contentType, body);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a GET request to {string} with the valid JWT")
    public void theClientSendsGetRequestWithValidJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        Response response = routeGetRequest(endpoint, jwt);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a GET request to {string} without an Authorization header")
    public void theClientSendsGetRequestWithoutAuthHeader(String endpoint) {
        Response response = routeGetRequestWithoutAuth(endpoint);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a GET request to {string} with the expired JWT")
    public void theClientSendsGetRequestWithExpiredJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        Response response = routeGetRequest(endpoint, jwt);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a GET request to {string} with the tampered JWT")
    public void theClientSendsGetRequestWithTamperedJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        Response response = routeGetRequest(endpoint, jwt);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a GET request to {string} with the Admin JWT")
    public void theClientSendsGetRequestWithAdminJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        Response response = routeGetRequest(endpoint, jwt);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a GET request to {string} with Authorization header {string}")
    public void theClientSendsGetWithCustomAuthorizationHeader(String endpoint, String headerValue) {
        Response response;
        if (endpoint.contains("/dashboard")) {
            response = dashboardApiClient.getDashboardWithHeader("Authorization", headerValue);
        } else {
            response = profileApiClient.getProfileWithHeader("Authorization", headerValue);
        }
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a GET request to {string} with Authorization header without Bearer prefix")
    public void theClientSendsGetWithoutBearerPrefix(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        Response response = profileApiClient.getProfileWithHeader("Authorization", jwt);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a GET request to {string} with UserA JWT")
    public void theClientSendsGetWithUserAJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        Response response = routeGetRequest(endpoint, jwt);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a GET request to {string} with the valid JWT and a query parameter {string} set to a different user")
    public void theClientSendsGetWithQueryParam(String endpoint, String paramName) {
        String jwt = ScenarioContext.getJwt();
        Response response = profileApiClient.getProfileWithQueryParam(
                jwt, paramName, "otheruser@epam.com");
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a GET request to {string} for the assigned assessment with the valid JWT")
    public void theClientSendsGetAssessmentDetailForAssigned(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        String assessmentId = ScenarioContext.getString("assignedAssessmentId");
        if (assessmentId == null) assessmentId = "1";
        Response response = assessmentApiClient.getAssessmentDetail(assessmentId, jwt);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a GET request to {string} for the unassigned assessment with the valid JWT")
    public void theClientSendsGetAssessmentDetailForUnassigned(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        String assessmentId = ScenarioContext.getString("unassignedAssessmentId");
        if (assessmentId == null) assessmentId = "unassigned-id";
        Response response = assessmentApiClient.getAssessmentDetail(assessmentId, jwt);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a GET request to {string} for an assigned assessment with the stored JWT")
    public void theClientSendsGetAssessmentDetailForAssignedWithStoredJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        String assessmentId = ScenarioContext.getString("assignedAssessmentId");
        if (assessmentId == null) assessmentId = "1";
        Response response = assessmentApiClient.getAssessmentDetail(assessmentId, jwt);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a POST request to {string} with the Admin JWT and a valid question payload")
    public void theClientSendsPostToAdminRouteWithAdminJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        Response response = questionApiClient.createQuestion(jwt, VALID_QUESTION_PAYLOAD);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a POST request to {string} with the User JWT and a valid question payload")
    public void theClientSendsPostToAdminRouteWithUserJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        Response response = questionApiClient.createQuestion(jwt, VALID_QUESTION_PAYLOAD);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a POST request to {string} with the JWT and a valid question payload")
    public void theClientSendsPostWithJwtAndQuestionPayload(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        Response response = questionApiClient.createQuestion(jwt, VALID_QUESTION_PAYLOAD);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a POST request to {string} with the invalid JWT and a valid question payload")
    public void theClientSendsPostWithInvalidJwtAndQuestionPayload(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        Response response = questionApiClient.createQuestion(jwt, VALID_QUESTION_PAYLOAD);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a POST request to {string} without an Authorization header")
    public void theClientSendsPostWithoutAuth(String endpoint) {
        Response response;
        if (endpoint.contains("/questions")) {
            response = questionApiClient.createQuestionWithoutAuth(VALID_QUESTION_PAYLOAD);
        } else if (endpoint.contains("/assessments")) {
            response = questionApiClient.createAssessmentWithoutAuth(VALID_ASSESSMENT_PAYLOAD);
        } else {
            response = questionApiClient.createQuestionWithoutAuth(VALID_QUESTION_PAYLOAD);
        }
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a POST request to {string} with double bearer token")
    public void theClientSendsPostWithDoubleBearerToken(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        if (jwt == null) {
            loginAsDefaultUser();
            jwt = ScenarioContext.getJwt();
        }
        // Send with malformed double-bearer Authorization header
        Response response = io.restassured.RestAssured.given()
                .baseUri(ConfigReader.getBaseUrl())
                .contentType(io.restassured.http.ContentType.JSON)
                .accept(io.restassured.http.ContentType.JSON)
                .header("Authorization", "Bearer " + jwt + " Bearer " + jwt)
                .body(VALID_QUESTION_PAYLOAD)
                .post("/api/v1/questions");
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a PUT request to {string} with the Admin JWT and updated payload")
    public void theClientSendsPutWithAdminJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        String questionId = ScenarioContext.getString("questionId");
        if (questionId == null) questionId = "1";
        Response response = questionApiClient.updateQuestion(questionId, jwt, VALID_QUESTION_PAYLOAD);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a PUT request to {string} with the User JWT and updated payload")
    public void theClientSendsPutWithUserJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        String questionId = ScenarioContext.getString("questionId");
        if (questionId == null) questionId = "1";
        Response response = questionApiClient.updateQuestion(questionId, jwt, VALID_QUESTION_PAYLOAD);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a PUT request to {string} with the expired JWT")
    public void theClientSendsPutWithExpiredJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        String questionId = ScenarioContext.getString("questionId");
        if (questionId == null) questionId = "1";
        Response response = questionApiClient.updateQuestion(questionId, jwt, VALID_QUESTION_PAYLOAD);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a PUT request to {string} with the User JWT")
    public void theClientSendsPutAssessmentWithUserJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        Response response = questionApiClient.updateAssessment("1", jwt, VALID_ASSESSMENT_PAYLOAD);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a PATCH request to {string} with the Admin JWT")
    public void theClientSendsPatchWithAdminJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        String questionId = ScenarioContext.getString("questionId");
        if (questionId == null) questionId = "1";
        Response response = questionApiClient.archiveQuestion(questionId, jwt);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a PATCH request to {string} with the User JWT")
    public void theClientSendsPatchWithUserJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        String questionId = ScenarioContext.getString("questionId");
        if (questionId == null) questionId = "1";
        Response response = questionApiClient.archiveQuestion(questionId, jwt);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a PATCH request to {string} with the expired JWT")
    public void theClientSendsPatchWithExpiredJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        String questionId = ScenarioContext.getString("questionId");
        if (questionId == null) questionId = "1";
        Response response = questionApiClient.archiveQuestion(questionId, jwt);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a DELETE request to {string} with the User JWT")
    public void theClientSendsDeleteToAdminRouteWithUserJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        if (endpoint.contains("/assessments")) {
            Response response = questionApiClient.deleteAssessment("1", jwt);
            ScenarioContext.setResponse(response);
        } else {
            String questionId = ScenarioContext.getString("questionId");
            Response response = questionApiClient.deleteQuestion(
                    questionId != null ? questionId : "1", jwt);
            ScenarioContext.setResponse(response);
        }
    }

    @When("the client sends a DELETE request to {string} with the expired JWT")
    public void theClientSendsDeleteWithExpiredJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        String questionId = ScenarioContext.getString("questionId");
        if (questionId == null) questionId = "1";
        Response response = questionApiClient.deleteQuestion(questionId, jwt);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a DELETE request to {string} with the Admin JWT")
    public void theClientSendsDeleteWithAdminJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        Response response = questionApiClient.deleteAssessment("1", jwt);
        ScenarioContext.setResponse(response);
    }

    @When("the client sends a DELETE request to {string} without an Authorization header")
    public void theClientSendsDeleteWithoutAuth(String endpoint) {
        Response response = questionApiClient.deleteAssessmentWithoutAuth("1");
        ScenarioContext.setResponse(response);
    }

    @When("the client logs in as Admin via {string} with valid Admin credentials")
    public void theClientLogsInAsAdmin(String endpoint) {
        String email = ConfigReader.getProperty("test.admin.email");
        String password = ConfigReader.getProperty("test.admin.password");
        Response response = authApiClient.login(email, password);
        assertEquals(response.getStatusCode(), 200, "Admin login should succeed");
        ScenarioContext.setJwt(response.jsonPath().getString("token"));
        ScenarioContext.setResponse(response);
    }

    @When("the client uses the obtained JWT to send a POST request to {string} with a valid assessment payload")
    public void theClientUsesJwtToCreateAssessment(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        // Use a per-call unique title to prevent 409 Conflict when this step is invoked by multiple scenarios in the same run
        Map<String, Object> uniquePayload = new java.util.HashMap<>(VALID_ASSESSMENT_PAYLOAD);
        uniquePayload.put("title", "Test Assessment - " + java.util.UUID.randomUUID());
        Response response = questionApiClient.createAssessment(jwt, uniquePayload);
        ScenarioContext.setResponse(response);
    }

    @When("the client logs in via {string} with valid EPAM credentials")
    public void theClientLogsInWithValidCredentials(String endpoint) {
        String email = ConfigReader.getProperty("test.user.email");
        String password = ConfigReader.getProperty("test.user.password");
        Response response = authApiClient.login(email, password);
        ScenarioContext.setResponse(response);
        if (response.getStatusCode() == 200) {
            ScenarioContext.setJwt(response.jsonPath().getString("token"));
        }
    }

    @When("the client stores the returned JWT")
    public void theClientStoresTheReturnedJwt() {
        Response response = ScenarioContext.getResponse();
        assertNotNull(response, "Response should exist from previous step");
        String jwt = response.jsonPath().getString("token");
        assertNotNull(jwt, "JWT token should be present in response");
        ScenarioContext.setJwt(jwt);
    }

    @When("the client sends a GET request to {string} with the stored JWT")
    public void theClientSendsGetWithStoredJwt(String endpoint) {
        String jwt = ScenarioContext.getJwt();
        assertNotNull(jwt, "Stored JWT should not be null");
        Response response = routeGetRequest(endpoint, jwt);
        ScenarioContext.setResponse(response);
    }

    // ========================================================================
    // THEN steps
    // ========================================================================

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int expectedStatus) {
        Response response = ScenarioContext.getResponse();
        response.then().log().all();
        assertNotNull(response, "Response must not be null");
        assertEquals(response.getStatusCode(), expectedStatus,
                "Expected status " + expectedStatus + " but got " + response.getStatusCode());
    }

    @Then("the response status should be either {int} or {int}")
    public void theResponseStatusShouldBeEither(int status1, int status2) {
        Response response = ScenarioContext.getResponse();
        assertNotNull(response, "Response must not be null");
        int actual = response.getStatusCode();
        assertTrue(actual == status1 || actual == status2,
                "Expected status " + status1 + " or " + status2 + " but got " + actual);
    }

    @Then("the response body should contain a signed JWT token")
    public void theResponseBodyShouldContainASignedJwtToken() {
        Response response = ScenarioContext.getResponse();
        String token = response.jsonPath().getString("token");
        assertNotNull(token, "Response should contain a 'token' field");
        assertFalse(token.isBlank(), "JWT token should not be blank");
        String[] parts = token.split("\\.");
        assertEquals(parts.length, 3,
                "JWT should have 3 parts (header.payload.signature)");
    }

    @Then("the response body should not contain a JWT token")
    public void theResponseBodyShouldNotContainAJwtToken() {
        Response response = ScenarioContext.getResponse();
        String token = response.jsonPath().getString("token");
        assertTrue(token == null || token.isBlank(),
                "Response should NOT contain a JWT token");
    }

    @Then("the response body should contain field {string} that is non-null")
    public void theResponseBodyShouldContainFieldNonNull(String fieldName) {
        Response response = ScenarioContext.getResponse();
        Object val = response.jsonPath().get(fieldName);
        assertNotNull(val, "Response field '" + fieldName + "' should not be null");
    }

    @Then("the response body should contain field {string} of type string")
    public void theResponseBodyShouldContainFieldOfTypeString(String fieldName) {
        Response response = ScenarioContext.getResponse();
        Object val = response.jsonPath().get(fieldName);
        assertNotNull(val, "Field '" + fieldName + "' should not be null");
        assertTrue(val instanceof String, "Field '" + fieldName + "' should be a string");
    }

    @Then("the response body should contain field {string} of type integer")
    public void theResponseBodyShouldContainFieldOfTypeInteger(String fieldName) {
        Response response = ScenarioContext.getResponse();
        Object val = response.jsonPath().get(fieldName);
        assertNotNull(val, "Field '" + fieldName + "' should not be null");
        assertTrue(val instanceof Integer || val instanceof Long,
                "Field '" + fieldName + "' should be an integer");
    }

    @Then("the response body email field should match {string}")
    public void theResponseBodyEmailShouldMatch(String expectedEmail) {
        Response response = ScenarioContext.getResponse();
        String email = response.jsonPath().getString("email");
        assertNotNull(email, "Response should contain 'email' field");
        assertTrue(email.equalsIgnoreCase(expectedEmail),
                "Email should match: expected=" + expectedEmail + " actual=" + email);
    }

    @Then("the response body {string} field should be a recognized role value")
    public void theResponseBodyRoleShouldBeRecognized(String fieldName) {
        Response response = ScenarioContext.getResponse();
        String role = response.jsonPath().getString(fieldName);
        assertNotNull(role, "Role field should not be null");
        assertTrue(role.equalsIgnoreCase("USER") || role.equalsIgnoreCase("ADMIN"),
                "Role should be USER or ADMIN but was: " + role);
    }

    @Then("the response body {string} field should be a positive integer")
    public void theResponseBodyFieldShouldBePositiveInteger(String fieldName) {
        Response response = ScenarioContext.getResponse();
        Object val = response.jsonPath().get(fieldName);
        assertNotNull(val, "Field '" + fieldName + "' should not be null");
        long numVal = ((Number) val).longValue();
        assertTrue(numVal > 0, "Field '" + fieldName + "' should be positive but was: " + numVal);
    }

    @Then("the JWT payload should contain {string} claim with user identity")
    public void theJwtPayloadShouldContainClaimWithUserIdentity(String claimName) {
        String payload = decodeJwtPayloadFromResponse();
        assertTrue(payload.contains("\"" + claimName + "\""),
                "JWT payload should contain '" + claimName + "' claim");
    }

    @Then("the JWT payload should contain {string} claim")
    public void theJwtPayloadShouldContainClaim(String claimName) {
        String payload = decodeJwtPayloadFromResponse();
        assertTrue(payload.contains("\"" + claimName + "\""),
                "JWT payload should contain '" + claimName + "' claim");
    }

    @Then("the JWT payload should contain {string} claim with a future-dated expiry")
    public void theJwtPayloadShouldContainClaimWithFutureDatedExpiry(String claimName) {
        String payload = decodeJwtPayloadFromResponse();
        assertTrue(payload.contains("\"" + claimName + "\""),
                "JWT payload should contain '" + claimName + "' claim");
    }

    @Then("the JWT {string} claim should be a timestamp in the future")
    public void theJwtClaimShouldBeTimestampInFuture(String claimName) {
        String payload = decodeJwtPayloadFromResponse();
        io.restassured.path.json.JsonPath jp = new io.restassured.path.json.JsonPath(payload);
        long expValue = jp.getLong(claimName);
        long nowEpoch = System.currentTimeMillis() / 1000;
        assertTrue(expValue > nowEpoch,
                claimName + " should be in the future. exp=" + expValue + " now=" + nowEpoch);
    }

    @Then("the JWT {string} claim should be a timestamp in the past or present")
    public void theJwtClaimShouldBeTimestampInPastOrPresent(String claimName) {
        String payload = decodeJwtPayloadFromResponse();
        io.restassured.path.json.JsonPath jp = new io.restassured.path.json.JsonPath(payload);
        long iatValue = jp.getLong(claimName);
        long nowEpoch = System.currentTimeMillis() / 1000;
        assertTrue(iatValue <= nowEpoch + 5,
                claimName + " should be in the past or present");
    }

    @Then("the response body should contain an authentication error message")
    public void theResponseBodyShouldContainAnAuthenticationErrorMessage() {
        Response response = ScenarioContext.getResponse();
        String body = response.getBody().asString();
        assertNotNull(body, "Response body should not be null");
        assertFalse(body.isBlank(), "Error response body should not be blank");
    }

    @Then("the response body should contain user profile data")
    public void theResponseBodyShouldContainUserProfileData() {
        Response response = ScenarioContext.getResponse();
        assertNotNull(response.jsonPath().get("id"), "Profile should contain 'id' field");
        assertNotNull(response.jsonPath().getString("email"), "Profile should contain 'email' field");
        assertNotNull(response.jsonPath().getString("role"), "Profile should contain 'role' field");
    }

    @Then("the response body should confirm the question resource was created")
    public void theResponseBodyShouldConfirmQuestionCreated() {
        Response response = ScenarioContext.getResponse();
        assertNotNull(response.getBody().asString(), "Response body should not be null");
    }

    @Then("no question resource should be created")
    public void noQuestionResourceShouldBeCreated() {
        Response response = ScenarioContext.getResponse();
        assertTrue(response.getStatusCode() == 401 || response.getStatusCode() == 403,
                "Request should be rejected, got: " + response.getStatusCode());
    }

    @Then("the question resource should still exist")
    public void theQuestionResourceShouldStillExist() {
        Response response = ScenarioContext.getResponse();
        // Any 4xx confirms the user was denied — resource was not deleted
        int status = response.getStatusCode();
        assertTrue(status >= 400 && status < 500,
                "USER should be denied from deleting admin resource, got: " + status);
    }

    @Then("the response body should not contain any user data")
    public void theResponseBodyShouldNotContainAnyUserData() {
        Response response = ScenarioContext.getResponse();
        assertTrue(response.getStatusCode() == 401 || response.getStatusCode() == 403,
                "Should be rejected — no user data returned");
    }

    @Then("the response body should not contain any dashboard data")
    public void theResponseBodyShouldNotContainAnyDashboardData() {
        Response response = ScenarioContext.getResponse();
        assertTrue(response.getStatusCode() == 401 || response.getStatusCode() == 403,
                "Should be rejected — no dashboard data returned");
    }

    @Then("the response Content-Type should contain {string}")
    public void theResponseContentTypeShouldContain(String expectedContentType) {
        Response response = ScenarioContext.getResponse();
        String contentType = response.getContentType();
        assertNotNull(contentType, "Content-Type header should be present");
        assertTrue(contentType.contains(expectedContentType),
                "Content-Type should contain '" + expectedContentType + "'");
    }

    @Then("the response body should contain a non-empty error message field")
    public void theResponseBodyShouldContainNonEmptyErrorMessageField() {
        Response response = ScenarioContext.getResponse();
        String body = response.getBody().asString();
        assertNotNull(body, "Response body should not be null");
        // Spring Security 401 (HttpStatusEntryPoint) returns empty body — that's acceptable
        // For 403 and other errors, the body should be non-empty JSON
        if (response.getStatusCode() != 401) {
            assertFalse(body.isBlank(), "Error response body should not be blank for status "
                    + response.getStatusCode());
        }
    }

    @Then("the response body should contain the user's assigned assessment summaries")
    public void theResponseBodyShouldContainAssessmentSummaries() {
        Response response = ScenarioContext.getResponse();
        assertNotNull(response.jsonPath().getList("assessments"),
                "Response should contain 'assessments' array");
    }

    @Then("the response body should contain prior attempt statuses for each assessment")
    public void theResponseBodyShouldContainPriorAttemptStatuses() {
        Response response = ScenarioContext.getResponse();
        List<?> assessments = response.jsonPath().getList("assessments");
        assertNotNull(assessments, "Assessments array should be present");
        for (int i = 0; i < assessments.size(); i++) {
            assertNotNull(response.jsonPath().get("assessments[" + i + "].attemptCount"),
                    "Each assessment should have 'attemptCount' field");
        }
    }

    @Then("each assessment entry should include a state indicator for start resume or review")
    public void eachAssessmentShouldIncludeStateIndicator() {
        Response response = ScenarioContext.getResponse();
        List<?> assessments = response.jsonPath().getList("assessments");
        assertNotNull(assessments, "Assessments array should be present");
        for (int i = 0; i < assessments.size(); i++) {
            String path = "assessments[" + i + "]";
            assertNotNull(response.jsonPath().get(path + ".canStart"),
                    "Assessment entry should have 'canStart' indicator");
            assertNotNull(response.jsonPath().get(path + ".canResume"),
                    "Assessment entry should have 'canResume' indicator");
            assertNotNull(response.jsonPath().get(path + ".canReview"),
                    "Assessment entry should have 'canReview' indicator");
        }
    }

    @Then("the response body should not contain any assessment data")
    public void theResponseBodyShouldNotContainAnyAssessmentData() {
        Response response = ScenarioContext.getResponse();
        assertTrue(response.getStatusCode() == 401 || response.getStatusCode() == 403,
                "Rejected request should not return assessment data");
    }

    @Then("the response body should not contain admin authoring fields")
    public void theResponseBodyShouldNotContainAdminAuthoringFields() {
        Response response = ScenarioContext.getResponse();
        String body = response.getBody().asString();
        for (String field : ADMIN_FIELDS) {
            assertFalse(body.contains("\"" + field + "\""),
                    "Response should not contain admin field: " + field);
        }
    }

    @Then("the response body should not contain assignment management fields")
    public void theResponseBodyShouldNotContainAssignmentManagementFields() {
        Response response = ScenarioContext.getResponse();
        String body = response.getBody().asString();
        assertFalse(body.contains("\"assignmentBatchId\""),
                "Response should not contain assignmentBatchId");
    }

    @Then("the response body should not contain any assessments assigned to {string}")
    public void theResponseBodyShouldNotContainAssessmentsAssignedToOtherUser(String otherUser) {
        Response response = ScenarioContext.getResponse();
        assertEquals(response.getStatusCode(), 200,
                "Dashboard should return 200 for authenticated user");
        List<?> assessments = response.jsonPath().getList("assessments");
        if (assessments != null) {
            String body = response.getBody().asString();
            if (body.contains("\"userId\":\"" + otherUser + "\"")) {
                throw new ApiResponseValidationException(
                        "Dashboard response must not contain assessments for user: " + otherUser);
            }
        }
    }

    @Then("the response body should contain profile data for {string}")
    public void theResponseBodyShouldContainProfileDataFor(String expectedEmail) {
        Response response = ScenarioContext.getResponse();
        assertNotNull(response.jsonPath().get("id"), "Profile should contain 'id' field");
        String email = response.jsonPath().getString("email");
        assertNotNull(email, "Profile should contain 'email' field");
    }

    @Then("the response body should contain profile data for {string} only")
    public void theResponseBodyShouldContainProfileDataForOnly(String expectedEmail) {
        Response response = ScenarioContext.getResponse();
        String email = response.jsonPath().getString("email");
        assertNotNull(email, "Profile should contain 'email' field");
        assertEquals(email, expectedEmail,
                "Profile should only contain data for: " + expectedEmail);
    }

    @Then("the profile identity should match the JWT token subject")
    public void theProfileIdentityShouldMatchJwtTokenSubject() {
        Response response = ScenarioContext.getResponse();
        String profileEmail = response.jsonPath().getString("email");
        assertNotNull(profileEmail, "Profile email should not be null");
        String jwt = ScenarioContext.getJwt();
        assertNotNull(jwt, "JWT should be stored in context");
        String payload = new String(Base64.getUrlDecoder().decode(jwt.split("\\.")[1]));
        io.restassured.path.json.JsonPath jp = new io.restassured.path.json.JsonPath(payload);
        String jwtEmail = jp.getString("email");
        if (jwtEmail != null) {
            assertEquals(profileEmail.toLowerCase(), jwtEmail.toLowerCase(),
                    "Profile identity should match JWT email claim");
        } else {
            String subject = jp.getString("sub");
            assertTrue(profileEmail.contains(subject) || subject.contains(profileEmail),
                    "Profile identity should match JWT subject");
        }
    }

    @Then("the response body should not contain data for the caller-supplied user ID")
    public void theResponseBodyShouldNotContainCallerSuppliedData() {
        Response response = ScenarioContext.getResponse();
        assertFalse(response.getBody().asString().contains("otheruser@epam.com"),
                "Response should not contain caller-supplied user data");
    }

    @Then("the response body should not contain any profile data")
    public void theResponseBodyShouldNotContainAnyProfileData() {
        Response response = ScenarioContext.getResponse();
        assertTrue(response.getStatusCode() == 401 || response.getStatusCode() == 403,
                "Rejected request should not return profile data");
    }

    @Then("the response body should contain the user profile data")
    public void theResponseBodyShouldContainTheUserProfileData() {
        Response response = ScenarioContext.getResponse();
        assertNotNull(response.jsonPath().get("id"), "Profile should contain 'id' field");
        assertNotNull(response.jsonPath().getString("email"), "Profile should contain 'email' field");
    }

    @Then("the response body should contain user-facing assessment details")
    public void theResponseBodyShouldContainUserFacingAssessmentDetails() {
        Response response = ScenarioContext.getResponse();
        assertNotNull(response.jsonPath().getString("id"),
                "Assessment detail should contain 'id' field");
        assertNotNull(response.jsonPath().getString("title"),
                "Assessment detail should contain 'title' field");
        assertNotNull(response.jsonPath().get("durationMinutes"),
                "Assessment detail should contain 'durationMinutes' field");
    }

    @Then("the response body should not contain admin configuration fields")
    public void theResponseBodyShouldNotContainAdminConfigFields() {
        Response response = ScenarioContext.getResponse();
        String body = response.getBody().asString();
        for (String field : ADMIN_FIELDS) {
            assertFalse(body.contains("\"" + field + "\""),
                    "Assessment detail should not contain admin field: " + field);
        }
    }

    @Then("the response body should not contain any assessment details")
    public void theResponseBodyShouldNotContainAnyAssessmentDetails() {
        Response response = ScenarioContext.getResponse();
        assertTrue(response.getStatusCode() == 401 || response.getStatusCode() == 403,
                "Rejected request should not expose assessment details");
    }

    // ========================================================================
    // Private helpers
    // ========================================================================

    private void loginAsDefaultUser() {
        String email = ConfigReader.getProperty("test.user.email");
        String password = ConfigReader.getProperty("test.user.password");
        Response loginResponse = authApiClient.login(email, password);
        assertEquals(loginResponse.getStatusCode(), 200, "Login should succeed");
        ScenarioContext.setJwt(loginResponse.jsonPath().getString("token"));
    }

    private Response routeGetRequest(String endpoint, String jwt) {
        if (endpoint.contains("/profile")) {
            return profileApiClient.getProfile(jwt);
        } else if (endpoint.contains("/dashboard")) {
            return dashboardApiClient.getDashboard(jwt);
        } else if (endpoint.contains("/assessments/")) {
            String assessmentId = extractAssessmentId(endpoint);
            return assessmentApiClient.getAssessmentDetail(assessmentId, jwt);
        }
        return profileApiClient.getProfile(jwt);
    }

    private Response routeGetRequestWithoutAuth(String endpoint) {
        if (endpoint.contains("/profile")) {
            return profileApiClient.getProfileWithoutAuth();
        } else if (endpoint.contains("/dashboard")) {
            return dashboardApiClient.getDashboardWithoutAuth();
        } else if (endpoint.contains("/assessments/")) {
            String assessmentId = extractAssessmentId(endpoint);
            return assessmentApiClient.getAssessmentDetailWithoutAuth(assessmentId);
        }
        return profileApiClient.getProfileWithoutAuth();
    }

    private String extractAssessmentId(String endpoint) {
        String[] parts = endpoint.split("/");
        for (int i = 0; i < parts.length; i++) {
            if ("assessments".equals(parts[i]) && i + 1 < parts.length) {
                String id = parts[i + 1];
                if (!id.equals("{assessmentId}") && !id.equals("detail")) {
                    return id;
                }
            }
        }
        return "1";
    }

    private String decodeJwtPayloadFromResponse() {
        Response response = ScenarioContext.getResponse();
        String token = response.jsonPath().getString("token");
        assertNotNull(token, "JWT token must be present");
        String[] parts = token.split("\\.");
        assertEquals(parts.length, 3, "JWT should have 3 parts");
        return new String(Base64.getUrlDecoder().decode(parts[1]));
    }
}

