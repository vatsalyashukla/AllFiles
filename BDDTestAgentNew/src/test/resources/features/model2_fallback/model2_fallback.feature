@model2-fallback @api @regression
Feature: Model 2 Fallback Mechanism
  As a System
  I want to implement multi-layer fallback for Model 2 failures
  So that test case generation degrades gracefully

  @critical-path @TC-M2FB-EP-001
  Scenario: Retry Model 2 with refined prompt on failure
    Given Model 2 has failed to generate valid test cases
    When the system detects the failure
    Then it should refine the prompt using the actual failure reason
    And retry Model 2 exactly once

  @critical-path @TC-M2FB-EP-002
  Scenario: Failover to alternate model after retry fails
    Given the retry with refined prompt also fails
    When the fallback handler processes the second failure
    Then the system should switch to an alternate AI model for test case generation

  @TC-M2FB-EP-003
  Scenario: Admin escalation with partial results when all layers exhausted
    Given all fallback layers including alternate model are exhausted
    Then the system should return partial results to the admin
    And should not return an empty or crash response

  @negative @TC-M2FB-EP-004
  Scenario: No second retry after refined prompt fails
    Given Model 2 fails and the retry also fails
    Then the system should not attempt a second retry
    And should proceed to alternate model

  @critical-path @TC-M2FB-DT-001
  Scenario: First failure with successful retry
    Given Model 2 fails but retry with refined prompt succeeds
    Then the pipeline should continue normally with retry results

  @TC-M2FB-DT-002
  Scenario: Both fail but alternate model succeeds
    Given Model 2 fails and retry fails but alternate model succeeds
    Then the pipeline should continue with alternate model results

  @TC-M2FB-DT-003
  Scenario: Complete fallback chain failure escalates to admin
    Given Model 2 fails, retry fails, and alternate model fails
    Then admin escalation should occur with partial results

  @critical-path @TC-M2FB-ST-001
  Scenario: Fallback state transitions
    Given Model 2 is invoked and fails
    Then states should transition through "Model2 Running", "Failed", "Prompt Refined", "Retry Running" and then to success or alternate model or admin escalation

  @TC-M2FB-EG-001
  Scenario: Alternate model returns partial results accepted
    Given the alternate model returns only visible test cases without hidden ones
    Then the system should accept partial results and escalate to admin with available data

  @TC-M2FB-EG-002
  Scenario: Specific failure reason required in refined prompt
    Given Model 2 fails with a specific failure reason
    Then the refined prompt must use the actual specific failure reason, not a generic one

  @TC-M2FB-EG-003
  Scenario: Alternate model timeout triggers admin escalation
    Given the alternate model times out during fallback
    Then admin escalation should be triggered with partial results

  @TC-M2FB-EG-004
  Scenario: Concurrent fallback executions are isolated
    Given two pipelines both trigger Model 2 fallback simultaneously
    Then each fallback should operate independently

  @TC-M2FB-EG-005
  Scenario: Extremely long failure reason handled in prompt refinement
    Given the failure reason is 5000 characters long
    Then the system should truncate or summarize it to fit prompt constraints

