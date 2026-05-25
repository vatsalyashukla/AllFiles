@parallel-execution @api @regression
Feature: Parallel Execution Engine
  As a System
  I want to execute Models 2 and 3 concurrently with timeout enforcement
  So that response time is minimized

  @critical-path @TC-PRLL-EP-001
  Scenario: Models 2 and 3 execute simultaneously
    Given Model 1 has completed or custom validation is done
    When the system dispatches Model 2 and Model 3
    Then both should run concurrently
    And total time should approximate the maximum of the two, not the sum

  @critical-path @TC-PRLL-EP-002
  Scenario: Model 2 timeout triggers fallback while Model 3 continues
    Given Models 2 and 3 are running in parallel
    When Model 2 exceeds the 30 second timeout
    Then Model 2 fallback should be triggered
    And Model 3 should continue independently

  @negative @TC-PRLL-EP-003
  Scenario: Both models timeout triggers both fallbacks
    Given both Model 2 and Model 3 exceed their timeout
    Then both fallback mechanisms should be triggered
    And the system should not block indefinitely

  @TC-PRLL-EP-004
  Scenario: System waits for slow model before aggregating
    Given Model 2 completes in 2 seconds and Model 3 takes 15 seconds
    Then the system should wait for both before aggregating results

  @boundary @TC-PRLL-BVA-001
  Scenario: Model at exact timeout boundary handled consistently
    Given a model completes at exactly 30.000 seconds
    Then the system should handle the boundary consistently

  @boundary @TC-PRLL-BVA-002
  Scenario: Model just under timeout succeeds
    Given a model completes at 29.999 seconds
    Then the result should be accepted without triggering fallback

  @critical-path @TC-PRLL-DT-001
  Scenario: Both models succeed within timeout
    Given Model 2 succeeds within timeout and Model 3 succeeds within timeout
    Then results should be aggregated normally

  @TC-PRLL-DT-002
  Scenario: Model 2 timeout only
    Given Model 2 times out and Model 3 succeeds
    Then Model 2 fallback should be triggered and Model 3 result retained

  @TC-PRLL-DT-003
  Scenario: Model 3 timeout only
    Given Model 2 succeeds and Model 3 times out
    Then Model 3 fallback should be triggered and Model 2 result retained

  @negative @TC-PRLL-DT-004
  Scenario: Both models timeout
    Given both Model 2 and Model 3 timeout
    Then both fallbacks should be triggered with gracefully degraded results

  @TC-PRLL-EG-001
  Scenario: No resource starvation between parallel models
    Given Model 2 and Model 3 compete for shared thread and connection pools
    Then both models should get allocated resources without deadlock

  @TC-PRLL-EG-002
  Scenario: Instant failure of one model does not affect the other
    Given Model 2 fails instantly while Model 3 is still running
    Then Model 2 fallback should trigger immediately
    And the system should still wait for Model 3

  @TC-PRLL-EG-003
  Scenario: Mid-execution cancellation handled gracefully
    Given both models are running and a cancellation request is received
    Then both executions should be cancelled gracefully with resources freed

  @TC-PRLL-EG-004
  Scenario: High concurrency load handled with stability
    Given 50 concurrent pipeline executions each dispatching Models 2 and 3
    Then the system should handle the load with queuing or throttling

  @TC-PRLL-EG-005
  Scenario: Partial dispatch failure triggers fallback
    Given a network drop occurs after Model 2 is dispatched but before Model 3
    Then Model 3 fallback should be triggered and Model 2 should continue

