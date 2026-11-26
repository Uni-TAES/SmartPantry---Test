# Passes (Nov 24)
@US02 
Feature: US02 - Multiple household profiles

  Background:
    Given I am a returning user

  Scenario: Create a new profile with all fields
    When I open the profile management screen
    And I choose to create a new profile
    And I enter "Kids" as the new profile name
    And I select 2 servings for the new profile
    And I select "Vegetarian" as the new profile dietary lifestyle
    And I enter "Peanuts" as the new profile allergies
    And I enter "Mushrooms" as the new profile excluded ingredients
    And I save the new profile
    Then the profile "Kids" should appear in the list of profiles
    And the household should have 2 profiles
    And the stored profile "Kids" should have 2 servings

  Scenario: Set a newly created profile as active immediately
    When I open the profile management screen
    And I choose to create a new profile
    And I enter "Kids" as the new profile name
    And I select no food allergies
    And I confirm no excluded ingredients
    And I toggle the active profile switch
    And I save the new profile
    Then the profile "Kids" should be the active profile
    And the profile "My Household" should not be the active profile

  Scenario: Create a profile without making it active
    When I open the profile management screen
    And I choose to create a new profile
    And I enter "Guests" as the new profile name
    And I uncheck the option to set the new profile as active
    And I select no food allergies
    And I confirm no excluded ingredients
    And I save the new profile
    Then the profile "Guests" should appear in the list of profiles
    And the profile "My Household" should be the active profile

  Scenario: Reject a profile without a name
    When I open the profile management screen
    And I choose to create a new profile
    And I select no food allergies
    And I confirm no excluded ingredients
    And I save the new profile
    Then I should see the profile error "Profile name is required."
    And the household should have 1 profiles

  Scenario: A created profile persists after reloading the page
    When I open the profile management screen
    And I choose to create a new profile
    And I enter "Kids" as the new profile name
    And I select no food allergies
    And I confirm no excluded ingredients
    And I save the new profile
    And I reload the page
    Then the profile "Kids" should appear in the list of profiles