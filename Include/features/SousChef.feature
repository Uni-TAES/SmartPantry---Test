@US13 @US27
Feature: Open the AI Sous-Chef and generate a structured recipe
  As a household user
  I want to turn selected pantry ingredients into a recipe
  So that I can cook with ingredients I already have

  @Core
  Scenario: Opening the Sous-Chef directly without a household redirects to onboarding
    Given no household profile is saved for Sous-Chef
    When I visit the Sous-Chef directly
    Then I see household onboarding instead of the Sous-Chef

  @Core
  Scenario: The dashboard opens the Sous-Chef and generates a recipe from the selected ingredient and active profile
    Given an active household with four servings and two pantry ingredients for Sous-Chef
    When I open the Sous-Chef from the dashboard
    Then I can see the pantry ingredients and generation is disabled until I select one
    When I select only Rice and generate using a fixed recipe response
    Then the recipe request contains only Rice and the active household constraints
    And the recipe shows its title, portions, times, measured ingredient and ordered steps
