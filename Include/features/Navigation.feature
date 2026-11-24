# Passes (Nov 20)

@US85
Feature: Navigate between application pages
  As a household user
  I want to navigate between the main pages on desktop and mobile
  So that I can access my dashboard, pantry and profiles

  @Core
  Scenario Outline: Navigate through the main pages and preserve the active page after reload
    Given a saved household is available on the "<layout>" layout
    When I use navigation to open "pantry"
    Then the "pantry" page and navigation item should be active
    When I use navigation to open "profile"
    Then the "profile" page and navigation item should be active
    When I use navigation to open "dashboard"
    Then the "dashboard" page and navigation item should be active
    When I reload the navigation page
    Then the "dashboard" page and navigation item should be active
    And navigation should not change saved household data

    Examples:
      | layout  |
      | desktop |
      | mobile  |

  @Core
  Scenario Outline: Keep Profile active on household management pages
    Given a saved household is available on the "<layout>" layout
    When I use navigation to open "profile"
    And I open household management
    Then Profile navigation should stay active on "/profiles"
    When I open the new household page
    Then Profile navigation should stay active on "/profiles/new"
    When I visit the saved household editor
    Then Profile navigation should stay active on "/profiles/us85-household/edit"
    When I use navigation to open "pantry"
    Then the "pantry" page and navigation item should be active
    And navigation should not change saved household data

    Examples:
      | layout  |
      | desktop |
      | mobile  |

  @Core
  Scenario Outline: Hide navigation during onboarding and protect pages without a household
    Given a new user opens the application on the "<layout>" layout
    Then onboarding should be displayed without navigation
    When I visit Pantry directly without a household
    Then onboarding should be displayed without navigation

    Examples:
      | layout  |
      | desktop |
      | mobile  |

  @Core
  Scenario: The desktop app name returns to Dashboard
    Given a saved household is available on the "desktop" layout
    When I use navigation to open "pantry"
    And I click the SmartPantry brand
    Then the "dashboard" page and navigation item should be active
    And navigation should not change saved household data
