# Passes (Nov 24)

@US50andUS51
Feature: US50 and US51 - Shopping list

  Background:
    Given I am a returning user

  Scenario: An empty list explains itself and offers to add an item
    Given the shopping list has no items
    When I open the shopping list
    Then I should see the empty shopping list message
    And I should see the option to add the first shopping item

  Scenario: Items show their name, purchase status, quantity and unit
    Given the shopping list has the item "Milk" with quantity "2" and unit "liters"
    And the shopping list has the purchased item "Eggs"
    When I open the shopping list
    Then the shopping list should show 2 items
    And the shopping list item "Milk" should show quantity "2 liters"
    And the shopping list item "Milk" should be marked as to buy
    And the shopping list item "Eggs" should be marked as purchased

  Scenario: Saved items remain after reloading the page
    Given the shopping list has the item "Milk" with quantity "2" and unit "liters"
    When I open the shopping list
    And I reload the shopping list page
    Then the shopping list should show 1 item
    And the shopping list item "Milk" should show quantity "2 liters"

  Scenario: Add an item with only a name
    Given the shopping list has no items
    When I open the shopping list
    And I open the add shopping item form
    And I enter "Bread" as the shopping item name
    And I save the shopping item
    Then the shopping list should show 1 item
    And the shopping list item "Bread" should be marked as to buy

  Scenario: Add an item with quantity and unit
    Given the shopping list has no items
    When I open the shopping list
    And I open the add shopping item form
    And I enter "Milk" as the shopping item name
    And I enter "2" as the shopping item quantity
    And I enter "liters" as the shopping item unit
    And I save the shopping item
    Then the shopping list item "Milk" should show quantity "2 liters"

  Scenario: A whitespace-only name prevents saving
    Given the shopping list has no items
    When I open the shopping list
    And I open the add shopping item form
    And I enter "   " as the shopping item name
    And I save the shopping item
    Then I should see the shopping item error "Name is required"

  Scenario: A quantity of zero prevents saving
    Given the shopping list has no items
    When I open the shopping list
    And I open the add shopping item form
    And I enter "Milk" as the shopping item name
    And I enter "0" as the shopping item quantity
    And I save the shopping item
    Then I should see the shopping item error "Quantity must be greater than zero"

  Scenario: Cancelling does not create an item
    Given the shopping list has no items
    When I open the shopping list
    And I open the add shopping item form
    And I enter "Bread" as the shopping item name
    And I cancel adding the shopping item
    Then the shopping list should show 0 items

  Scenario: A new item is still there after reloading the page
    Given the shopping list has no items
    When I open the shopping list
    And I open the add shopping item form
    And I enter "Bread" as the shopping item name
    And I save the shopping item
    And I reload the shopping list page
    Then the shopping list should show 1 item