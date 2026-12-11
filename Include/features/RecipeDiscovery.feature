@US18 @US25
Feature: Pantry matches and active household filters in Recipe Discovery

  Background:
    Given a pantry with rice and two households for Recipe Discovery

  @US18 @Core
  Scenario: Best pantry match orders recipes by their available ingredients
    When I search for recipes with fixed pantry matches
    Then the recipe cards show their pantry match percentages
    When I sort recipes by best pantry match
    Then the recipe with the highest pantry match appears first

  @US25 @Core
  Scenario: Switching households refreshes recipes using the new profile restrictions
    When I search for recipes with a simulated empty result for the restricted household
    And I switch households from Recipe Discovery
    Then the new search uses the second household restrictions and explains the empty results
