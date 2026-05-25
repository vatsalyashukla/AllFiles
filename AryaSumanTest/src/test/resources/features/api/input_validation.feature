@api @sanity
Feature: Input Validation for Question Generation
  As the CodEval System
  I want to validate all required input attributes before invoking AI models
  So that incomplete or invalid requests are rejected early

  @smoke
  Scenario: Reject generation request when topic is missing
    Given the question generation API is available
    When I submit a generation request without a "topic"
    Then the response status code should be 400
    And the response should contain error message "topic is required"
    And AI Model 1 should not be invoked

  @smoke
  Scenario: Reject generation request when sub-topic is missing
    Given the question generation API is available
    When I submit a generation request without a "sub-topic"
    Then the response status code should be 400
    And the response should contain error message "sub-topic is required"

  Scenario: Reject generation request when difficulty level is missing
    Given the question generation API is available
    When I submit a generation request without a "difficulty level"
    Then the response status code should be 400
    And the response should contain error message "difficulty level is required"

  Scenario: Reject generation request when test case count is missing
    Given the question generation API is available
    When I submit a generation request without a "test case count"
    Then the response status code should be 400
    And the response should contain error message "test case count is required"

  @regression
  Scenario Outline: Reject generation request when a mandatory field is missing
    Given the question generation API is available
    When I submit a generation request without a "<field>"
    Then the response status code should be 400
    And the response should contain error message "<field> is required"

    Examples:
      | field            |
      | topic            |
      | sub-topic        |
      | difficulty level |
      | test case count  |

  @smoke
  Scenario: Accept generation request when all required attributes are present
    Given the question generation API is available
    When I submit a valid generation request with all required attributes
    Then the response status code should be 200
    And AI Model 1 should be invoked

  @smoke
  Scenario: Reject custom input when solution code fails to execute
    Given the custom input API is available
    When I submit custom input with non-executable solution code
    Then the response status code should be 400
    And the response should contain error message "solution code is not executable"
    And AI Model 2 should not be invoked

  Scenario: Accept custom input when solution code executes successfully
    Given the custom input API is available
    When I submit custom input with valid executable solution code
    Then the response status code should be 200
    And AI Model 2 should be invoked

