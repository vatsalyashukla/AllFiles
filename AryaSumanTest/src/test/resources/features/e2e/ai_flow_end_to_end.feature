@e2e @smoke
Feature: AI-Based Flow End-to-End
  As an Admin
  I want the complete AI-based question generation pipeline to work end-to-end
  So that I can generate, validate, review, and publish questions

  Scenario: Complete AI flow from generation to publishing
    Given I submit a generation request with topic "Arrays", sub-topic "Sorting", difficulty "Medium", test case count 5
    And Model 1 generates the question package
    And Models 2 and 3 execute in parallel
    And the pipeline aggregates results
    When I open the editor interface
    Then I should see the complete question package with validation results
    When I click the publish button
    Then the question should be published successfully

