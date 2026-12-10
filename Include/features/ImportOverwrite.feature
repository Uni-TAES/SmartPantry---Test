@US60
Feature: Import data by overwriting
  As a household user
  I want to replace everything in the app with the content of an import file
  So that I can restore a complete backup

  @Core
  Scenario: Importing is only possible after choosing how to import
    Given I am a returning user
    And I open the data import settings
    When I pick an export file with the shopping item "Eggs" of 6 "units"
    Then the import button should be disabled
    When I choose the "overwrite" import mode
    Then the import button should be enabled

  @Core
  Scenario: Overwriting asks for confirmation and can be cancelled
    Given I am a returning user
    And the app has the shopping item "Milk" of 1 "l"
    And I open the data import settings
    When I pick an export file with the shopping item "Eggs" of 6 "units"
    And I choose the "overwrite" import mode
    And I start the import
    Then the replace confirmation should be shown
    When I cancel replacing my data
    Then the data should not be reported as imported
    And the shopping list should contain only "Milk"

  @Core
  Scenario: Confirming the overwrite replaces all my data with the file
    Given I am a returning user
    And the app has the shopping item "Milk" of 1 "l"
    And I open the data import settings
    When I pick an export file with the shopping item "Eggs" of 6 "units"
    And I choose the "overwrite" import mode
    And I start the import
    And I confirm replacing my data
    Then the data should be reported as imported
    And the shopping list should contain only "Eggs"
    And the saved profiles should be only "Imported Household"
    And the active profile should be "import-profile"

  @Negative
  Scenario: A file without profiles is refused and nothing is replaced
    Given I am a returning user
    And the app has the shopping item "Milk" of 1 "l"
    And I open the data import settings
    When I pick an export file without profiles
    And I choose the "overwrite" import mode
    And I start the import
    And I confirm replacing my data
    Then the import failed message should say "The file has no profiles, so nothing was imported."
    And the shopping list should contain only "Milk"