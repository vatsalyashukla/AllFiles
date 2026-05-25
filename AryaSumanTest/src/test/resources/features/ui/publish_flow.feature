@ui @sanity
Feature: Publish Flow via Editor Interface
  As an Admin
  I want to publish validated questions from the editor interface
  So that content is released only after review

  @smoke
  Scenario: Publish button enabled for validated question
    Given I am viewing a validated question in the editor
    Then the publish button should be enabled
    When I click the publish button
    Then the question should be published successfully
    And a success confirmation should be displayed

  Scenario: Publish button disabled for failed validation
    Given I am viewing a question with failed validation in the editor
    Then the publish button should be disabled

  Scenario: Admin override for soft-warning in editor
    Given I am viewing a question with a soft-warning in the editor
    Then the override option should be visible
    When I select the admin override option
    And I click the publish button
    Then the question should be published successfully

