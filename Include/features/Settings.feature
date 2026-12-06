@US53 @US56
Feature: Settings page
  As a household user
  I want to see my profiles and export my data from Settings
  So that I know which profile is active and I can keep a backup

  @US53 @Core
  Scenario: See my profiles and the active one in Settings
    Given I am a returning user with multiple profiles
    When I open the settings page
    Then the settings page should list the profile "My Household"
    And the settings page should list the profile "Weekend Household"
    And the profile "My Household" should be marked as active
    And the profile "Weekend Household" should not be marked as active

  @US56 @Core
  Scenario: Export my data
    Given I am a returning user
    When I open the settings page
    And I export my data
    Then the export success message should be displayed
    And the exported file should contain the profile "My Household"