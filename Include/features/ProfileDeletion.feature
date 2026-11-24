# Falta implementart

@US04
Feature: Delete Household Profiles
  @AC01
  Scenario: User can delete a household profile
    Given I am a user with multiple household profiles
    When I open the profile menu
    And I click on the delete button
    And I confirm the deletion
    Then the selected household profile should no longer be displayed

  @AC02
  Scenario: User must confirm before deleting a profile
    Given I am a user with an existing household profile
    When I open the profile menu
    And I click on the delete button
    Then a confirmation dialog should be displayed

  @AC03
  Scenario: System switches to another profile when deleting the active profile
    Given I am a user with multiple household profiles
    And one household profile is active
    When I delete the active household profile
    And I confirm the deletion
    Then another available household profile should become active
