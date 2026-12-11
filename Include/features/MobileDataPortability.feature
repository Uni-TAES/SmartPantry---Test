@US81
Feature: Export, import and switch profiles on mobile
  As a household user
  I want to export and import my data and switch profiles on my phone
  So that I can manage my household comfortably on mobile

  @Core
  Scenario: Share the export file from a phone
    Given I am a returning user
    And my phone screen is 390 by 844 pixels
    And I open the data import settings
    And my phone can share files
    When I export my data from the phone
    Then the export should be shared as a JSON file

  @Core
  Scenario: Cancelling the share sheet shows no message
    Given I am a returning user
    And my phone screen is 390 by 844 pixels
    And I open the data import settings
    And my phone can share files
    And I cancel the share sheet
    When I export my data from the phone
    Then no export message should be shown

  @Core
  Scenario: Without sharing support the export is downloaded
    Given I am a returning user
    And my phone screen is 390 by 844 pixels
    And I open the data import settings
    And downloads are recorded instead of saved
    When I export my data from the phone
    Then the export should be downloaded as a JSON file

  @Core
  Scenario: Merge an import file on a phone screen
    Given I am a returning user
    And my phone screen is 390 by 844 pixels
    And the app has the shopping item "Milk" of 1 "l"
    And I open the data import settings
    When I pick an export file with the shopping item "Eggs" of 6 "units"
    And I choose the "merge" import mode
    And I start the import
    Then the merge summary for "shoppingItems" should say "1 added"
    And the shopping list should contain "Milk" and "Eggs"

  @Core
  Scenario: Switch household profile from the phone menu
    Given I am a returning user with multiple profiles
    And my phone screen is 390 by 844 pixels
    When I open the dashboard on my phone
    And I switch to the profile "Weekend Household" from the phone menu
    Then the phone menu should show "Weekend Household" as the active profile