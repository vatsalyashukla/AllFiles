@pipeline-orchestration @api @regression
Feature: Pipeline Orchestration
  As a System
  I want to orchestrate multi-model AI pipeline execution
  So that models execute in correct sequence and results are aggregated

  @critical-path @TC-ORCH-EP-001
  Scenario: Models 2 and 3 dispatched after Model 1 completes
    Given Model 1 has completed successfully in AI-based flow
    When the orchestrator processes Model 1 output
    Then Models 2 and 3 should be dispatched simultaneously

  @critical-path @negative @TC-ORCH-EP-002
  Scenario: Model 1 error prevents downstream dispatch
    Given Model 1 returns an error
    Then Models 2 and 3 should not be dispatched
    And the pipeline should return an error

  @critical-path @TC-ORCH-EP-003
  Scenario: Aggregation includes test cases and validation status
    Given Models 2 and 3 have both completed successfully
    When the system aggregates results
    Then the aggregated result should contain test cases from Model 2
    And validation status with confidence score from Model 3

  @negative @TC-ORCH-EP-004
  Scenario: Empty Model 1 output treated as error
    Given Model 1 returns an empty response
    Then the pipeline should treat it as an error
    And Models 2 and 3 should not be dispatched

  @TC-ORCH-EP-005
  Scenario: Custom input bypasses Model 1 in pipeline
    Given a custom input has been submitted with valid code
    When the pipeline processes the request
    Then Model 1 should not be invoked
    And Models 2 and 3 should be dispatched directly

  @boundary @TC-ORCH-BVA-001
  Scenario: Aggregation waits for near-timeout Model 3
    Given Model 2 completes in 1ms and Model 3 takes 29 seconds with a 30 second timeout
    Then the system should wait for both and aggregate after Model 3 completes

  @boundary @TC-ORCH-BVA-002
  Scenario: Both models at exact timeout boundary
    Given both Model 2 and Model 3 reach exactly 30 second timeout
    Then the system should handle the boundary consistently without crash

  @smoke @critical-path @TC-ORCH-DT-001
  Scenario: Full pipeline success - AI-based flow
    Given the flow is AI-based and Model 1 succeeds
    When Model 2 succeeds and Model 3 succeeds
    Then the full pipeline should complete with aggregated results delivered to editor

  @critical-path @negative @TC-ORCH-DT-002
  Scenario: Model 1 failure stops pipeline
    Given the flow is AI-based and Model 1 fails
    Then Models 2 and 3 should not be invoked and an error should be returned

  @TC-ORCH-DT-003
  Scenario: Model 2 timeout triggers fallback with Model 3 retained
    Given the flow is AI-based and Model 1 succeeds
    When Model 2 times out and Model 3 succeeds
    Then Model 2 fallback should be triggered
    And Model 3 result should be retained in aggregation

  @TC-ORCH-DT-004
  Scenario: Custom flow with both parallel models succeeding
    Given the flow is custom and both Model 2 and Model 3 succeed
    Then Model 1 should be skipped
    And parallel execution and aggregation should succeed

  @critical-path @TC-ORCH-ST-001
  Scenario: AI-based flow state transitions
    Given the pipeline is idle
    When an AI-based flow is triggered
    Then the pipeline should transition through "Idle", "Model1 Running", "Model1 Complete", "Models 2+3 Running", "Aggregating", "Complete"

  @TC-ORCH-ST-002
  Scenario: Custom flow state transitions skip Model 1
    Given the pipeline is idle
    When a custom flow is triggered
    Then the pipeline should transition through "Idle", "Custom Validation", "Models 2+3 Running", "Aggregating", "Complete"

  @TC-ORCH-EG-001
  Scenario: Empty Model 3 response triggers fallback
    Given Model 2 returns valid data and Model 3 returns empty response
    Then the system should trigger Model 3 fallback
    And not aggregate empty validation into final result

  @TC-ORCH-EG-002
  Scenario: Concurrent pipelines execute independently
    Given two pipeline requests are submitted simultaneously for different questions
    Then both pipelines should execute independently without cross-contamination

  @TC-ORCH-EG-003
  Scenario: Model 3 complete failure returns partial results
    Given Model 2 succeeds and Model 3 fails with all fallback layers exhausted
    Then the system should return partial results with test cases and a validation warning

  @TC-ORCH-EG-004
  Scenario: Network partition triggers timeout and fallback
    Given Models 2 and 3 are dispatched and a network drop occurs mid-execution
    Then both models should timeout and fallback mechanisms should trigger

  @TC-ORCH-EG-005
  Scenario: Extra fields in Model 1 response handled gracefully
    Given Model 1 returns a response with extra unexpected fields
    Then the system should ignore extra fields and pass valid data to Models 2 and 3

