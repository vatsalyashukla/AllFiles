@model3-fallback @api @regression
Feature: Model 3 Fallback Mechanism
  As a System
  I want to implement multi-layer fallback for Model 3 validation failures
  So that borderline questions are handled gracefully

  @critical-path @TC-M3FB-EP-001
  Scenario: Empty question halts validation at pre-check
    Given an empty question is submitted for validation
    Then the pre-check should halt validation immediately
    And Model 3 should not be invoked

  @critical-path @TC-M3FB-EP-002
  Scenario: Model 3 failure triggers alternate model
    Given pre-checks pass but Model 3 fails semantic validation
    Then the system should switch to an alternate model for validation retry

  @TC-M3FB-EP-003
  Scenario: Uncertain result issues soft warning with admin override
    Given the alternate model returns an uncertain validation result
    Then a soft warning should be issued to the admin
    And the admin should be able to override and proceed with publishing

  @negative @TC-M3FB-EP-004
  Scenario: Topic mismatch halts validation at pre-check
    Given the generated topic does not match the input topic
    Then the pre-check should halt validation
    And Model 3 should not be invoked

  @negative @TC-M3FB-EP-005
  Scenario: Non-compiling code halts validation at pre-check
    Given the solution code has syntax errors
    Then the pre-check should halt validation at code compilation
    And Model 3 should not be invoked

  @critical-path @TC-M3FB-DT-001
  Scenario: Pre-check pass and Model 3 pass
    Given all pre-checks pass and Model 3 validates successfully
    Then the question should be marked as validated

  @negative @TC-M3FB-DT-002
  Scenario: Pre-check fail on empty question
    Given the question is empty
    Then validation should halt at pre-check and Model 3 should not be invoked

  @TC-M3FB-DT-003
  Scenario: Pre-check pass but Model 3 fail triggers alternate
    Given pre-checks pass but Model 3 fails
    Then the alternate model should be invoked for validation

  @TC-M3FB-ST-001
  Scenario: Full fallback state transitions
    Given various failure scenarios
    Then states should transition through "Pre-Check", "AI Validation", "Alt Model", "Soft Warning", "Admin Override" as applicable

  @TC-M3FB-EG-001
  Scenario: Admin override is logged
    Given a soft warning is issued and the admin overrides it
    Then the question should be published and the override logged with admin identity and timestamp

  @TC-M3FB-EG-002
  Scenario: Case-insensitive topic comparison in pre-check
    Given input topic is "arrays" and generated topic is "Arrays"
    Then the pre-check should handle case-insensitive comparison

  @security @TC-M3FB-EG-003
  Scenario: Non-admin cannot override soft warning
    Given a non-admin user attempts to override a soft warning
    Then the override should be denied

  @TC-M3FB-EG-004
  Scenario: Threshold-boundary confidence from alternate model
    Given the alternate model returns confidence of exactly 0.50 at threshold
    Then the system should apply the threshold rule consistently

  @TC-M3FB-EG-005
  Scenario: Hard failure cannot be overridden by admin
    Given a hard validation failure like empty question
    When the admin attempts to override
    Then the override should not be permitted

