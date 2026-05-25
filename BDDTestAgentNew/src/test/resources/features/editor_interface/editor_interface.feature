@editor-interface @regression
Feature: Editor Interface
  As a System
  I want to serve generated question data to the editor and enforce the publish gate
  So that only validated questions can be published

  @critical-path @ui @TC-EDIT-EP-001
  Scenario: Editor receives complete aggregated data after pipeline
    Given the pipeline has completed and results are aggregated
    When the editor interface loads
    Then it should display the question, test cases, validation status, and confidence score

  @smoke @critical-path @ui @TC-EDIT-EP-002
  Scenario: Publish validated question
    Given a question with validation status "Pass" is displayed in the editor
    When the admin clicks Publish
    Then the question should be published successfully

  @critical-path @negative @ui @TC-EDIT-EP-003
  Scenario: Publish blocked for hard validation failure
    Given a question with validation status "Fail" is displayed in the editor
    When the admin attempts to publish
    Then the publish button should be disabled or blocked

  @ui @TC-EDIT-EP-004
  Scenario: Admin override of soft warning enables publish
    Given a question with a soft warning is displayed in the editor
    When the admin overrides the warning
    Then the publish action should be enabled
    And the question should be published after override

  @ui @TC-EDIT-EP-005
  Scenario: Admin edits question content and saves
    Given a question is displayed in the editor
    When the admin edits the question content and saves
    Then the changes should be persisted and displayed correctly

  @negative @ui @TC-EDIT-EP-006
  Scenario: Partial results displayed after fallback
    Given fallback was triggered and partial results are available
    When the editor loads
    Then available results should be displayed with missing components clearly indicated

  @critical-path @ui @TC-EDIT-DT-001
  Scenario: Validated question published successfully
    Given validation status is "Pass" and admin action is "Publish"
    Then publish should succeed

  @critical-path @negative @ui @TC-EDIT-DT-002
  Scenario: Hard failure blocks publish
    Given validation status is "Fail" and admin action is "Publish"
    Then publish should be blocked with error message

  @ui @TC-EDIT-DT-003
  Scenario: Soft warning with override enables publish
    Given validation status is "Soft Warning" and admin overrides and publishes
    Then override should be accepted and publish should succeed

  @negative @ui @TC-EDIT-DT-004
  Scenario: Hard failure cannot be overridden
    Given validation status is "Fail" and admin attempts override
    Then override should be denied and publish should remain blocked

  @ui @TC-EDIT-ST-001
  Scenario: Editor state transitions
    Given the pipeline is complete
    Then the editor should transition through "Loading", "Displaying Results" and then to admin actions

  @TC-EDIT-EG-001
  Scenario: Concurrent admin actions handled safely
    Given two admins are viewing the same question
    When Admin A edits and Admin B tries to publish simultaneously
    Then the system should handle concurrent access without data loss

  @ui @TC-EDIT-EG-002
  Scenario: Expired session during edit handled
    Given the admin session expires while editing
    When the admin clicks publish
    Then the system should redirect to login without data loss

  @security @api @TC-EDIT-EG-003
  Scenario: Unauthorized access to editor API denied
    Given a non-admin user accesses the editor API endpoint directly
    When they attempt to publish
    Then the system should return 401 or 403

  @ui @TC-EDIT-EG-004
  Scenario: Empty content after edit prevents publish
    Given the admin edits the question to be empty
    When the admin tries to publish
    Then the system should prevent publishing the empty question

  @TC-EDIT-EG-005
  Scenario: Editor backend unavailability does not lose data
    Given the pipeline produces results but the editor API is temporarily down
    Then results should be cached or queued and available when the editor recovers

