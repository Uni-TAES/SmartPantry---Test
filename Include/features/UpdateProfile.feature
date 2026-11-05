@US03
Feature: Update a household profile
  As a user
  I want to edit an existing household profile
  So that its serving needs and dietary restrictions stay up to date

  Background:
    Given two saved households are available for profile editing

  @Core
  Scenario: Open the editor from the profile page with the saved values
    When I open Update Profile from the active profile page
    Then the editor should display the saved household values

  @Core
  Scenario Outline: Save a supported serving count
    When I open Update Profile from the active profile page
    And I change the profile serving count to <servings>
    And I save the edited household
    Then the profile page should show "Serving count" as "<servings>"
    And the saved household should have <servings> servings

    Examples:
      | servings |
      | 1        |
      | 2        |
      | 4        |
      | 6        |

  @Core
  Scenario Outline: Save a supported dietary lifestyle
    When I open Update Profile from the active profile page
    And I change the profile dietary lifestyle to "<lifestyle>"
    And I save the edited household
    Then the profile page should show "Dietary lifestyle" as "<lifestyle>"
    And the saved household should have lifestyle "<lifestyle>"

    Examples:
      | lifestyle  |
      | None       |
      | Vegetarian |
      | Vegan      |

  @Core
  Scenario: Add and remove allergies individually
    When I open Update Profile from the active profile page
    And I add "  Milk  " to the profile allergies using the button
    And I add "Eggs" to the profile allergies using Enter
    And I remove "Peanuts" from the profile allergies
    Then the profile allergies editor should contain exactly "Milk, Eggs"
    When I save the edited household
    Then the profile page should show "Allergies" as "Milk, Eggs"
    And the saved profile allergies should be exactly "Milk, Eggs"

  @Core
  Scenario: Add and remove excluded ingredients individually
    When I open Update Profile from the active profile page
    And I add "  Olives  " to the profile excluded ingredients using the button
    And I add "Onions" to the profile excluded ingredients using Enter
    And I remove "Mushrooms" from the profile excluded ingredients
    Then the profile excluded ingredients editor should contain exactly "Olives, Onions"
    When I save the edited household
    Then the profile page should show "Excluded ingredients" as "Olives, Onions"
    And the saved profile excluded ingredients should be exactly "Olives, Onions"

  @Regression
  Scenario: Ignore empty and duplicate allergy entries
    When I open Update Profile from the active profile page
    And I add "   " to the profile allergies using the button
    And I add "Peanuts" to the profile allergies using the button
    Then the profile allergies editor should contain exactly "Peanuts"
    When I save the edited household
    Then the saved profile allergies should be exactly "Peanuts"

  @Regression
  Scenario: Ignore empty and duplicate excluded ingredient entries
    When I open Update Profile from the active profile page
    And I add "   " to the profile excluded ingredients using the button
    And I add "Mushrooms" to the profile excluded ingredients using the button
    Then the profile excluded ingredients editor should contain exactly "Mushrooms"
    When I save the edited household
    Then the saved profile excluded ingredients should be exactly "Mushrooms"

  @Core
  Scenario: Save a household with no allergies or excluded ingredients
    When I open Update Profile from the active profile page
    And I remove "Peanuts" from the profile allergies
    And I remove "Mushrooms" from the profile excluded ingredients
    And I save the edited household
    Then the profile page should show "Allergies" as "None"
    And the profile page should show "Excluded ingredients" as "None"
    And the saved profile allergies should be exactly ""
    And the saved profile excluded ingredients should be exactly ""

  @Core
  Scenario: Save all dietary changes and keep them after a reload
    When I open Update Profile from the active profile page
    And I change the profile serving count to 6
    And I change the profile dietary lifestyle to "Vegan"
    And I add "Soy" to the profile allergies using the button
    And I add "Olives" to the profile excluded ingredients using the button
    Then no household changes should have been persisted yet
    When I save the edited household
    Then a profile update confirmation should be visible
    And the edited household should keep its identity and the other household unchanged
    When I reload the profile page
    Then the profile page should show "Serving count" as "6"
    And the profile page should show "Dietary lifestyle" as "Vegan"
    And the profile page should show "Allergies" as "Peanuts, Soy"
    And the profile page should show "Excluded ingredients" as "Mushrooms, Olives"
    When I open Update Profile from the active profile page
    Then the profile serving count input should be "6"
    And the profile lifestyle input should be "Vegan"
    And the profile allergies editor should contain exactly "Peanuts, Soy"
    And the profile excluded ingredients editor should contain exactly "Mushrooms, Olives"

  @Core
  Scenario: Cancel does not persist edits or list mutations
    When I open Update Profile from the active profile page
    And I change the profile serving count to 2
    And I change the profile dietary lifestyle to "Vegan"
    And I remove "Peanuts" from the profile allergies
    And I add "Milk" to the profile allergies using the button
    And I remove "Mushrooms" from the profile excluded ingredients
    Then no household changes should have been persisted yet
    When I cancel editing the household
    Then no household changes should have been persisted yet
    And the profile page should show "Serving count" as "4"
    And the profile page should show "Allergies" as "Peanuts"
    And the profile page should show "Excluded ingredients" as "Mushrooms"
    When I open Update Profile from the active profile page
    Then the editor should display the saved household values

  @Regression
  Scenario: Editing an inactive household does not modify or activate another one
    When I open the editor for the other saved household
    And I change the profile serving count to 6
    And I change the profile dietary lifestyle to "Vegan"
    And I save the edited household
    Then only the other household should have the new serving count and lifestyle
    And the profile heading should be "Family Household"
    When I open the editor for the other saved household
    Then the profile serving count input should be "6"
    And the profile lifestyle input should be "Vegan"

  @Regression
  Scenario: Do not persist a partial update when storage fails
    When I open Update Profile from the active profile page
    And I change the profile serving count to 6
    And saving household data is temporarily unavailable
    And I submit the household changes without leaving the editor
    Then the editor should show "Storage unavailable" as an error
    And no household changes should have been persisted yet
    When household storage is available again
    And I save the edited household
    Then the profile page should show "Serving count" as "6"

  @Regression
  Scenario: An unknown household cannot be edited
    When I navigate to the editor of an unknown household
    Then the editor should show "Profile not found." as an error
    And no household changes should have been persisted yet

  @ProfileName
  Scenario Outline: Save and display a normalized household name
    When I open Update Profile from the active profile page
    And I change the profile name to "<input>"
    And I save the edited household
    Then the profile heading should be "<expected>"
    And the saved household name should be "<expected>"
    When I reload the profile page
    Then the profile heading should be "<expected>"
    When I open Update Profile from the active profile page
    Then the profile name input should be "<expected>"

    Examples:
      | input             | expected          |
      | Weekend Household | Weekend Household |
      |                   | My Household      |

  @ProfileName
  Scenario: Trim whitespace around a household name
    When I open Update Profile from the active profile page
    And I change the profile name to "  Family Holidays  "
    And I save the edited household
    Then the profile heading should be "Family Holidays"
    And the saved household name should be "Family Holidays"

  @ProfileName
  Scenario: A whitespace-only name falls back to My Household
    When I open Update Profile from the active profile page
    And I replace the profile name with whitespace only
    And I save the edited household
    Then the profile heading should be "My Household"
    And the saved household name should be "My Household"

  @ProfileName
  Scenario: Cancel does not rename the household
    When I open Update Profile from the active profile page
    And I change the profile name to "Unsaved name"
    And I cancel editing the household
    Then the profile heading should be "Family Household"
    And no household changes should have been persisted yet
