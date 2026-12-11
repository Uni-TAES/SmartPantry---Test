@US63
Feature: Validate imported files
  As a household user
  I want the app to check an import file before using it
  So that a wrong file never breaks or overwrites my data

  Background:
    Given I am a returning user
    And I open the data import settings

  @Core
  Scenario: Accept a valid SmartPantry export file
    When I pick a valid SmartPantry export file
    Then the import file should be accepted as valid

  @Negative
  Scenario: Reject a file that is not valid JSON
    When I pick a file that is not valid JSON
    Then the import error should say "The file is not valid JSON."

  @Negative
  Scenario: Reject a JSON file that is not a SmartPantry export
    When I pick a JSON file that is not a SmartPantry export
    Then the import error should say "This file is not a SmartPantry export."

  @Negative
  Scenario: Reject an export from a newer version of the app
    When I pick an export file from a newer version of SmartPantry
    Then the import error should say "newer version of SmartPantry"

  @Negative
  Scenario: Reject an export whose active profile is not in the file
    When I pick an export file whose active profile is missing
    Then the import error should say "The active profile is not in the file."

  @Negative
  Scenario: A rejected file does not change my saved data
    Given I remember the saved profiles
    When I pick a file that is not valid JSON
    Then the import error should say "The file is not valid JSON."
    And the saved profiles should not have changed