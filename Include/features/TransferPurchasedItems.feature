@US59
Feature: US59 - Transfer purchased items into the pantry

  Background:
    Given I am a returning user

  Scenario: The transfer action is not available while no item is checked
    Given the shopping list has the item "Bread" with quantity "1" and unit "kg"
    When I open the shopping list
    Then the transfer action should not be available

  Scenario: The transfer action is available when an item is checked
    Given the shopping list has the purchased item "Milk" with quantity "2" and unit "liters"
    When I open the shopping list
    Then the transfer action should be available

  Scenario: The review lists only the checked items with their details
    Given the shopping list has the purchased item "Milk" with quantity "2" and unit "liters"
    And the shopping list has the item "Bread" with quantity "1" and unit "kg"
    When I open the shopping list
    And I open the transfer review
    Then the transfer review should list 1 item
    And the transfer review should list "Milk"
    And the transfer quantity of "Milk" should be "2"
    And the transfer unit of "Milk" should be "liters"

  Scenario: The category selector includes predefined and custom categories
    Given the pantry has the custom category "Cellar"
    And the shopping list has the purchased item "Milk" with quantity "2" and unit "liters"
    When I open the shopping list
    And I open the transfer review
    Then the category options for "Milk" should include "Fridge"
    And the category options for "Milk" should include "Freezer"
    And the category options for "Milk" should include "Pantry"
    And the category options for "Milk" should include "Cellar"

  Scenario: A missing category prevents confirmation and identifies the item
    Given the shopping list has the purchased item "Milk" with quantity "2" and unit "liters"
    And the shopping list has the purchased item "Eggs" with quantity "12" and unit "units"
    When I open the shopping list
    And I open the transfer review
    And I choose the category "Fridge" for "Milk" in the transfer
    And I confirm the transfer
    Then the transfer should show the error "Fix the highlighted items before confirming."
    And the category field of "Eggs" should be highlighted in the transfer
    And the category field of "Milk" should not be highlighted in the transfer
    And the pantry should be empty

  Scenario: An invalid quantity prevents confirmation
    Given the shopping list has the purchased item "Milk" with quantity "2" and unit "liters"
    When I open the shopping list
    And I open the transfer review
    And I choose the category "Fridge" for "Milk" in the transfer
    And I set the quantity of "Milk" to "0" in the transfer
    And I confirm the transfer
    Then the transfer row for "Milk" should show the error "Quantity must be a positive number"
    And the quantity field of "Milk" should be highlighted in the transfer
    And the pantry should be empty

  Scenario: A unit with numbers prevents confirmation
    Given the shopping list has the purchased item "Milk" with quantity "2" and unit "liters"
    When I open the shopping list
    And I open the transfer review
    And I choose the category "Fridge" for "Milk" in the transfer
    And I set the unit of "Milk" to "5kg" in the transfer
    And I confirm the transfer
    Then the transfer row for "Milk" should show the error "Unit must be text, without numbers"
    And the unit field of "Milk" should be highlighted in the transfer
    And the pantry should be empty

  Scenario: Confirming moves the checked items to the pantry
    Given the shopping list has the purchased item "Milk" with quantity "2" and unit "liters"
    And the shopping list has the item "Bread" with quantity "1" and unit "kg"
    When I open the shopping list
    And I open the transfer review
    And I choose the category "Fridge" for "Milk" in the transfer
    And I set the expiration date of "Milk" to "2030-01-15" in the transfer
    And I confirm the transfer
    Then the transfer dialog should be closed
    And the transfer success message should be "1 item moved to your pantry."
    And the shopping list should show 1 item
    And the pantry should contain "Milk" in category "Fridge" with quantity "2" and unit "liters"

  Scenario: Unchecked items remain unchanged
    Given the shopping list has the purchased item "Milk" with quantity "2" and unit "liters"
    And the shopping list has the item "Bread" with quantity "1" and unit "kg"
    When I open the shopping list
    And I open the transfer review
    And I choose the category "Fridge" for "Milk" in the transfer
    And I confirm the transfer
    Then the shopping list item "Bread" should be marked as to buy
    And the shopping list item "Bread" should show quantity "1 kg"

  Scenario: Cancelling leaves the shopping list and the pantry unchanged
    Given the shopping list has the purchased item "Milk" with quantity "2" and unit "liters"
    When I open the shopping list
    And I open the transfer review
    And I choose the category "Fridge" for "Milk" in the transfer
    And I cancel the transfer
    Then the transfer dialog should be closed
    And the shopping list should show 1 item
    And the shopping list item "Milk" should be marked as purchased
    And the pantry should be empty

  Scenario: The completed transfer persists after reloading the page
    Given the shopping list has the purchased item "Milk" with quantity "2" and unit "liters"
    And the shopping list has the item "Bread" with quantity "1" and unit "kg"
    When I open the shopping list
    And I open the transfer review
    And I choose the category "Fridge" for "Milk" in the transfer
    And I confirm the transfer
    And I reload the shopping list page
    Then the shopping list should show 1 item
    And the shopping list item "Bread" should be marked as to buy
    And the pantry should contain "Milk" in category "Fridge" with quantity "2" and unit "liters"