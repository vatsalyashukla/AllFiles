@api @smoke
Feature: AI-Based Question Generation via Model 1
  As the CodEval System
  I want to inject admin attributes into a prompt and invoke AI Model 1
  So that a complete question package is generated

  Scenario: Generate question package with valid admin attributes
    Given the question generation API is available
    And I have valid attributes: topic "Arrays", sub-topic "Sorting", difficulty "Medium", test case count 5
    When I submit the generation request
    Then the response status code should be 200
    And the response should contain a "problem_statement"
    And the response should contain a "sample_solution_code"
    And the response should contain "initial_test_cases"
    And the difficulty in the response should be "Medium"

  Scenario: Generated question preserves specified difficulty level
    Given the question generation API is available
    And I have valid attributes: topic "Strings", sub-topic "Palindrome", difficulty "Hard", test case count 3
    When I submit the generation request
    Then the response should contain a "problem_statement"
    And the difficulty in the response should be "Hard"

  @regression
  Scenario Outline: Generate question for different topics and difficulties
    Given the question generation API is available
    And I have valid attributes: topic "<topic>", sub-topic "<sub_topic>", difficulty "<difficulty>", test case count <count>
    When I submit the generation request
    Then the response status code should be 200
    And the response should contain a "problem_statement"
    And the response should contain a "sample_solution_code"

    Examples:
      | topic   | sub_topic  | difficulty | count |
      | Arrays  | Sorting    | Easy       | 3     |
      | Strings | Palindrome | Medium     | 5     |
      | Trees   | Traversal  | Hard       | 8     |
      | Graphs  | BFS        | Medium     | 5     |

