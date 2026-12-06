
@US90

Feature: Cook Mode

  As a household user
  I want guided cooking instructions and timers
  So that I can follow a recipe step by step

  Background:
    Given I am a returning user

  @Core
  Scenario: Navigate cooking steps and finish the recipe
    Given the Cook Mode fixture has all ingredients and instructions
    When I open Cook Mode for the test recipe
    Then the first cooking step should be displayed
    When I move to the next cooking step
    Then the second cooking step should be displayed
    When I return to the previous cooking step
    Then the first cooking step should be displayed
    When I move to the final cooking step
    Then the final cooking step should be displayed
    When I finish the recipe
    Then the recipe completion message should be displayed
    And the recipe should be marked as prepared
    When I return to the recipe
    Then the recipe details page should be displayed

  @Core
  Scenario: Prevent moving before the first or after the last step
    Given the Cook Mode fixture has all ingredients and instructions
    When I open Cook Mode for the test recipe
    Then the previous step action should be disabled
    When I move to the final cooking step
    Then the next step action should not be displayed
    And the finish recipe action should be displayed

  @Core
  Scenario: Start pause resume and reset a step timer
    Given the Cook Mode fixture has all ingredients and instructions
    When I open Cook Mode for the test recipe
    Then the step timer should show "00:03"
    When I start the step timer
    Then the step timer should be running
    When I pause the step timer
    Then the step timer should be paused
    When I resume the step timer
    Then the step timer should be running
    When I reset the step timer
    Then the step timer should be idle
    And the step timer should show "00:03"

  @Core
  Scenario: Edit the step timer duration
    Given the Cook Mode fixture has all ingredients and instructions
    When I open Cook Mode for the test recipe
    And I open the step timer editor
    Then the timer editor should show the current duration
    When I set the timer duration to zero
    Then the timer duration should be invalid
    When I set the step timer duration to 1 minute and 5 seconds
    And I save the step timer duration
    Then the step timer should show "01:05"

  @Negative
  Scenario: Reject a timer duration with sixty seconds
    Given the Cook Mode fixture has all ingredients and instructions
    When I open Cook Mode for the test recipe
    And I open the step timer editor
    And I set the step timer duration to 0 minutes and 60 seconds
    Then the timer duration should be invalid

  @Core
  Scenario: Cancel timer editing without changing the duration
    Given the Cook Mode fixture has all ingredients and instructions
    When I open Cook Mode for the test recipe
    And I open the step timer editor
    And I set the step timer duration to 1 minute and 5 seconds
    And I cancel the timer editor
    Then the step timer should show "00:03"

  @Core
  Scenario: Keep a running timer when navigating away from its step
    Given the Cook Mode fixture has all ingredients and instructions
    When I open Cook Mode for the test recipe
    And I open the step timer editor
    And I set the step timer duration to 1 minute and 0 seconds
    And I save the step timer duration
    And I start the step timer
    And I move to the next cooking step
    Then the current step should not show a timer
    When I return to the previous cooking step
    Then the step timer should be running

  @Core
  Scenario: Complete and dismiss a step timer alert
    Given the Cook Mode fixture has all ingredients and instructions
    When I open Cook Mode for the test recipe
    And I open the step timer editor
    And I set the step timer duration to 0 minutes and 1 seconds
    And I save the step timer duration
    And I start the step timer
    Then the step timer completion alert should be displayed
    When I dismiss the step timer completion alert
    Then the step timer completion alert should not be displayed

  @Negative
  Scenario: Block Cook Mode when recipe ingredients are missing
    Given the Cook Mode fixture has a missing pantry ingredient
    When I open Cook Mode for the test recipe
    Then the missing ingredients message should list "rice"
    And cooking instructions and step navigation should not be displayed

  @Negative
  Scenario: Explain when a recipe has no cooking instructions
    Given the Cook Mode fixture has no instructions
    When I open Cook Mode for the test recipe
    Then the no cooking instructions message should be displayed
    And the finish recipe action should not be displayed

  @Negative
  Scenario: Show an error when the recipe provider is unavailable
    Given the Cook Mode fixture request will fail
    When I open Cook Mode for the test recipe
    Then the recipe unavailable message should be displayed
    When I retry loading the recipe
    Then the recipe unavailable message should be displayed

  @Core
  Scenario: Exit Cook Mode without completing the recipe
    Given the Cook Mode fixture has all ingredients and instructions
    When I open Cook Mode for the test recipe
    And I exit Cook Mode
    Then the recipe details page should be displayed
    And the recipe should not be marked as prepared

  @Core
  Scenario: Reset the current step when Cook Mode is reopened
    Given the Cook Mode fixture has all ingredients and instructions
    When I open Cook Mode for the test recipe
    And I move to the next cooking step
    And I exit Cook Mode
    And I open Cook Mode for the test recipe
    Then the first cooking step should be displayed