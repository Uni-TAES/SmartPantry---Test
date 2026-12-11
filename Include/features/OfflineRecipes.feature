@US91

Feature: Offline saved recipes

  As a household user
  I want my saved recipes to remain available without an internet connection
  So that I can use them in the kitchen even when I am offline

  Background:
    Given I am a returning user

  @Core
  Scenario: Save a complete recipe and use it offline
    Given the Spoonacular recipe fixture is available
    When I save the fixture recipe for offline use
    Then the full recipe should be stored offline
    And the recipe should be saved in the recipe book
    When I create a recipe collection named "Offline favourites"
    And I add the saved recipe to that collection
    And I mark the saved recipe as prepared
    And I enable offline mode and reload the application
    Then the recipe book should still contain the saved recipe
    And the collection should still contain the saved recipe
    And the preparation count should be preserved
    When I open the saved recipe details
    Then the complete recipe details should load offline
    When I start cooking the saved recipe
    Then Cook Mode should display the first cooking step
    And no Spoonacular requests should be made while using the cached recipe

  @Core
  Scenario: Open a cached recipe after restarting the application offline
    Given the Spoonacular recipe fixture is available
    When I save the fixture recipe for offline use
    And I enable offline mode and reload the application
    When I open the saved recipe details
    Then the complete recipe details should load offline
    And no Spoonacular requests should be made while using the cached recipe

  @Negative
  Scenario: Do not request an uncached AI recipe from Spoonacular
    Given the application is offline
    When I open an uncached AI recipe
    Then Recipe unavailable message should be displayed
    And no Spoonacular requests should be made

  @Negative
  Scenario: An uncached Spoonacular recipe cannot be loaded offline
    Given the application is offline
    When I open an uncached Spoonacular recipe
    Then Recipe unavailable message should be displayed
    And a Spoonacular request should have been attempted