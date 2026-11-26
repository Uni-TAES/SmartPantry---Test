@US57
Feature: US57 - Mark and unmark purchased items

  Background:
    Given I am a returning user

  Scenario: Each item provides a control to mark it as purchased
    Given the shopping list has the item "Milk" with quantity "2" and unit "liters"
    When I open the shopping list
    Then the shopping list item "Milk" should have a purchase checkbox

  Scenario: Mark an item as purchased
    Given the shopping list has the item "Milk" with quantity "2" and unit "liters"
    When I open the shopping list
    And I mark the shopping list item "Milk" as purchased
    Then the shopping list item "Milk" should be marked as purchased

  Scenario: Purchased items are visually distinguishable from items to buy
    Given the shopping list has the item "Milk" with quantity "2" and unit "liters"
    And the shopping list has the purchased item "Eggs"
    When I open the shopping list
    Then the shopping list item "Eggs" should be shown as crossed out
    And the shopping list item "Milk" should not be shown as crossed out

  Scenario: Unmark a purchased item
    Given the shopping list has the purchased item "Eggs"
    When I open the shopping list
    And I unmark the shopping list item "Eggs" as purchased
    Then the shopping list item "Eggs" should be marked as to buy

  Scenario: Marking an item as purchased does not move it to the pantry
    Given the shopping list has the item "Milk" with quantity "2" and unit "liters"
    When I open the shopping list
    And I mark the shopping list item "Milk" as purchased
    Then the shopping list should show 1 item
    And the pantry should not contain "Milk"

  Scenario: Purchase status persists after reloading the page
    Given the shopping list has the item "Milk" with quantity "2" and unit "liters"
    When I open the shopping list
    And I mark the shopping list item "Milk" as purchased
    And I reload the shopping list page
    Then the shopping list item "Milk" should be marked as purchased