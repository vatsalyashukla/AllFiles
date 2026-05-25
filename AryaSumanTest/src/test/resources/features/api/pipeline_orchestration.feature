@api @smoke
Feature: AI Pipeline Orchestration
  As the CodEval System
  I want to orchestrate sequential and parallel model execution
  So that models execute in correct order and results are aggregated

  Scenario: Model 1 completes before Models 2 and 3 are invoked
    Given a valid AI-based generation request is submitted
    When the pipeline executes
    Then Model 1 should complete before Models 2 and 3 start
    And Models 2 and 3 should receive Model 1 output as input

  @negative
  Scenario: Models 2 and 3 are not invoked when Model 1 returns error
    Given a generation request that causes Model 1 to fail
    When the pipeline executes
    Then Model 1 should return an error
    And Model 2 should not be invoked
    And Model 3 should not be invoked

  Scenario: Pipeline skips Model 1 in custom input flow
    Given a custom input request is submitted
    When the pipeline executes
    Then Model 1 should not be invoked
    And Models 2 and 3 should be invoked directly

  @smoke
  Scenario: Aggregate outputs from Models 2 and 3 before returning results
    Given Models 2 and 3 have completed execution
    When the pipeline aggregates results
    Then the aggregated result should include test cases from Model 2
    And the aggregated result should include validation status from Model 3
    And the aggregated result should include confidence score from Model 3

  @negative
  Scenario: Do not return partial results unless fallback is triggered
    Given Model 2 has completed but Model 3 is still executing
    When the pipeline checks for result readiness
    Then partial results should not be returned to the editor

