@ai-question-generation @api @regression
Feature: AI-Based Question Generation
  As a System
  I want to validate attributes and invoke AI Model 1
  So that a complete question package is generated

  # --- Equivalence Partitioning ---
  @smoke @critical-path @TC-AIQG-EP-001
  Scenario: Generate question with all valid attributes
    Given the system is running
    When I submit a generation request with topic "Arrays", sub-topic "Sorting", difficulty "Medium", and test case count 5
    Then AI Model 1 should be invoked
    And the response should contain a problem statement, sample solution code, and initial test cases

  @critical-path @negative @TC-AIQG-EP-002
  Scenario: Reject generation when sub-topic is missing
    Given the system is running
    When I submit a generation request with topic "Arrays", sub-topic "", difficulty "Medium", and test case count 5
    Then the system should return a validation error indicating "sub-topic is required"
    And AI Model 1 should not be invoked

  @critical-path @negative @TC-AIQG-EP-003
  Scenario: Reject generation when all attributes are missing
    Given the system is running
    When I submit a generation request with all attributes missing
    Then the system should return a validation error listing all missing required fields
    And AI Model 1 should not be invoked

  @critical-path @TC-AIQG-EP-004
  Scenario: Preserve difficulty level in generated package
    Given the system is running
    When I submit a generation request with topic "Graph Theory", sub-topic "BFS", difficulty "Hard", and test case count 10
    Then the generated question package should preserve difficulty "Hard"
    And the problem statement should align with "Graph Theory" and "BFS"

  @negative @TC-AIQG-EP-005
  Scenario: Reject invalid difficulty level
    Given the system is running
    When I submit a generation request with topic "Arrays", sub-topic "Sorting", difficulty "InvalidLevel", and test case count 5
    Then the system should return a validation error for invalid difficulty level

  @TC-AIQG-EP-006
  Scenario: Accept optional custom input alongside required attributes
    Given the system is running
    When I submit a generation request with topic "Strings", sub-topic "Parsing", difficulty "Easy", test case count 3, and custom input "Focus on regex"
    Then the system should accept the request
    And AI Model 1 should be invoked

  # --- Boundary Value Analysis ---
  @critical-path @boundary @TC-AIQG-BVA-001
  Scenario: Generate with minimum test case count
    Given the system is running
    When I submit a generation request with topic "Arrays", sub-topic "Sorting", difficulty "Easy", and test case count 1
    Then AI Model 1 should generate a question package with exactly 1 test case

  @boundary @negative @TC-AIQG-BVA-002
  Scenario: Reject test case count of zero
    Given the system is running
    When I submit a generation request with topic "Arrays", sub-topic "Sorting", difficulty "Easy", and test case count 0
    Then the system should return a validation error "test case count must be at least 1"

  @boundary @TC-AIQG-BVA-003
  Scenario: Generate with maximum test case count
    Given the system is running
    When I submit a generation request with topic "Arrays", sub-topic "Sorting", difficulty "Easy", and test case count 50
    Then AI Model 1 should generate a question package with up to 50 test cases

  @boundary @negative @TC-AIQG-BVA-004
  Scenario: Reject test case count above maximum
    Given the system is running
    When I submit a generation request with topic "Arrays", sub-topic "Sorting", difficulty "Easy", and test case count 51
    Then the system should return a validation error "test case count exceeds maximum of 50"

  @boundary @TC-AIQG-BVA-005
  Scenario: Accept minimum length topic
    Given the system is running
    When I submit a generation request with topic "A", sub-topic "Sorting", difficulty "Easy", and test case count 5
    Then the system should accept the request and invoke AI Model 1

  @boundary @TC-AIQG-BVA-006
  Scenario: Handle maximum length topic
    Given the system is running
    When I submit a generation request with a topic of 200 characters
    Then the system should accept or reject based on length limit without crash

  # --- Decision Table ---
  @critical-path @TC-AIQG-DT-001
  Scenario: All four attributes valid - Model 1 invoked
    Given the system is running
    When I submit a generation request with all four required attributes valid
    Then validation should pass
    And AI Model 1 should be invoked and return a question package

  @critical-path @negative @TC-AIQG-DT-002
  Scenario: Missing topic - validation fails
    Given the system is running
    When I submit a generation request with topic missing, sub-topic "Sorting", difficulty "Easy", and test case count 5
    Then validation should fail with error "topic is required"
    And AI Model 1 should not be invoked

  @negative @TC-AIQG-DT-003
  Scenario: Missing sub-topic - validation fails
    Given the system is running
    When I submit a generation request with topic "Arrays", sub-topic missing, difficulty "Medium", and test case count 5
    Then validation should fail with error "sub-topic is required"
    And AI Model 1 should not be invoked

  @negative @TC-AIQG-DT-004
  Scenario: Missing difficulty - validation fails
    Given the system is running
    When I submit a generation request with topic "Arrays", sub-topic "Sorting", difficulty missing, and test case count 5
    Then validation should fail
    And AI Model 1 should not be invoked

  @negative @TC-AIQG-DT-005
  Scenario: All attributes missing - lists all errors
    Given the system is running
    When I submit a generation request with all attributes missing
    Then validation should fail listing all 4 missing fields
    And AI Model 1 should not be invoked

  # --- State Transition ---
  @critical-path @TC-AIQG-ST-001
  Scenario: State transitions from Idle to Model 1 Complete
    Given the system is idle with no generation in progress
    When I submit a valid generation request
    Then the system should transition through states "Idle", "Validating", "Invoking Model 1", "Model 1 Complete"

  @negative @TC-AIQG-ST-002
  Scenario: State transitions to Validation Failed on invalid input
    Given the system is in Validating state
    When I submit a request with invalid attributes
    Then the system should transition to "Validation Failed"
    And should not proceed to "Invoking Model 1"

  @TC-AIQG-ST-003
  Scenario: Model 1 error prevents Model 2 and 3 dispatch
    Given AI Model 1 has returned an error
    Then the system should transition to "Generation Failed"
    And Models 2 and 3 should not be dispatched

  # --- Error Guessing ---
  @security @TC-AIQG-EG-001
  Scenario: SQL injection in topic field is rejected
    Given the system is running
    When I submit a generation request with topic "'; DROP TABLE questions;--"
    Then the system should sanitize input or return a validation error
    And no SQL injection should be executed

  @TC-AIQG-EG-002
  Scenario: Model 1 timeout returns appropriate error
    Given the system is running and AI Model 1 is slow
    When I submit a valid generation request
    And Model 1 takes longer than the configured timeout
    Then the system should return a timeout error

  @TC-AIQG-EG-003
  Scenario: Concurrent identical requests processed independently
    Given the system is running
    When I submit two identical generation requests simultaneously
    Then both requests should be processed independently without data corruption

  @TC-AIQG-EG-004
  Scenario: Malformed Model 1 response detected and reported
    Given the system is running
    When I submit a valid request and Model 1 returns malformed JSON
    Then the system should detect the malformed response and return a structured error

  @TC-AIQG-EG-005
  Scenario: Unicode characters in topic handled gracefully
    Given the system is running
    When I submit a generation request with topic "数据结构"
    Then the system should handle Unicode input gracefully

  @security @TC-AIQG-EG-006
  Scenario: XSS payload in sub-topic is sanitized
    Given the system is running
    When I submit a generation request with sub-topic "<script>alert(1)</script>"
    Then the system should sanitize the input

  # --- Use Case ---
  @smoke @critical-path @TC-AIQG-UC-001
  Scenario: End-to-end AI question generation flow
    Given the admin has logged in and the system is operational
    When the admin selects "Generate Question"
    And enters topic "Dynamic Programming", sub-topic "Memoization", difficulty "Hard", and test case count 8
    And submits the request
    Then the system should validate attributes
    And inject attributes into the prompt template
    And invoke AI Model 1
    And return a complete question package with problem statement, solution code, and 8 test cases

  @TC-AIQG-UC-002
  Scenario: Admin corrects validation error and resubmits
    Given the admin has logged in
    When the admin submits a request with missing difficulty
    Then the system should return a clear validation error
    When the admin corrects the difficulty and resubmits
    Then the generation should succeed

  @negative @TC-AIQG-UC-003
  Scenario: Model 1 unavailability returns clear error
    Given the admin has logged in and Model 1 API is down
    When the admin submits a valid generation request
    Then the system should return a clear error indicating AI model unavailability

