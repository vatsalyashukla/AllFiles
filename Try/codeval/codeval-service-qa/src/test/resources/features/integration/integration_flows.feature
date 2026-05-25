# Integration Flows - Cross-Epic Scenarios
# Active Epics: AuthenticationAndAccessControl, UserAssessmentDeliveryAndResults
# Stories in scope: EPMICMPCOD-269, EPMICMPCOD-268, EPMICMPCOD-276, EPMICMPCOD-277
# Note: EPMICMPCOD-267 (Password Recovery) is NOT in scope â€” TC-INT-003 excluded.

Feature: Integration Flows
  As a System
  I want to verify cross-epic workflows between Authentication and User Assessment Delivery
  So that end-to-end user journeys spanning authentication and assessment access work correctly

  # ---------------------------------------------------------------
  # Cross-Epic: Authentication (EPMICMPCOD-269) -> Dashboard (EPMICMPCOD-276)
  # ---------------------------------------------------------------

  @AuthenticationAndAccessControl @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-269 @US-EPMICMPCOD-276 @TC-INT-001 @feature:integration @smoke @integration
  Scenario: Login with valid EPAM credentials then access user dashboard returns assessments
    Given the authentication service is available
    When the client logs in via "/api/v1/auth/login" with valid EPAM credentials
    Then the response status should be 200
    And the client stores the returned JWT
    When the client sends a GET request to "/api/v1/dashboard" with the stored JWT
    Then the response status should be 200
    And the response body should contain the user's assigned assessment summaries

  # ---------------------------------------------------------------
  # Cross-Epic: Authentication (EPMICMPCOD-269) -> Profile -> Assessment Detail (EPMICMPCOD-277)
  # ---------------------------------------------------------------

  @AuthenticationAndAccessControl @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-269 @US-EPMICMPCOD-277 @TC-INT-002 @feature:integration @sanity @integration
  Scenario: Login then retrieve profile and access assigned assessment detail
    Given the authentication service is available
    When the client logs in via "/api/v1/auth/login" with valid EPAM credentials
    And the client stores the returned JWT
    And the client sends a GET request to "/api/v1/profile" with the stored JWT
    Then the response status should be 200
    And the response body should contain the user profile data
    When the client sends a GET request to "/api/v1/assessments/{assessmentId}/detail" for an assigned assessment with the stored JWT
    Then the response status should be 200
    And the response body should contain user-facing assessment details

  # ---------------------------------------------------------------
  # Cross-Epic: Role Authorization (EPMICMPCOD-268) -> Assessment Access Control (EPMICMPCOD-277)
  # ---------------------------------------------------------------

  @AuthenticationAndAccessControl @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-268 @US-EPMICMPCOD-277 @TC-INT-003 @feature:integration @regression @integration
  Scenario: Expired JWT rejected on both authentication and assessment routes consistently
    Given the authentication service is available
    And the client has an expired JWT
    When the client sends a GET request to "/api/v1/profile" with the expired JWT
    Then the response status should be 401
    When the client sends a GET request to "/api/v1/dashboard" with the expired JWT
    Then the response status should be 401
    When the client sends a GET request to "/api/v1/assessments/{assessmentId}/detail" with the expired JWT
    Then the response status should be 401
