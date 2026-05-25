@api @regression
Feature: Prompt Engine — Attribute Injection and Output Enforcement
  As the CodEval System
  I want to dynamically inject attributes into prompts and enforce output structure
  So that AI models receive correct prompts and return well-structured output

  @smoke
  Scenario: Inject admin attributes into Model 1 prompt template
    Given admin attributes: topic "Arrays", sub-topic "Sorting", difficulty "Easy", test case count 3
    When the prompt engine constructs the Model 1 prompt
    Then the prompt should contain the topic "Arrays"
    And the prompt should contain the sub-topic "Sorting"
    And the prompt should contain the difficulty "Easy"
    And the prompt should contain test case count 3

  Scenario: Different attributes produce different prompts
    Given two different sets of admin attributes
    When the prompt engine constructs prompts for each set
    Then the two prompts should not be identical

  Scenario: Reject AI model response that does not conform to output structure
    Given a prompt with output structure constraints is sent to AI Model 1
    When AI Model 1 returns a non-conforming response
    Then the system should reject the response
    And an output structure violation error should be returned

  Scenario: Few-shot examples are included in system prompts
    Given the prompt engine constructs a prompt for AI Model 1
    Then the prompt should include few-shot examples

