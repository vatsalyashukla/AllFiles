@api @fallback @regression
Feature: Model 2 Fallback Mechanism
  As the CodEval System
  I want multi-layer fallback for Model 2 test case generation failures
  So that the pipeline recovers gracefully

  @smoke
  Scenario: Retry test case generation with refined prompt on failure
    Given AI Model 2 has failed to generate valid test cases
    When the system detects the failure
    Then the system should identify the specific failure reason
    And the system should refine the prompt using the failure reason
    And the system should retry AI Model 2 exactly once with the refined prompt

  Scenario: Only one retry is permitted per failure
    Given AI Model 2 has failed and the first retry also fails
    Then the system should not retry AI Model 2 again
    And the system should proceed to the next fallback layer

  Scenario: Failover to alternate model after retry exhaustion
    Given AI Model 2 retry has failed
    When the fallback handler processes the failure
    Then the system should switch to an alternate AI model for test case generation

  @smoke
  Scenario: Escalate partial results to admin when all fallback layers fail
    Given all Model 2 fallback layers including alternate model have failed
    When the system escalates to admin
    Then partial results should be returned to the admin
    And the response should not be empty or a crash response

  Scenario: Model failover is attempted before admin escalation
    Given AI Model 2 retry has failed
    When the fallback sequence executes
    Then alternate model failover should occur before admin escalation

