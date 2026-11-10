@US08
Feature: US08 - Display pantry items on the dashboard

  Background:
    Given I am a returning user

  Scenario: Empty state when there are no pantry items
    Given the pantry has no items
    When I access the dashboard
    Then I should see the empty pantry message

  Scenario: Pantry items are displayed with their details
    Given the pantry has the item "Milk" stored in "Fridge" with quantity "2" and unit "liters"
    When I access the dashboard
    Then the pantry list should show 1 items
    And the pantry item "Milk" should show storage "Fridge", quantity "2" and unit "liters"
    And the pantry item "Milk" should show an expiration date

  Scenario: The dashboard updates when an item is added
    Given the pantry has no items
    When I access the dashboard
    And I add the item "Yogurt" stored in "Fridge" with quantity "4" and unit "units" through the form
    Then the pantry list should show 1 items
    And the pantry item "Yogurt" should show storage "Fridge", quantity "4" and unit "units"