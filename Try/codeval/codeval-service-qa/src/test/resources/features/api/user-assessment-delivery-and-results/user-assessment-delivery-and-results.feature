# Epic: User Assessment Delivery and Results
# Epic ID: EPMICMPCOD-263
# Stories: EPMICMPCOD-276 (7 API test cases) | EPMICMPCOD-277 (10 API test cases)
# Source: test-case-documentation-EPMICMPCOD-276.docx | test-case-documentation-EPMICMPCOD-277.docx
# API Endpoints:
#   GET /api/v1/dashboard               — Dashboard assessment summaries
#   GET /api/v1/profile                 — Authenticated user profile
#   GET /api/v1/assessments/{id}/detail — User-facing assessment detail (assigned users only)

Feature: User Assessment Delivery and Results
  As a System
  I want to return user-scoped dashboard summaries, profile data, and authorized assessment details
  So that authenticated users can see their assigned assessments and identity context without accessing unrelated data

  # ===============================================================
  # US EPMICMPCOD-276 — Serve User Dashboard Assessment Summaries
  # Endpoint: GET /api/v1/dashboard
  # Traceability:
  #   AC-1: Returns only the requesting user's assigned assessments + attempt statuses
  #   AC-2: Payload includes canStart / canResume / canReview state indicators per entry
  #   AC-3: Missing or invalid Bearer token → 401 before any data is resolved
  #   BR-1: Scoped strictly to the authenticated user identity
  #   BR-2: No admin authoring or assignment-management fields exposed
  # ===============================================================

  # TC-276-001 | AC-1 | Smoke/Sanity/Regression → @smoke
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-276 @TC-276-001 @feature:dashboard @smoke
  Scenario: TC-276-001 Authenticated user receives only their own assigned assessment summaries
    Given the authentication service is available
    And the client has a valid JWT for an authenticated user with assigned assessments
    When the client sends a GET request to "/api/v1/dashboard" with the valid JWT
    Then the response status should be 200
    And the response body should contain the user's assigned assessment summaries
    And the response body should contain prior attempt statuses for each assessment

  # TC-276-002 | AC-2 | Sanity/Regression → @sanity
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-276 @TC-276-002 @feature:dashboard @sanity
  Scenario: TC-276-002 Dashboard assessment entry exposes canStart canResume canReview state indicators
    Given the authentication service is available
    And the client has a valid JWT for a user with assessments in different states
    When the client sends a GET request to "/api/v1/dashboard" with the valid JWT
    Then the response status should be 200
    And each assessment entry should include a state indicator for start resume or review

  # TC-276-003 | AC-3 | Smoke/Sanity/Regression → @smoke
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-276 @TC-276-003 @feature:dashboard @smoke
  Scenario: TC-276-003 Dashboard request with missing Authorization header returns 401 and no assessment data
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/dashboard" without an Authorization header
    Then the response status should be 401
    And the response body should not contain any assessment data

  # TC-276-004 | AC-3 | Sanity/Regression → @sanity
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-276 @TC-276-004 @feature:dashboard @sanity
  Scenario: TC-276-004 Dashboard request with expired JWT returns 401 Unauthorized
    Given the authentication service is available
    And the client has an expired JWT
    When the client sends a GET request to "/api/v1/dashboard" with the expired JWT
    Then the response status should be 401
    And the response body should not contain any assessment data

  # TC-276-005 | BR-1 / AC-1 | Regression → @regression
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-276 @TC-276-005 @feature:dashboard @regression
  Scenario: TC-276-005 Cross-user data isolation — User A JWT returns no records belonging to User B
    Given the authentication service is available
    And "UserA" and "UserB" have different assessment assignments
    And the client has a valid JWT for "UserA"
    When the client sends a GET request to "/api/v1/dashboard" with UserA JWT
    Then the response status should be 200
    And the response body should not contain any assessments assigned to "UserB"

  # TC-276-006 | BR-2 | Regression → @regression
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-276 @TC-276-006 @feature:dashboard @regression
  Scenario: TC-276-006 Admin authoring and assignment-management fields are absent from dashboard payload
    Given the authentication service is available
    And the client has a valid JWT for an authenticated user with assigned assessments
    When the client sends a GET request to "/api/v1/dashboard" with the valid JWT
    Then the response status should be 200
    And the response body should not contain admin authoring fields
    And the response body should not contain assignment management fields

  # TC-276-007 | AC-1 / AC-3 | Regression → @regression
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-276 @TC-276-007 @feature:dashboard @regression
  Scenario: TC-276-007 Regression — existing profile endpoint unaffected by dashboard service changes
    Given the authentication service is available
    And the client has a valid JWT for an authenticated user
    When the client sends a GET request to "/api/v1/profile" with the valid JWT
    Then the response status should be 200
    And the response body should contain user profile data

  # ===============================================================
  # US EPMICMPCOD-277 — Return Profile and Authorized Assessment Details
  # Endpoints:
  #   GET /api/v1/profile
  #   GET /api/v1/assessments/{assessmentId}/detail
  # Traceability:
  #   AC-1: Profile returns data for token identity only
  #   AC-2: Assessment detail for assigned assessment → 200 with user-facing payload
  #   AC-3: Assessment not assigned to requesting user → 403 no payload
  #   BR-1: Profile resolved from Bearer token, not caller-supplied user ID
  #   BR-2: Assessment detail excludes admin configuration fields
  # ===============================================================

  # TC-277-001 | AC-1 / BR-1 | Smoke/Sanity/Regression → @smoke
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-277 @TC-277-001 @feature:profile @smoke
  Scenario: TC-277-001 Profile endpoint returns authenticated user profile data based on token identity
    Given the authentication service is available
    And the client has a valid JWT for user "testuser@epam.com"
    When the client sends a GET request to "/api/v1/profile" with the valid JWT
    Then the response status should be 200
    And the response body should contain profile data for "testuser@epam.com"
    And the profile identity should match the JWT token subject

  # TC-277-002 | AC-1 | Sanity/Regression → @sanity
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-277 @TC-277-002 @feature:profile @sanity
  Scenario: TC-277-002 Token identity resolves correct user — User A JWT returns User A profile only
    Given the authentication service is available
    And the client has a valid JWT for user "usera@epam.com"
    When the client sends a GET request to "/api/v1/profile" with the valid JWT
    Then the response status should be 200
    And the response body should contain profile data for "usera@epam.com"

  # TC-277-003 | BR-1 / AC-1 | Regression → @regression
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-277 @TC-277-003 @feature:profile @regression
  Scenario: TC-277-003 Profile endpoint ignores caller-supplied user identifier and resolves from token
    Given the authentication service is available
    And the client has a valid JWT for user "testuser@epam.com"
    When the client sends a GET request to "/api/v1/profile" with the valid JWT and a query parameter "userId" set to a different user
    Then the response status should be 200
    And the response body should contain profile data for "testuser@epam.com" only
    And the response body should not contain data for the caller-supplied user ID

  # TC-277-004 | AC-1 | Sanity/Regression → @sanity
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-277 @TC-277-004 @feature:profile @sanity
  Scenario: TC-277-004 Profile endpoint with missing Authorization header returns 401 Unauthorized
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/profile" without an Authorization header
    Then the response status should be 401
    And the response body should not contain any profile data

  # TC-277-005 | AC-2 | Smoke/Sanity/Regression → @smoke
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-277 @TC-277-005 @feature:assessment-detail @smoke
  Scenario: TC-277-005 Authorized user accesses assigned assessment and receives user-facing details
    Given the authentication service is available
    And the client has a valid JWT for a user with an assigned assessment
    When the client sends a GET request to "/api/v1/assessments/{assessmentId}/detail" for the assigned assessment with the valid JWT
    Then the response status should be 200
    And the response body should contain user-facing assessment details

  # TC-277-006 | AC-3 | Smoke/Sanity/Regression → @sanity (2 smokes already assigned above)
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-277 @TC-277-006 @feature:assessment-detail @sanity
  Scenario: TC-277-006 User requests assessment not assigned to them receives 403 Forbidden with no payload
    Given the authentication service is available
    And the client has a valid JWT for a user with an assigned assessment
    And an assessment exists that is not assigned to the authenticated user
    When the client sends a GET request to "/api/v1/assessments/{assessmentId}/detail" for the unassigned assessment with the valid JWT
    Then the response status should be 403
    And the response body should not contain any assessment details

  # TC-277-007 | AC-2 / AC-3 | Regression → @regression
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-277 @TC-277-007 @feature:assessment-detail @regression
  Scenario: TC-277-007 Non-existent assessment ID returns 404 Not Found
    Given the authentication service is available
    And the client has a valid JWT for an authenticated user
    When the client sends a GET request to "/api/v1/assessments/99999/detail" with the valid JWT
    Then the response status should be 404

  # TC-277-008 | BR-2 / AC-2 | Regression → @regression
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-277 @TC-277-008 @feature:assessment-detail @regression
  Scenario: TC-277-008 Admin configuration fields are absent from user-facing assessment detail response
    Given the authentication service is available
    And the client has a valid JWT for a user with an assigned assessment
    When the client sends a GET request to "/api/v1/assessments/{assessmentId}/detail" for the assigned assessment with the valid JWT
    Then the response status should be 200
    And the response body should not contain admin configuration fields

  # TC-277-009 | AC-1 | Sanity/Regression → @regression (3 sanity already met)
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-277 @TC-277-009 @feature:assessment-detail @regression
  Scenario: TC-277-009 Assessment detail endpoint with missing Authorization header returns 401 Unauthorized
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/assessments/{assessmentId}/detail" without an Authorization header
    Then the response status should be 401

  # TC-277-010 | AC-1 / AC-2 | Regression → @regression
  @UserAssessmentDeliveryAndResults @US-EPMICMPCOD-277 @TC-277-010 @feature:profile @regression
  Scenario: TC-277-010 Regression — profile and assessment detail endpoints unaffected by authorization changes
    Given the authentication service is available
    And the client has a valid JWT for an authenticated user
    When the client sends a GET request to "/api/v1/profile" with the valid JWT
    Then the response status should be 200
    And the response body should contain user profile data
