@US16 @US21
Feature: Search pantry ingredients and use the active household profile

  @US16 @Core
  Scenario: Searching the pantry preserves an ingredient selection
    Given an active household with four servings and two pantry ingredients for Sous-Chef
    When I open the Sous-Chef from the dashboard
    And I select Rice in the Sous-Chef
    Then filtering the Sous-Chef pantry preserves the selected Rice

  @US21 @Core
  Scenario: Switching profiles updates the portions and the generation request
    Given two households with different Sous-Chef constraints
    When I open the Sous-Chef from the dashboard
    And I switch to the second household from the Sous-Chef
    Then the Sous-Chef servings field shows "2"
    When I select Rice in the Sous-Chef
    And I generate with a fixed recipe for 2 servings
    Then the request uses the second household constraints
