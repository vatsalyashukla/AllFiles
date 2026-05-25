@api @sanity
Feature: Publish Gate Enforcement
  As the CodEval System
  I want to enforce that only validated questions can be published
  So that question quality is guaranteed

  @smoke
  Scenario: Prevent publishing of unvalidated question
    Given a question that has not passed validation
    When a publish request is submitted via API
    Then the response status code should be 403
    And the response should contain error message "validation required before publishing"

  Scenario: Allow publishing of validated question
    Given a question with passed validation status
    When a publish request is submitted via API
    Then the response status code should be 200
    And the question should be published successfully

  Scenario: Allow admin override for soft-warning questions
    Given a question with a soft-warning validation status
    When a publish request is submitted with admin override flag
    Then the response status code should be 200
    And the question should be published successfully

  @negative
  Scenario: Block admin override for hard validation failures
    Given a question with hard validation failure
    When a publish request is submitted with admin override flag
    Then the response status code should be 403
    And the response should contain error message "hard validation failure cannot be overridden"

