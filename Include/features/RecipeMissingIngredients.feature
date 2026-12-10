@US26
Feature: Confirm how many missing recipe ingredients were added

  @Core
  Scenario: Adding missing ingredients twice reports zero new items on the second click
    Given a pantry with rice and two households for Recipe Discovery
    When I search for recipes with fixed pantry matches
    And I add the missing ingredients from Garlic rice
    Then Recipe Discovery reports one ingredient added
    When I add the missing ingredients from Garlic rice
    Then Recipe Discovery reports zero new ingredients and one updated entry
    And the shopping list contains only one garlic entry with the combined quantity
