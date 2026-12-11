@US76.1
Feature: Dashboard and recipe polish
  As a user
  I want the dashboard to suggest recipes and give me a shortcut to the Sous-Chef
  So that I can start cooking without searching

  Scenario: The dashboard suggests three recipes
    Given a household with a "None" diet and no allergies
    When I go to the dashboard
    Then I should see 3 suggested recipes

  Scenario Outline: The suggested recipes follow the diet of the household
    Given a household with a "<diet>" diet and no allergies
    When I go to the dashboard
    Then the first suggested recipe should be "<recipe>"

    Examples:
      | diet       | recipe                                                  |
      | None       | Easy Slow Cooker Chicken Tortilla Soup                  |
      | Vegetarian | Pasta with Garlic, Scallions, Cauliflower & Breadcrumbs |
      | Vegan      | Cauliflower, Brown Rice, and Vegetable Fried Rice       |

  Scenario: No recipes are suggested to a household with allergies
    Given a household with a "None" diet that is allergic to "peanuts"
    When I go to the dashboard
    Then I should see 0 suggested recipes

  Scenario: The dashboard shortcut opens the Sous-Chef
    Given a household with a "None" diet and no allergies
    When I go to the dashboard
    And I use the Sous-Chef shortcut
    Then the Sous-Chef page should be displayed
