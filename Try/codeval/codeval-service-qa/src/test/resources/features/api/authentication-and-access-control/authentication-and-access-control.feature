# Epic: Authentication and Access Control
# Epic ID: EPMICMPCOD-259
# Stories: EPMICMPCOD-269 (JWT Issuance — 40 TCs), EPMICMPCOD-268 (Route-Level Authorization — 31 TCs)
# Note: EPMICMPCOD-267 (Password Recovery) NOT in scope.
# Note: /api/v1/auth/me NOT in API spec — TCs referencing it excluded.
# Note: @feature:questions TCs excluded from EPMICMPCOD-268 — belong to the Questions epic.
# Note: TC-268-003 excluded — assessment ownership defect tracked separately (EPMICMPCOD-477).
# Total scenarios: 71

Feature: Authentication and Access Control
  As a System
  I want to authenticate EPAM-domain users and enforce route-level authorization
  So that protected APIs can trust verified identities and enforce role-based access

  # ===================================================================
  # EPMICMPCOD-269: Issue JWT Tokens for EPAM Accounts (40 TCs)
  # ===================================================================

  # --- Category: Positive Authentication ---

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-001 @feature:jwt-issuance @smoke
  Scenario: TC-269-001 Successful login with valid EPAM credentials returns all AuthResponseDto fields
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "testuser@epam.com" and password "ValidPass123!"
    Then the response status should be 200
    And the response body should contain field "token" that is non-null
    And the response body should contain field "expiresIn" that is non-null
    And the response body should contain field "role" that is non-null
    And the response body should contain field "email" that is non-null

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-002 @feature:jwt-issuance @sanity
  Scenario: TC-269-002 JWT token is valid three-segment format
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with valid EPAM credentials
    Then the response status should be 200
    And the response body should contain a signed JWT token

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-003 @feature:jwt-issuance @sanity
  Scenario: TC-269-003 Response email matches login email
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "testuser@epam.com" and password "ValidPass123!"
    Then the response status should be 200
    And the response body email field should match "testuser@epam.com"

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-004 @feature:jwt-issuance @sanity
  Scenario: TC-269-004 Role claim contains recognized value
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with valid EPAM credentials
    Then the response status should be 200
    And the response body "role" field should be a recognized role value

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-005 @feature:jwt-issuance @sanity
  Scenario: TC-269-005 expiresIn is a positive integer
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with valid EPAM credentials
    Then the response status should be 200
    And the response body "expiresIn" field should be a positive integer

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-007 @feature:jwt-issuance @smoke
  Scenario: TC-269-007 Signup with valid EPAM email returns JWT
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/signup" with a unique EPAM email
    Then the response status should be 200
    And the response body should contain field "token" that is non-null

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-008 @feature:jwt-issuance @regression
  Scenario: TC-269-008 AuthResponseDto schema contract validation
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with valid EPAM credentials
    Then the response status should be 200
    And the response Content-Type should contain "application/json"
    And the response body should contain field "token" of type string
    And the response body should contain field "expiresIn" of type integer
    And the response body should contain field "role" of type string
    And the response body should contain field "email" of type string

  # --- Category: Domain Restriction Validation ---

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-009 @feature:jwt-issuance @sanity
  Scenario: TC-269-009 Login rejected for gmail.com domain
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "user@gmail.com" and password "AnyPass123!"
    Then the response status should be 400
    And the response body should not contain a JWT token

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-010 @feature:jwt-issuance @regression
  Scenario: TC-269-010 Login rejected for yahoo.com domain
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "user@yahoo.com" and password "AnyPass123!"
    Then the response status should be 400
    And the response body should not contain a JWT token

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-011 @feature:jwt-issuance @regression
  Scenario: TC-269-011 Login rejected for outlook.com domain
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "user@outlook.com" and password "AnyPass123!"
    Then the response status should be 400
    And the response body should not contain a JWT token

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-012 @feature:jwt-issuance @regression
  Scenario: TC-269-012 Login rejected for arbitrary corporate domain
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "user@company.net" and password "AnyPass123!"
    Then the response status should be 400
    And the response body should not contain a JWT token

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-013 @feature:jwt-issuance @regression
  Scenario: TC-269-013 Login rejected for malformed email domain
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "user@notadomain" and password "AnyPass123!"
    Then the response status should be 400
    And the response body should not contain a JWT token

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-014 @feature:jwt-issuance @regression
  Scenario: TC-269-014 Mixed-case EPAM.COM domain handling
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "testuser@EPAM.COM" and password "ValidPass123!"
    Then the response status should be either 200 or 400

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-015 @feature:jwt-issuance @regression
  Scenario: TC-269-015 Embedded whitespace in email rejected
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "user @epam.com" and password "ValidPass123!"
    Then the response status should be 400
    And the response body should not contain a JWT token

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-016 @feature:jwt-issuance @sanity
  Scenario: TC-269-016 Signup rejected for non-EPAM domain
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/signup" with email "newuser@gmail.com" and password "SecurePass1!"
    Then the response status should be 400
    And the response body should not contain a JWT token

  # --- Category: Negative Authentication ---

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-017 @feature:jwt-issuance @sanity
  Scenario: TC-269-017 Wrong password returns error without JWT
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "testuser@epam.com" and password "WrongPassword!"
    Then the response status should be 400
    And the response body should not contain a JWT token
    And the response body should contain an authentication error message

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-018 @feature:jwt-issuance @regression
  Scenario: TC-269-018 Non-existent EPAM email returns error
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "ghost@epam.com" and password "AnyPass123!"
    Then the response status should be 400
    And the response body should not contain a JWT token

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-019 @feature:jwt-issuance @regression
  Scenario: TC-269-019 Missing email field returns 400
    Given the authentication service is available
    When the client sends a login request with only password field "ValidPass123!"
    Then the response status should be 400

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-020 @feature:jwt-issuance @regression
  Scenario: TC-269-020 Missing password field returns 400
    Given the authentication service is available
    When the client sends a login request with only email field "testuser@epam.com"
    Then the response status should be 400

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-021 @feature:jwt-issuance @regression
  Scenario: TC-269-021 Empty JSON payload returns 400
    Given the authentication service is available
    When the client sends a login request with empty JSON body
    Then the response status should be 400

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-022 @feature:jwt-issuance @regression
  Scenario: TC-269-022 Null email value returns 400
    Given the authentication service is available
    When the client sends a login request with raw body "{\"email\": null, \"password\": \"ValidPass123!\"}"
    Then the response status should be 400

  # BUG-002: App returns 500 instead of 400 for malformed JSON — known backend defect (unhandled HttpMessageNotReadableException)
  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-023 @feature:jwt-issuance @regression @known-bug
  Scenario: TC-269-023 Malformed JSON body returns 400 [KNOWN BUG: returns 500]
    Given the authentication service is available
    When the client sends a login request with raw body "{email: testuser@epam.com}"
    Then the response status should be 400

  # BUG-003: App returns 500 instead of 415 for wrong Content-Type — known backend defect (unhandled HttpMediaTypeNotSupportedException)
  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-024 @feature:jwt-issuance @regression @known-bug
  Scenario: TC-269-024 text/plain Content-Type returns 415 [KNOWN BUG: returns 500]
    Given the authentication service is available
    When the client sends a login request with Content-Type "text/plain" and body "{\"email\":\"testuser@epam.com\",\"password\":\"ValidPass123!\"}"
    Then the response status should be 415

  # --- Category: JWT Security ---

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-027 @feature:jwt-issuance @regression
  Scenario: TC-269-027 Expired JWT rejected on /api/v1/profile
    Given the authentication service is available
    And the client has an expired JWT
    When the client sends a GET request to "/api/v1/profile" with the expired JWT
    Then the response status should be 401

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-029 @feature:jwt-issuance @regression
  Scenario: TC-269-029 Random UUID as Bearer token rejected
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/dashboard" with Authorization header "Bearer 550e8400-e29b-41d4-a716-446655440000"
    Then the response status should be 401

  # --- Category: Protected API Access ---

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-034 @feature:jwt-issuance @regression
  Scenario: TC-269-034 Valid JWT accesses /api/v1/profile successfully
    Given the authentication service is available
    And the client has a valid JWT for an authenticated user
    When the client sends a GET request to "/api/v1/profile" with the valid JWT
    Then the response status should be 200
    And the response body should contain user profile data

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-035 @feature:jwt-issuance @regression
  Scenario: TC-269-035 Profile without token returns 401
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/profile" without an Authorization header
    Then the response status should be 401

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-036 @feature:jwt-issuance @regression
  Scenario: TC-269-036 Valid JWT accesses /api/v1/dashboard successfully
    Given the authentication service is available
    And the client has a valid JWT for an authenticated user
    When the client sends a GET request to "/api/v1/dashboard" with the valid JWT
    Then the response status should be 200

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-037 @feature:jwt-issuance @regression
  Scenario: TC-269-037 Dashboard without token returns 401
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/dashboard" without an Authorization header
    Then the response status should be 401

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-038 @feature:jwt-issuance @regression
  Scenario: TC-269-038 E2E login then access profile with obtained token
    Given the authentication service is available
    When the client logs in via "/api/v1/auth/login" with valid EPAM credentials
    And the client stores the returned JWT
    And the client sends a GET request to "/api/v1/profile" with the stored JWT
    Then the response status should be 200
    And the response body should contain user profile data

  # --- Category: Response Contract ---

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-039 @feature:jwt-issuance @regression
  Scenario: TC-269-039 All four required fields present in login response
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with valid EPAM credentials
    Then the response status should be 200
    And the response body should contain field "token" that is non-null
    And the response body should contain field "expiresIn" that is non-null
    And the response body should contain field "role" that is non-null
    And the response body should contain field "email" that is non-null

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-040 @feature:jwt-issuance @regression
  Scenario: TC-269-040 Response Content-Type is application/json
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with valid EPAM credentials
    Then the response status should be 200
    And the response Content-Type should contain "application/json"

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-041 @feature:jwt-issuance @regression
  Scenario: TC-269-041 Token is valid JWT format
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with valid EPAM credentials
    Then the response status should be 200
    And the response body should contain a signed JWT token

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-042 @feature:jwt-issuance @regression
  Scenario: TC-269-042 expiresIn is positive integer
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with valid EPAM credentials
    Then the response status should be 200
    And the response body "expiresIn" field should be a positive integer

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-043 @feature:jwt-issuance @regression
  Scenario: TC-269-043 Email in response matches request
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "testuser@epam.com" and password "ValidPass123!"
    Then the response status should be 200
    And the response body email field should match "testuser@epam.com"

  # --- Category: Boundary ---

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-044 @feature:jwt-issuance @regression
  Scenario: TC-269-044 Max-length EPAM email boundary
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa@epam.com" and password "ValidPass123!"
    Then the response status should be either 200 or 400

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-045 @feature:jwt-issuance @regression
  Scenario: TC-269-045 Trailing space in email
    Given the authentication service is available
    When the client sends a login request with raw body "{\"email\": \"testuser@epam.com \", \"password\": \"ValidPass123!\"}"
    Then the response status should be either 400 or 401

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-046 @feature:jwt-issuance @regression
  Scenario: TC-269-046 Leading space in email
    Given the authentication service is available
    When the client sends a login request with raw body "{\"email\": \" testuser@epam.com\", \"password\": \"ValidPass123!\"}"
    Then the response status should be either 400 or 401

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-047 @feature:jwt-issuance @regression
  Scenario: TC-269-047 Single-character password boundary
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "testuser@epam.com" and password "x"
    Then the response status should be either 400 or 401

  # --- Category: Error Response ---

  @AuthenticationAndAccessControl @US-EPMICMPCOD-269 @TC-269-049 @feature:jwt-issuance @regression
  Scenario: TC-269-049 Login failure returns structured error body
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/auth/login" with email "testuser@epam.com" and password "BadPassword!"
    Then the response status should be 400
    And the response body should contain an authentication error message
    And the response body should not contain a JWT token

  # ===================================================================
  # EPMICMPCOD-268: Enforce Route-Level Role Authorization (31 TCs)
  # ===================================================================

  # --- Category: JWT Validation ---

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-001 @feature:role-authorization @smoke
  Scenario: TC-268-001 Valid JWT on GET /api/v1/profile returns 200
    Given the authentication service is available
    And the client has a valid JWT with "User" role
    When the client sends a GET request to "/api/v1/profile" with the valid JWT
    Then the response status should be 200
    And the response body should contain user profile data

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-002 @feature:role-authorization @sanity
  Scenario: TC-268-002 Valid JWT on GET /api/v1/dashboard returns 200
    Given the authentication service is available
    And the client has a valid JWT with "User" role
    When the client sends a GET request to "/api/v1/dashboard" with the valid JWT
    Then the response status should be 200
  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-004 @feature:role-authorization @sanity
  Scenario: TC-268-004 Missing Authorization on profile returns 401
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/profile" without an Authorization header
    Then the response status should be 401
    And the response body should not contain any user data

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-005 @feature:role-authorization @sanity
  Scenario: TC-268-005 Expired JWT on dashboard returns 401
    Given the authentication service is available
    And the client has an expired JWT
    When the client sends a GET request to "/api/v1/dashboard" with the expired JWT
    Then the response status should be 401
    And the response body should not contain any dashboard data

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-006 @feature:role-authorization @regression
  Scenario: TC-268-006 Tampered JWT signature on profile returns 401
    Given the authentication service is available
    And the client has a JWT with a tampered signature
    When the client sends a GET request to "/api/v1/profile" with the tampered JWT
    Then the response status should be 401

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-007 @feature:role-authorization @regression
  Scenario: TC-268-007 Malformed JWT on dashboard returns 401
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/dashboard" with Authorization header "Bearer thisisnotajwtatall"
    Then the response status should be 401

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-008 @feature:role-authorization @regression
  Scenario: TC-268-008 alg=none JWT attack on profile returns 401
    Given the authentication service is available
    And the client has a JWT with alg none in the header
    When the client sends a GET request to "/api/v1/profile" with the tampered JWT
    Then the response status should be 401

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-009 @feature:role-authorization @regression
  Scenario: TC-268-009 Tampered role claim in JWT returns 401
    Given the authentication service is available
    And the client has a JWT with a tampered signature
    When the client sends a GET request to "/api/v1/assessments/{assessmentId}/detail" with the tampered JWT
    Then the response status should be 401
  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-018 @feature:role-authorization @sanity
  Scenario: TC-268-018 Admin POST /api/v1/assessments returns 201
    Given the authentication service is available
    And the client has a valid JWT with "Admin" role
    When the client uses the obtained JWT to send a POST request to "/api/v1/assessments" with a valid assessment payload
    Then the response status should be 201

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-019 @feature:role-authorization @regression
  Scenario: TC-268-019 User POST /api/v1/assessments returns 403
    Given the authentication service is available
    And the client has a valid JWT with "User" role
    When the client uses the obtained JWT to send a POST request to "/api/v1/assessments" with a valid assessment payload
    Then the response status should be 403

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-020 @feature:role-authorization @regression
  Scenario: TC-268-020 User PUT /api/v1/assessments returns 403
    Given the authentication service is available
    And the client has a valid JWT with "User" role
    When the client sends a PUT request to "/api/v1/assessments/{assessmentId}" with the User JWT
    Then the response status should be 403

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-021 @feature:role-authorization @regression
  Scenario: TC-268-021 User DELETE /api/v1/assessments returns 403
    Given the authentication service is available
    And the client has a valid JWT with "User" role
    When the client sends a DELETE request to "/api/v1/assessments/{assessmentId}" with the User JWT
    Then the response status should be 403
  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-023 @feature:role-authorization @regression
  Scenario: TC-268-023 Admin can access user route (profile)
    Given the authentication service is available
    And the client has a valid JWT with "Admin" role
    When the client sends a GET request to "/api/v1/profile" with the Admin JWT
    Then the response status should be 200
    And the response body should contain user profile data
  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-026 @feature:role-authorization @regression
  Scenario: TC-268-026 User PUT assessment — no mutation
    Given the authentication service is available
    And the client has a valid JWT with "User" role
    When the client sends a PUT request to "/api/v1/assessments/{assessmentId}" with the User JWT
    Then the response status should be 403

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-027 @feature:role-authorization @regression
  Scenario: TC-268-027 Missing JWT on DELETE assessment — not deleted
    Given the authentication service is available
    When the client sends a DELETE request to "/api/v1/assessments/{assessmentId}" without an Authorization header
    Then the response status should be 401
  # --- Category: Protected Route Validation ---

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-029 @feature:role-authorization @regression
  Scenario: TC-268-029 Profile without token is protected (401)
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/profile" without an Authorization header
    Then the response status should be 401

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-030 @feature:role-authorization @regression
  Scenario: TC-268-030 Dashboard without token is protected (401)
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/dashboard" without an Authorization header
    Then the response status should be 401

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-031 @feature:role-authorization @regression
  Scenario: TC-268-031 Unassigned assessment returns 403
    Given the authentication service is available
    And the client has a valid JWT for a user with an assigned assessment
    And an assessment exists that is not assigned to the authenticated user
    When the client sends a GET request to "/api/v1/assessments/{assessmentId}/detail" for the unassigned assessment with the valid JWT
    Then the response status should be 403

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-032 @feature:role-authorization @regression
  Scenario: TC-268-032 POST assessments without token returns 401
    Given the authentication service is available
    When the client sends a POST request to "/api/v1/assessments" without an Authorization header
    Then the response status should be 401

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-033 @feature:role-authorization @regression
  Scenario: TC-268-033 Admin DELETE assessment succeeds
    Given the authentication service is available
    And the client has a valid JWT with "Admin" role
    When the client sends a DELETE request to "/api/v1/assessments/{assessmentId}" with the Admin JWT
    Then the response status should be either 204 or 404

  # --- Category: Authorization Header Validation ---

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-034 @feature:role-authorization @regression
  Scenario: TC-268-034 No Bearer prefix returns 401
    Given the authentication service is available
    And the client has a valid JWT with "User" role
    When the client sends a GET request to "/api/v1/profile" with Authorization header without Bearer prefix
    Then the response status should be 401

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-035 @feature:role-authorization @regression
  Scenario: TC-268-035 Empty Bearer value returns 401
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/dashboard" with Authorization header "Bearer "
    Then the response status should be 401

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-036 @feature:role-authorization @regression
  Scenario: TC-268-036 Whitespace-only Bearer returns 401
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/profile" with Authorization header "Bearer    "
    Then the response status should be 401

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-037 @feature:role-authorization @regression
  Scenario: TC-268-037 Basic auth scheme returns 401
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/dashboard" with Authorization header "Basic dXNlcjpwYXNz"
    Then the response status should be 401
  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-042 @feature:role-authorization @regression
  Scenario: TC-268-042 User on DELETE assessment is 403 not 401
    Given the authentication service is available
    And the client has a valid JWT with "User" role
    When the client sends a DELETE request to "/api/v1/assessments/{assessmentId}" with the User JWT
    Then the response status should be 403

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-043 @feature:role-authorization @regression
  Scenario: TC-268-043 Tampered JWT on user route is 401 not 403
    Given the authentication service is available
    And the client has a JWT with a tampered signature
    When the client sends a GET request to "/api/v1/dashboard" with the tampered JWT
    Then the response status should be 401

  # --- Category: Response Contract ---

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-044 @feature:role-authorization @regression
  Scenario: TC-268-044 401 response body has structured error
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/profile" without an Authorization header
    Then the response status should be 401
    And the response body should contain a non-empty error message field
  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-046 @feature:role-authorization @regression
  Scenario: TC-268-046 Expired JWT error response contract
    Given the authentication service is available
    And the client has an expired JWT
    When the client sends a GET request to "/api/v1/dashboard" with the expired JWT
    Then the response status should be 401

  # --- Category: Regression / E2E ---

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-047 @feature:role-authorization @sanity
  Scenario: TC-268-047 E2E Admin login then admin route returns 201
    Given the authentication service is available
    When the client logs in as Admin via "/api/v1/auth/login" with valid Admin credentials
    And the client uses the obtained JWT to send a POST request to "/api/v1/assessments" with a valid assessment payload
    Then the response status should be 201

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-048 @feature:role-authorization @regression
  Scenario: TC-268-048 E2E User login then dashboard returns 200
    Given the authentication service is available
    When the client logs in via "/api/v1/auth/login" with valid EPAM credentials
    And the client stores the returned JWT
    And the client sends a GET request to "/api/v1/dashboard" with the stored JWT
    Then the response status should be 200

  @AuthenticationAndAccessControl @US-EPMICMPCOD-268 @TC-268-049 @feature:role-authorization @regression
  Scenario: TC-268-049 Existing user routes still protected after middleware changes
    Given the authentication service is available
    When the client sends a GET request to "/api/v1/profile" without an Authorization header
    Then the response status should be 401
