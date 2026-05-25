@api @regression
Feature: Question Validation via AI Model 3
  As the CodEval System
  I want to validate question quality and produce a confidence score
  So that only high-quality questions proceed to the editor

  @smoke
  Scenario: Validate question and receive Pass status with confidence score
    Given a generated question package exists
    When AI Model 3 validates the question
    Then the validation status should be "Pass"
    And the response should contain a numeric confidence score
    And all four criteria should be evaluated: topic alignment, difficulty correctness, logical correctness, code correctness

  Scenario: Validation returns Fail status for misaligned question
    Given a generated question with incorrect topic alignment exists
    When AI Model 3 validates the question
    Then the validation status should be "Fail"
    And the response should contain a numeric confidence score

  @sanity
  Scenario: Halt validation when question is empty
    Given an empty question is submitted for validation
    When rule-based pre-checks are executed
    Then validation should halt immediately
    And the failure reason should be "question is empty"
    And AI Model 3 should not be invoked

  Scenario: Halt validation when topic does not match
    Given a question with mismatched topic is submitted for validation
    When rule-based pre-checks are executed
    Then validation should halt immediately
    And the failure reason should be "topic mismatch"

  Scenario: Halt validation when solution code does not compile
    Given a question with non-compiling solution code is submitted for validation
    When rule-based pre-checks are executed
    Then validation should halt immediately
    And the failure reason should be "code compilation failure"

  Scenario: Pre-checks execute in correct order
    Given a question with multiple pre-check failures
    When rule-based pre-checks are executed
    Then pre-checks should execute in order: empty check, topic match, code compilation

