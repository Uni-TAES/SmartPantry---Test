# The Spoonacular API is replaced by fixed responses in the browser, so these
# tests use no API quota and always get the same recipes. The app still needs
# VITE_SPOONACULAR_API_KEY in its .env.local (any value works).

@US10
Feature: US10 - Search recipes based on pantry stock

  Background:
    Given I am a returning user
    And the pantry contains the products "Egg, Milk, Rice"

  Scenario: The recipe screen shows the pantry products used in the search
    When I open the recipe discovery screen
    Then the recipe search should use the pantry ingredients "Egg, Milk, Rice"

  Scenario: The search sends the current pantry stock to the recipe API
    When I open the recipe discovery screen
    And I search for recipes
    Then the recipe API should have been asked for recipes with "Egg,Milk,Rice"

  Scenario: Results are displayed as recipe cards with name, image and summary
    When I open the recipe discovery screen
    And I search for recipes
    Then I should see 3 recipe cards
    And the recipe card "Baked Custard" should show an image
    And the recipe card "Baked Custard" should show the summary "Creamy baked custard."

  Scenario: A loading state is shown while results are being fetched
    Given the recipe API takes 2 seconds to answer
    When I open the recipe discovery screen
    And I search for recipes
    Then I should see the recipe loading state
    And I should see 3 recipe cards
    And I should not see the recipe loading state

  Scenario: Each card shows the pantry ingredients used and the missing ones
    When I open the recipe discovery screen
    And I search for recipes
    Then the recipe card "Baked Custard" should use 2 of my ingredients
    And the recipe card "Baked Custard" should be missing "brown sugar, vanilla"
    And the recipe card "Rice Pudding" should show that nothing is missing

  Scenario: An unavailable API shows a message and the user can retry
    Given the recipe API is unavailable
    When I open the recipe discovery screen
    And I search for recipes
    Then I should see the recipe error "We could not load recipes right now"
    When the recipe API becomes available again
    And I retry the recipe search
    Then I should see 3 recipe cards

  Scenario: No results shows a message and the user can retry
    Given the recipe API returns no recipes
    When I open the recipe discovery screen
    And I search for recipes
    Then I should see the no recipes found message
    When the recipe API becomes available again
    And I retry the recipe search
    Then I should see 3 recipe cards

  Scenario: Reaching the daily API limit shows a clear message
    Given the recipe API daily limit has been reached
    When I open the recipe discovery screen
    And I search for recipes
    Then I should see the recipe error "The daily limit of recipe searches has been reached"

  Scenario: An empty pantry asks the user to add products first
    Given the pantry contains no products
    When I open the recipe discovery screen
    Then I should see the empty pantry message on the recipe screen
    And the recipe search button should be disabled

  Scenario: View recipe opens the recipe page inside SmartPantry
    When I open the recipe discovery screen
    And I search for recipes
    And I open the recipe "Baked Custard"
    Then I should see the recipe page for "Baked Custard"
    And the recipe page should list 4 ingredients
    And the recipe page ingredient "eggs" should be in the pantry
    And the recipe page ingredient "brown sugar" should be missing

  Scenario: The search results are kept when coming back from a recipe
    When I open the recipe discovery screen
    And I search for recipes
    And I open the recipe "Baked Custard"
    And I go back to the recipe results
    Then I should see 3 recipe cards
