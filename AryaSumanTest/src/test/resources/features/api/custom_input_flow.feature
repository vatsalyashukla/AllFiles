@api @smoke
Feature: Custom Question Input Flow
  As the CodEval System
  I want to bypass AI Model 1 for custom admin input
  So that manually created questions receive automated test case generation

  Scenario: Route custom input directly to Model 2 bypassing Model 1
    Given the custom input API is available
    And I have a custom problem statement and executable solution code
    When I submit the custom input request
    Then AI Model 1 should not be invoked
    And AI Model 2 should be invoked with the provided problem statement and solution code
    And the response status code should be 200

  Scenario: Detect custom input mode automatically
    Given the custom input API is available
    When I submit a request with problem statement and solution code but without generation attributes
    Then the system should operate in custom input mode
    And AI Model 1 should not be invoked

  @negative
  Scenario: Reject custom input with missing problem statement
    Given the custom input API is available
    When I submit custom input without a problem statement
    Then the response status code should be 400

