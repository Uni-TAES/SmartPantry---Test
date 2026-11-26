# Tests passing Nov. 25

@US52
Feature: US52 - Edit a shopping list item

  Background:
    Given I am a returning user
    And US52 has an isolated shopping list with purchased Milk and unpurchased Bread
    When I open the shopping list

  Scenario: Save edits without duplicates and preserve both purchase states after reload
    When I edit shopping item "Milk" in US52
    Then the US52 edit form contains "Milk", "2" and "liters"
    When I enter "Oat milk" as the shopping item name
    And I enter "3" as the shopping item quantity
    And I enter "bottles" as the shopping item unit
    And I save the shopping item
    Then the US52 edit form is closed
    When I edit shopping item "Bread" in US52
    Then the US52 edit form contains "Bread", "" and ""
    When I enter "Wholemeal bread" as the shopping item name
    And I enter "2" as the shopping item quantity
    And I enter "loaves" as the shopping item unit
    And I save the shopping item
    Then the US52 edit form is closed
    When I reload the shopping list page
    Then the shopping list should show 2 items
    And the shopping list item "Oat milk" should show quantity "3 bottles"
    And the shopping list item "Oat milk" should be marked as purchased
    And the shopping list item "Wholemeal bread" should show quantity "2 loaves"
    And the shopping list item "Wholemeal bread" should be marked as to buy
    And US52 saved items retain their original IDs and purchase states

  Scenario: Cancel leaves saved details unchanged and adding starts with empty fields
    When I edit shopping item "Milk" in US52
    And I enter "Unsaved milk" as the shopping item name
    And I enter "9" as the shopping item quantity
    And I enter "boxes" as the shopping item unit
    And I cancel adding the shopping item
    Then the US52 edit form is closed
    When I reload the shopping list page
    Then US52 original shopping items are unchanged
    When I edit shopping item "Milk" in US52
    Then the US52 edit form contains "Milk", "2" and "liters"
    When I cancel adding the shopping item
    Then the US52 edit form is closed
    When I open the add shopping item form
    Then the US52 add form is empty

  Scenario: Invalid edits keep saved data intact and optional fields can be cleared
    When I edit shopping item "Milk" in US52
    Then these US52 edits are rejected without changing saved items:
      | name | quantity | unit   | error                               |
      |      | 2        | liters | Name is required                    |
      | Milk | 0        | liters | Quantity must be greater than zero  |
      | Milk | -1       | liters | Quantity must be greater than zero  |
      | Milk | abc      | liters | Quantity must be a number           |
      | Milk | 2        | 5kg    | Unit must be text, without numbers   |
      | Milk |          | liters | Enter a quantity for the unit       |
    When I enter "Milk" as the shopping item name
    And I clear the optional shopping item fields in US52
    And I save the shopping item
    Then the US52 edit form is closed
    When I reload the shopping list page
    Then the shopping list should show 2 items
    And US52 Milk has no optional quantity or unit and remains purchased
