@question-validation @api @regression
Feature: Question Validation Engine
  As a System
  I want to validate question quality via pre-checks and AI Model 3
  So that only high-quality questions proceed to the editor

  @smoke @critical-path @TC-QVAL-EP-001
  Scenario: Valid question passes all 4 criteria with confidence score
    Given a well-formed question aligned with the input topic and difficulty
    When Model 3 evaluates the question
    Then Model 3 should return status "Pass" with a confidence score

  @critical-path @negative @TC-QVAL-EP-002
  Scenario: Topic mismatch fails validation
    Given a question generated about "Graph Theory" when input topic was "Arrays"
    When Model 3 evaluates the question
    Then Model 3 should return status "Fail" with topic alignment failure

  @negative @TC-QVAL-EP-003
  Scenario: Difficulty mismatch fails validation
    Given a question with difficulty "Easy" when input specified "Hard"
    When Model 3 evaluates the question
    Then Model 3 should return status "Fail" with difficulty correctness failure

  @negative @TC-QVAL-EP-004
  Scenario: Non-compiling solution fails pre-check before Model 3
    Given a question with syntax errors in solution code
    When pre-checks run
    Then the pre-check should fail at code compilation
    And Model 3 should not be invoked

  @boundary @TC-QVAL-BVA-001
  Scenario: Borderline confidence score at threshold
    Given Model 3 returns confidence 0.50 with threshold 0.50
    Then the system should apply the threshold consistently

  @boundary @TC-QVAL-BVA-002
  Scenario: Confidence just below threshold triggers fail or warning
    Given Model 3 returns confidence 0.49 with threshold 0.50
    Then validation status should be "Fail" or soft warning

  @boundary @TC-QVAL-BVA-003
  Scenario: Perfect confidence score passes
    Given Model 3 returns confidence 1.00
    Then validation status should be "Pass"

  @critical-path @TC-QVAL-DT-001
  Scenario: All pre-checks pass - proceed to AI validation
    Given question is not empty, topic matches, and code compiles
    When pre-checks run
    Then all pre-checks should pass and Model 3 should be invoked

  @critical-path @negative @TC-QVAL-DT-002
  Scenario: Empty question halts validation at pre-check
    Given an empty question is submitted for validation
    When pre-checks run
    Then pre-check should fail at empty check
    And Model 3 should not be invoked

  @negative @TC-QVAL-DT-003
  Scenario: Topic mismatch halts validation at pre-check
    Given question topic does not match input topic
    When pre-checks run
    Then pre-check should fail at topic match
    And Model 3 should not be invoked

  @negative @TC-QVAL-DT-004
  Scenario: Non-compiling code halts validation at pre-check
    Given question code does not compile
    When pre-checks run
    Then pre-check should fail at compilation
    And Model 3 should not be invoked

  @critical-path @TC-QVAL-ST-001
  Scenario: Validation state transitions for valid question
    Given a valid question is generated
    When validation runs
    Then states should transition through "Pending", "Pre-Check Running", "Pre-Check Passed", "AI Validation Running", "Validated (Pass)"

  @negative @TC-QVAL-ST-002
  Scenario: Validation state transitions for empty question
    Given an empty question is submitted
    When validation runs
    Then states should transition through "Pending", "Pre-Check Running", "Pre-Check Failed"

  @TC-QVAL-EG-001
  Scenario: Zero confidence score handled without error
    Given Model 3 returns confidence 0.0
    Then validation status should be "Fail" and handled without error

  @TC-QVAL-EG-002
  Scenario: Invalid confidence score range detected
    Given Model 3 returns confidence -0.5 or 1.5
    Then the system should detect out-of-range confidence and treat as failure

  @TC-QVAL-EG-003
  Scenario: Minor topic formatting differences handled
    Given input topic is "Data Structures" and generated topic is "Data-Structures"
    Then the pre-check should handle minor formatting differences

  @TC-QVAL-EG-004
  Scenario: Model 3 timeout triggers fallback
    Given Model 3 takes too long during validation
    Then timeout should trigger fallback to alternate model

  @TC-QVAL-EG-005
  Scenario: Partial criteria pass results in overall Fail
    Given Model 3 returns Pass for 3 of 4 criteria but Fail for 1
    Then overall validation status should be "Fail"

