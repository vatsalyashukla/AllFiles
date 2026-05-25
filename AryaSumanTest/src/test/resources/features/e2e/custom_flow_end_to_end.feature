@e2e @smoke
Feature: Custom Input Flow End-to-End
  As an Admin
  I want the complete custom input pipeline to work end-to-end
  So that my manually created questions get automated test cases and validation

  Scenario: Complete custom flow from input to publishing
    Given I submit a custom input with a problem statement and executable solution code
    And Model 1 is bypassed
    And Models 2 and 3 execute in parallel with the custom input
    And the pipeline aggregates results
    When I open the editor interface
    Then I should see the custom question with generated test cases and validation
    When I click the publish button
    Then the question should be published successfully

