@US33 @US41
Feature: Recover from Sous-Chef generation failures and adjust recipe servings
  As a household user
  I want to recover from failed generation and choose portions for this recipe
  So that I can keep my ingredient selection and household defaults

  Background:
    Given an active household with four servings and two pantry ingredients for Sous-Chef
    When I open the Sous-Chef from the dashboard

  @US33 @Core
  Scenario: A timeout lets me retry with the same ingredients and servings
    When I select Rice in the Sous-Chef
    And I change the Sous-Chef servings to "2"
    And I generate with a simulated timeout followed by a successful recipe
    Then I see a timeout message and can try again
    When I retry generation without editing the form
    Then both generation requests contain the same ingredients and servings
    And the Sous-Chef recipe shows "2 servings"

  @US41 @Core
  Scenario: Changing servings affects this recipe only and leaves the household default unchanged
    Then the Sous-Chef servings field shows "4"
    When I select Rice in the Sous-Chef
    And I change the Sous-Chef servings to "2"
    And I generate with a fixed recipe for 2 servings
    Then the recipe request uses 2 servings
    And the Sous-Chef recipe shows "2 servings"
    When I reload the Sous-Chef page
    Then the Sous-Chef servings field shows "4"

  @US33 @Core
  Scenario: An explicit no-recipe response suggests changing ingredients and keeps the selection
    When I select Rice in the Sous-Chef
    And I generate with an explicit no-recipe response
    Then I see guidance to change ingredients and Rice stays selected
