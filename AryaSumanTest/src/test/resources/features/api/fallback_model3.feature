@api @fallback @regression
Feature: Model 3 Fallback Mechanism
  As the CodEval System
  I want multi-layer fallback for Model 3 validation failures
  So that borderline questions are not hard-failed

  @sanity
  Scenario: Halt validation immediately when question is empty
    Given a question with empty content is submitted
    When rule-based pre-check Layer 0 executes
    Then validation should halt immediately
    And AI Model 3 should not be invoked

  Scenario: Halt validation when topic does not match input
    Given a question with mismatched topic is submitted
    When rule-based pre-check Layer 0 executes
    Then validation should halt with failure status

  Scenario: Halt validation when code does not compile
    Given a question with non-compiling code is submitted
    When rule-based pre-check Layer 0 executes
    Then validation should halt with failure status

  Scenario: All three pre-checks must pass before AI validation
    Given a question passes empty check and topic match but fails code compilation
    When rule-based pre-check Layer 0 executes
    Then validation should halt at code compilation step
    And AI Model 3 should not be invoked

  @smoke
  Scenario: Retry validation with alternate model on Model 3 failure
    Given AI Model 3 has failed during semantic validation
    When the fallback handler processes the failure
    Then the system should switch to an alternate model for validation

  Scenario: Issue soft warning when validation is uncertain after alternate model retry
    Given the alternate model validation returns uncertain results
    When the system evaluates the result
    Then a soft warning should be issued to the admin
    And the admin should be able to override the warning and proceed

  Scenario: Soft warning does not block publishing workflow
    Given a soft warning has been issued for a question
    When the admin chooses to override the warning
    Then the publish action should be enabled

