@custom-input @api @regression
Feature: Custom Question Input Processing
  As a System
  I want to accept manually provided question content and route it directly to Model 2
  So that custom questions receive automated test case generation

  @smoke @critical-path @TC-CUST-EP-001
  Scenario: Custom input bypasses Model 1 and invokes Model 2
    Given the system is running
    When I submit a custom input with problem statement "Reverse a linked list" and valid executable solution code
    Then the system should detect custom input mode
    And Model 1 should be skipped
    And Model 2 should be invoked with the provided content

  @critical-path @negative @TC-CUST-EP-002
  Scenario: Reject custom input without solution code
    Given the system is running
    When I submit a custom input with problem statement "Reverse array" and no solution code
    Then the system should return an error "solution code is required for custom input mode"

  @negative @TC-CUST-EP-003
  Scenario: Reject non-executable solution code
    Given the system is running
    When I submit a custom input with problem statement and non-executable solution code
    Then the system should return a compilation or execution error
    And Model 2 should not be invoked

  @TC-CUST-EP-004
  Scenario: Custom input with generation attributes still routes to Model 2
    Given the system is running
    When I submit a custom input with both problem statement, solution code, and AI generation attributes
    Then the system should detect custom input mode and route to Model 2 directly

  @boundary @TC-CUST-BVA-001
  Scenario: Accept single line solution code
    Given the system is running
    When I submit a custom input with valid 1-line solution code
    Then the sandbox should execute successfully and proceed to Model 2

  @boundary @TC-CUST-BVA-002
  Scenario: Handle very large solution code
    Given the system is running
    When I submit a custom input with 10000 lines of valid solution code
    Then the sandbox should execute within timeout and proceed to Model 2

  @critical-path @TC-CUST-DT-001
  Scenario: Valid problem and executable code activates custom mode
    Given the system is running
    When I submit problem statement present and solution code present and executable
    Then custom mode should be activated
    And sandbox should pass
    And Model 2 should be invoked

  @negative @TC-CUST-DT-002
  Scenario: Valid problem and non-executable code fails sandbox
    Given the system is running
    When I submit problem statement present and solution code present but not executable
    Then sandbox should fail
    And an error should be returned
    And Model 2 should not be invoked

  @negative @TC-CUST-DT-003
  Scenario: Missing problem statement returns error
    Given the system is running
    When I submit solution code without a problem statement
    Then the system should return an error "problem statement required"

  @TC-CUST-ST-001
  Scenario: Custom input state transitions to Model 2 invocation
    Given the system is idle
    When I submit valid custom input
    Then the system should transition through "Idle", "Custom Input Detected", "Sandbox Validation", "Sandbox Passed", "Invoking Model 2"

  @negative @TC-CUST-ST-002
  Scenario: Non-executable code transitions to Sandbox Failed
    Given the system is idle
    When I submit custom input with non-executable code
    Then the system should transition to "Sandbox Failed" terminal state

  @security @critical-path @TC-CUST-EG-001
  Scenario: Sandbox blocks file system access
    Given the system is running
    When I submit solution code that attempts to read "/etc/passwd"
    Then the sandbox should restrict file system access with a security error

  @security @critical-path @TC-CUST-EG-002
  Scenario: Sandbox enforces execution timeout on infinite loop
    Given the system is running
    When I submit solution code with an infinite loop
    Then the sandbox should enforce execution timeout

  @security @TC-CUST-EG-003
  Scenario: Sandbox blocks network access
    Given the system is running
    When I submit solution code that attempts outbound network connection
    Then the sandbox should block network access with a permission error

  @TC-CUST-EG-004
  Scenario: Sandbox enforces memory limit
    Given the system is running
    When I submit solution code that allocates excessive memory
    Then the sandbox should enforce memory limit and terminate execution

  @TC-CUST-EG-005
  Scenario: Language mismatch detected in sandbox
    Given the system is running
    When I submit Java solution code when Python is expected
    Then the system should detect language mismatch or compilation failure

  @smoke @critical-path @TC-CUST-UC-001
  Scenario: End-to-end custom input flow
    Given the admin has logged in
    When the admin selects "Custom Input" mode
    And enters a problem statement and valid solution code
    And submits the custom input
    Then the system should validate code in sandbox
    And the code should pass
    And Model 2 should be invoked
    And test cases should be generated

