# The Spoonacular API is replaced by fixed responses in the browser, so these
# tests use no API quota and always get the same recipes. The app still needs
# VITE_SPOONACULAR_API_KEY in its .env.local (any value works).
# The API returns: Baked Custard, Egg Fried Rice, Rice Pudding (in this order).

@US23
Feature: US23 - Prioritize recipes that use expiring ingredients

  Background:
    Given I am a returning user

  Scenario: Recipes using ingredients expiring within 48 hours are ranked higher
    Given the pantry has the product "Egg" expiring in 30 days
    And the pantry has the product "Rice" expiring in 30 days
    And the pantry has the product "Milk" expiring in 1 day
    When I open the recipe discovery screen
    And I search for recipes
    Then the recipe cards should be in the order "Baked Custard, Rice Pudding, Egg Fried Rice"

  Scenario: Those recipes are marked and show which expiring ingredients they use
    Given the pantry has the product "Egg" expiring in 30 days
    And the pantry has the product "Rice" expiring in 30 days
    And the pantry has the product "Milk" expiring in 1 day
    When I open the recipe discovery screen
    And I search for recipes
    Then the recipe card "Baked Custard" should be marked as using expiring "milk"
    And the recipe card "Rice Pudding" should be marked as using expiring "milk"
    And the recipe card "Egg Fried Rice" should not be marked as using expiring ingredients

  Scenario: Recipes with no expiring ingredients are still displayed after them
    Given the pantry has the product "Egg" expiring in 30 days
    And the pantry has the product "Rice" expiring in 30 days
    And the pantry has the product "Milk" expiring in 1 day
    When I open the recipe discovery screen
    And I search for recipes
    Then I should see 3 recipe cards
    And the recipe card "Egg Fried Rice" should be the last recipe card

  Scenario: Products expiring later than 48 hours do not change the order
    Given the pantry has the product "Egg" expiring in 30 days
    And the pantry has the product "Rice" expiring in 30 days
    And the pantry has the product "Milk" expiring in 5 days
    When I open the recipe discovery screen
    And I search for recipes
    Then the recipe cards should be in the order "Baked Custard, Egg Fried Rice, Rice Pudding"
    And no recipe card should be marked as using expiring ingredients

  Scenario: Expired products are not treated as expiring soon
    Given the pantry has the product "Egg" expiring in 30 days
    And the pantry has the product "Rice" expiring in 30 days
    And the pantry has the product "Milk" that expired 2 days ago
    When I open the recipe discovery screen
    And I search for recipes
    Then no recipe card should be marked as using expiring ingredients
