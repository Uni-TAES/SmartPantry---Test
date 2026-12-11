# The Spoonacular API is replaced by fixed responses in the browser, so these
# tests use no API quota and always get the same recipes. The app still needs
# VITE_SPOONACULAR_API_KEY in its .env.local (any value works).

@US55
Feature: US55 - Add missing ingredients from a recipe

  Background:
    Given I am a returning user
    And the pantry contains the products "Egg, Milk, Rice"
    And the shopping list has no items

  Scenario: A recipe card adds only its missing ingredients to the shopping list
    When I open the recipe discovery screen
    And I search for recipes
    And I add the missing ingredients of "Baked Custard" to the shopping list
    And I open the shopping list
    Then the shopping list should show 2 items

  Scenario: Names, quantities and units are carried over from the recipe
    When I open the recipe discovery screen
    And I search for recipes
    And I add the missing ingredients of "Baked Custard" to the shopping list
    And I open the shopping list
    Then the shopping list item "brown sugar" should show quantity "0.5 cup"
    And the shopping list item "vanilla" should show quantity "0.5 teaspoon"

  Scenario: Added ingredients are unchecked
    When I open the recipe discovery screen
    And I search for recipes
    And I add the missing ingredients of "Baked Custard" to the shopping list
    And I open the shopping list
    Then the shopping list item "brown sugar" should be marked as to buy
    And the shopping list item "vanilla" should be marked as to buy

  Scenario: The application confirms that the shopping list was updated
    When I open the recipe discovery screen
    And I search for recipes
    And I add the missing ingredients of "Baked Custard" to the shopping list
    Then I should see the shopping list confirmation "Shopping list updated: 2 ingredients added."

  Scenario: The action is disabled when no ingredients are missing
    When I open the recipe discovery screen
    And I search for recipes
    Then the add missing ingredients action of "Rice Pudding" should be disabled

  Scenario: Repeated additions increase the quantity instead of duplicating items
    When I open the recipe discovery screen
    And I search for recipes
    And I add the missing ingredients of "Baked Custard" to the shopping list
    And I add the missing ingredients of "Baked Custard" to the shopping list
    Then I should see the shopping list confirmation "Shopping list updated: 0 ingredients added, 2 already on the list updated."
    When I open the shopping list
    Then the shopping list should show 2 items
    And the shopping list item "brown sugar" should show quantity "1 cup"

  Scenario: The recipe page also adds the missing ingredients
    When I open the recipe discovery screen
    And I search for recipes
    And I open the recipe "Baked Custard"
    And I add the missing ingredients from the recipe page
    And I open the shopping list
    Then the shopping list should show 2 items
    And the shopping list item "vanilla" should show quantity "0.5 teaspoon"
