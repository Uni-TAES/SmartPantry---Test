@US28
Feature: Manage saved recipes and recipe collections
  As a household user
  I want to save and organise recipes in my recipe book
  So that I can find favourite meals and track what I have cooked

  @Core
  Scenario: Display an empty recipe book and navigate to recipe discovery
    Given the recipe book is empty
    When I open the recipe book
    Then the empty recipe book state should be displayed
    When I open recipe discovery from the empty recipe book
    Then recipe discovery should be displayed

  @Core
  Scenario: Create a collection and filter it
    Given the recipe book has saved recipes
    When I open the recipe book
    And I create a collection named "  Quick Dinners  "
    Then the collection "Quick Dinners" should be available
    And the collection "Quick Dinners" should be selected
    When I filter all recipes
    Then all saved recipes should be displayed
    When I filter uncategorized recipes
    Then only uncategorized recipes should be displayed

  @Core
  Scenario: Reject a duplicate collection name regardless of letter case
    Given the recipe book has saved recipes
    When I open the recipe book
    And I create a collection named "Quick Meals"
    And I create a collection named "quick meals"
    Then the recipe book should show the duplicate collection error
    And only one collection named "Quick Meals" should exist

  @Core
  Scenario: Add a saved recipe to a collection
    Given the recipe book has saved recipes
    When I open the recipe book
    And I add "Pasta Primavera" to the collection "Weeknight Meals"
    Then "Pasta Primavera" should appear in the collection "Weeknight Meals"
    And the recipe should no longer be uncategorized

  @Core
  Scenario: Organise one recipe into multiple collections
    Given the recipe book has saved recipes
    When I open the recipe book
    And I add "Pasta Primavera" to the collection "Weeknight Meals"
    And I add "Pasta Primavera" to the collection "Meal Prep"
    Then "Pasta Primavera" should appear in the collection "Weeknight Meals"
    When I filter the collection "Meal Prep"
    Then "Pasta Primavera" should appear in the selected collection

  @Core
  Scenario: Mark a recipe as prepared and persist the count
    Given the recipe book has saved recipes
    When I open the recipe book
    And I mark "Pasta Primavera" as prepared
    Then "Pasta Primavera" should show 1 preparation
    When I mark "Pasta Primavera" as prepared
    Then "Pasta Primavera" should show 2 preparations
    When I reload the recipe book
    Then "Pasta Primavera" should show 2 preparations

  @Core
  Scenario: Remove a saved recipe from the recipe book
    Given the recipe book has saved recipes
    When I open the recipe book
    And I remove "Pasta Primavera" from the recipe book
    Then "Pasta Primavera" should not be displayed
    And the remaining saved recipes should be displayed

  @Core
  Scenario: Delete a collection without deleting its saved recipes
    Given the recipe book has saved recipes
    When I open the recipe book
    And I add "Pasta Primavera" to the collection "Weeknight Meals"
    And I delete the collection "Weeknight Meals"
    Then the collection "Weeknight Meals" should not be available
    And all saved recipes should be displayed
    And "Pasta Primavera" should still be saved


  @Core
  Scenario: Persist collections and recipe membership after reload
    Given the recipe book has saved recipes
    When I open the recipe book
    And I add "Pasta Primavera" to the collection "Weeknight Meals"
    And I reload the recipe book
    Then the collection "Weeknight Meals" should be available
    When I filter the collection "Weeknight Meals"
    Then "Pasta Primavera" should appear in the selected collection
