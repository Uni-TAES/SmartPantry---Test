# Passes (Nov 20)

@US03
Feature: Update a household profile
  As a user
  I want to edit an existing household profile
  So that its serving needs and dietary restrictions stay up to date

  Background:
    Given two saved households are available for profile editing

  @Core
  Scenario: Load, update and reload all household preferences
    When I open Update Profile from the active profile page
    Then the editor should display the saved household values
    When I change the profile name to "  Family Holidays  "
    And I change the profile serving count to 6
    And I change the profile dietary lifestyle to "Vegan"
    And I update the dietary restriction lists
    Then no household changes should have been persisted yet
    When I save the edited household
    Then the profile heading should be "Family Holidays"
    And the updated household data should be saved without changing the other household
    When I reload the profile page
    Then the profile heading should be "Family Holidays"
    And the updated household data should be saved without changing the other household
    When I open Update Profile from the active profile page
    Then the editor should show the saved changes

  @Core
  Scenario: Cancel discards the name, preferences and list mutations
    When I open Update Profile from the active profile page
    And I change the profile name to "Unsaved name"
    And I change the profile serving count to 2
    And I change the profile dietary lifestyle to "None"
    And I update the dietary restriction lists
    Then no household changes should have been persisted yet
    When I cancel editing the household
    Then the profile heading should be "Family Household"
    And no household changes should have been persisted yet
    When I open Update Profile from the active profile page
    Then the editor should display the saved household values

  @Core
  Scenario: Explicitly confirm the absence of dietary restrictions
    When I open Update Profile from the active profile page
    And I confirm that I have no dietary restrictions
    And I save the edited household
    Then the saved household should have no dietary restrictions
    When I reload the profile page
    Then the saved household should have no dietary restrictions

  @Core
  Scenario: The required household name blocks an empty submission
    When I open Update Profile from the active profile page
    And I try to save an empty household name
    Then the required name field should block submission

  @ProfileName
  Scenario: A whitespace-only name falls back to My Household
    When I open Update Profile from the active profile page
    And I change the profile name to "   "
    And I save the edited household
    Then the profile heading should be "My Household"
    And the saved household name should be "My Household"
    When I reload the profile page
    Then the profile heading should be "My Household"

  @Regression
  Scenario: Editing an inactive household preserves the active household
    When I open the editor for the other saved household
    And I change the profile serving count to 6
    And I change the profile dietary lifestyle to "Vegan"
    And I save the edited household
    Then only the other household should have the new serving count and lifestyle
    And the profile heading should be "Family Household"

  @Regression
  Scenario: An unknown household cannot be edited
    When I navigate to the editor of an unknown household
    Then the editor should show "Profile not found." as an error
    And no household changes should have been persisted yet
