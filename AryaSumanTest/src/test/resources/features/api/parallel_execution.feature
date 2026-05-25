@api @regression
Feature: Parallel Execution of Models 2 and 3
  As the CodEval System
  I want to execute Models 2 and 3 simultaneously
  So that response time is minimized

  @smoke
  Scenario: Models 2 and 3 execute concurrently
    Given Model 1 output is available
    When the parallel execution engine dispatches Models 2 and 3
    Then both models should start execution without waiting for each other
    And the system should wait for both outputs before aggregating

  Scenario: Parallel execution is faster than sequential
    Given Model 1 output is available
    When Models 2 and 3 execute in parallel
    Then total execution time should be less than sum of individual model times

  @fallback
  Scenario: Trigger fallback when Model 2 times out
    Given Models 2 and 3 are executing in parallel
    When Model 2 exceeds its timeout threshold
    Then the fallback mechanism should be triggered for Model 2
    And the system should not block indefinitely

  @fallback
  Scenario: Trigger fallback when Model 3 times out
    Given Models 2 and 3 are executing in parallel
    When Model 3 exceeds its timeout threshold
    Then the fallback mechanism should be triggered for Model 3
    And the system should not block indefinitely

  Scenario: Each model has independent timeout threshold
    Given Models 2 and 3 are configured with different timeout values
    When both models are executing in parallel
    Then each model should be evaluated against its own timeout threshold

