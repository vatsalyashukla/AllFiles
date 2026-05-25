@ui @smoke
Feature: Editor Interface Display
  As an Admin
  I want to view the generated question package in the editor interface
  So that I can review and edit content before publishing

  Scenario: Display question, test cases, and validation results
    Given the pipeline has completed for a question
    When I open the editor interface
    Then I should see the generated problem statement
    And I should see the sample solution code
    And I should see the generated test cases
    And I should see the validation status
    And I should see the confidence score

  Scenario: Edit question content in editor
    Given I am viewing a generated question in the editor
    When I modify the problem statement text
    And I save the changes
    Then the updated problem statement should be displayed

  @regression
  Scenario: Editor is populated only after pipeline completion
    Given the pipeline is still executing
    When I navigate to the editor interface
    Then the editor should show a loading or pending state
    And question content should not be partially displayed

