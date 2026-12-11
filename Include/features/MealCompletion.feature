@MealCompletion
Feature: Meal completion after Cook Mode (US45, US49, US58, US61, US64, US65)

  Background:
    Given I am a returning user
    And the pantry has the stock "Rice: 3 cups, Milk: 2 cups"

  @US45
  Scenario: Cook Mode cannot start while an ingredient is missing from the pantry
    Given the pantry has the stock "Rice: 3 cups"
    When I open the recipe discovery screen
    And I search for recipes
    And I open the recipe "Rice Pudding"
    Then the Start Cooking button should be disabled

  @US45
  Scenario: The summary lists every ingredient with its name, quantity and unit
    When I finish cooking the recipe "Rice Pudding"
    Then the meal summary should list 2 ingredients
    And the meal summary should show "rice" with quantity "1" and unit "cups"
    And the meal summary should show "milk" with quantity "2" and unit "cups"
    And the meal summary should offer to confirm and to skip the pantry update

  @US49 @US61
  Scenario: Confirming the quantities updates the pantry
    When I finish cooking the recipe "Rice Pudding"
    And I confirm the meal
    Then I should see that the pantry was updated
    And the pantry product "Rice" should have quantity "2"
    And the pantry should no longer contain "Milk"
    And I should see that "Milk" was used up

  @US58 @US61
  Scenario: The pantry uses the adjusted quantities
    When I finish cooking the recipe "Rice Pudding"
    And I increase the quantity of "rice" in the meal summary
    Then the meal summary should show "rice" with quantity "2" and unit "cups"
    When I set the quantity of "milk" in the meal summary to "0.5"
    And I confirm the meal
    Then the pantry product "Rice" should have quantity "1"
    And the pantry product "Milk" should have quantity "1.5"

  @US58
  Scenario: Invalid quantities cannot be confirmed
    When I finish cooking the recipe "Rice Pudding"
    And I set the quantity of "rice" in the meal summary to "-1"
    Then the meal summary should show a quantity error
    And the confirm meal button should be disabled

  @US61
  Scenario: Using more than the stock empties the product instead of going negative
    When I finish cooking the recipe "Rice Pudding"
    And I set the quantity of "milk" in the meal summary to "5"
    Then the meal summary should warn that only "2 cups" of "milk" are available
    When I confirm the meal
    Then the pantry should no longer contain "Milk"

  @US64
  Scenario: Skipping the pantry update leaves the pantry unchanged
    When I finish cooking the recipe "Rice Pudding"
    And I skip the pantry update
    Then I should see that the pantry was not changed
    And the pantry product "Rice" should have quantity "3"
    And the pantry product "Milk" should have quantity "2"

  @US64 @US65
  Scenario: A skipped meal still saves the recipe and counts the completion
    When I finish cooking the recipe "Rice Pudding"
    And I choose to save the recipe to my Recipe Book
    And I skip the pantry update
    Then the Recipe Book should contain "Rice Pudding" cooked 1 time
    And I should see that I cooked this recipe "1 time"

  @US65
  Scenario: A saved recipe is not duplicated and its counter goes up by one
    Given the Recipe Book contains "Rice Pudding" cooked 1 time
    When I finish cooking the recipe "Rice Pudding"
    Then the meal summary should not offer to save the recipe
    When I confirm the meal
    Then the Recipe Book should contain "Rice Pudding" cooked 2 times
    And I should see that I cooked this recipe "2 times"

  @US65
  Scenario: The counter is shown in the Recipe Book
    When I finish cooking the recipe "Rice Pudding"
    And I choose to save the recipe to my Recipe Book
    And I confirm the meal
    And I open the Recipe Book
    Then the Recipe Book card "Rice Pudding" should show "Prepared 1 time"

  @US65
  Scenario: Leaving the summary does not count the completion
    Given the Recipe Book contains "Rice Pudding" cooked 1 time
    When I finish cooking the recipe "Rice Pudding"
    And I go back to the cooking steps
    Then the Recipe Book should contain "Rice Pudding" cooked 1 time
    And the pantry product "Rice" should have quantity "3"
