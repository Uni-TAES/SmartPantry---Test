# All Tests passing Nov 24

@US04
Feature: Delete Household Profiles
  @AC01
  Scenario: User can delete a household profile
    Given I am a returning user with multiple profiles
    When I open the profile menu
    And I click on the delete button
    And I confirm the deletion
    Then the selected household profile should no longer be displayed

  @AC02
  Scenario: User must confirm before deleting a profile
    # Must use this step def as users with a single profile cant delete their profile @AC04
    Given I am a returning user with multiple profiles 
    When I open the profile menu
    And I click on the delete button
    Then a confirmation dialog should be displayed

  @AC03
  Scenario: System switches to another profile when deleting the active profile
    Given I am a returning user with multiple profiles
    And one household profile is active
    When I open the profile menu
    And I delete the active household profile
    And I confirm the deletion
    Then another available household profile should become active

  @AC04
  Scenario: User cannot delete their only household profile
    Given I am a returning user
    When I open the profile menu
    Then the delete button should be disabled