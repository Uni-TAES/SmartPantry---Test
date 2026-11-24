# Passes (Nov 20)

@US08
Feature: US08 - Display pantry items on the dashboard

  Background:
    Given I am a returning user

  Scenario: Empty state when there are no pantry items
    Given the pantry has no items
    When I access the dashboard
    Then I should see the empty pantry message
    And the dashboard should show 0 products

  Scenario: A pantry item is displayed with its details
    Given the pantry has the item "Milk" stored in "Fridge" with quantity "2" and unit "liters"
    When I access the dashboard
    Then the dashboard should show 1 product
    And the dashboard product "Milk" should show storage "Fridge", quantity "2" and unit "liters"
    And the dashboard product "Milk" should show an expiration date

  Scenario: All registered items are listed
    Given the pantry has the items "Milk" and "Eggs"
    When I access the dashboard
    Then the dashboard should show 2 products
    And the dashboard should list the products "Milk" and "Eggs"