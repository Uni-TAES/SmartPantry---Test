@US62
Feature: Import data by merging
  As a household user
  I want to add the content of an import file to what I already have
  So that I do not lose anything that is already in the app

  @Core
  Scenario: Merging adds the new items and keeps the existing ones
    Given I am a returning user
    And the app has the shopping item "Milk" of 1 "l"
    And I remember the active profile
    And I open the data import settings
    When I pick an export file with the shopping item "Eggs" of 6 "units"
    And I choose the "merge" import mode
    And I start the import
    Then the merge summary for "shoppingItems" should say "1 added"
    And the shopping list should contain "Milk" and "Eggs"
    And the active profile should not have changed

  @Core
  Scenario: When an item is in both, the existing one is kept by default
    Given I am a returning user
    And the app has the shopping item "Milk" of 1 "l"
    And I open the data import settings
    When I pick an export file with the shopping item "Milk" of 5 "l"
    And I choose the "merge" import mode
    And I start the import
    Then the merge summary for "shoppingItems" should say "1 skipped"
    And the shopping item "Milk" should have quantity 1

  @Core
  Scenario: When an item is in both, I can choose the imported one
    Given I am a returning user
    And the app has the shopping item "Milk" of 1 "l"
    And I open the data import settings
    When I pick an export file with the shopping item "Milk" of 5 "l"
    And I choose the "merge" import mode
    And I choose to use the imported item when both have it
    And I start the import
    Then the merge summary for "shoppingItems" should say "1 updated"
    And the shopping item "Milk" should have quantity 5

  @Core
  Scenario: The conflict choice is only offered when merging
    Given I am a returning user
    And I open the data import settings
    When I pick an export file with the shopping item "Eggs" of 6 "units"
    And I choose the "overwrite" import mode
    Then the conflict choice should not be offered
    When I choose the "merge" import mode
    Then the conflict choice should be offered with the existing item selected