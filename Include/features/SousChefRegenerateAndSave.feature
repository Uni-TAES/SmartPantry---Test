@US37 @US39
Feature: Regenerate and save Sous-Chef recipes

  Background:
    Given an active household with four servings and two pantry ingredients for Sous-Chef
    When I open the Sous-Chef from the dashboard

  @US37 @Core
  Scenario: An alternative uses the original request after the form changes
    When I select Rice in the Sous-Chef
    And I enter the Sous-Chef preference "Keep it mild."
    And I generate a recipe with a second response ready for an alternative
    And I change the Sous-Chef servings to "2"
    And I enter the Sous-Chef preference "Make it spicy."
    And I select Carrots in the Sous-Chef
    And I request another Sous-Chef recipe
    Then the alternative uses the original Sous-Chef request and previous title

  @US39 @Core
  Scenario: A saved generated recipe can be reopened after reloading the recipe book
    When I select Rice in the Sous-Chef
    And I generate with a fixed recipe for 4 servings
    And I save the generated recipe without a collection
    And I open the recipe book and reload it
    Then I can open the saved generated recipe and see its cooking instructions
