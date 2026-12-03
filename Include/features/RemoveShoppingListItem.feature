@US54
Feature: Remove a shopping list item

  @AC01
  Scenario: An unchecked item can be removed
    Given I am a user on the shopping list page with the item "Milk"
    When I remove the shopping list item "Milk"
    And I confirm the shopping list item removal
    Then the item "Milk" should not be in the shopping list

  @AC01
  Scenario: A checked item can be removed
    Given I am a user on the shopping list page with the purchased item "Eggs"
    When I remove the shopping list item "Eggs"
    And I confirm the shopping list item removal
    Then the item "Eggs" should not be in the shopping list

  @AC02
  Scenario: The application requests confirmation before removal
    Given I am a user on the shopping list page with the item "Milk"
    When I remove the shopping list item "Milk"
    Then I should be asked to confirm removing "Milk" from the shopping list
    And the item "Milk" should still be in the shopping list

  @AC03
  Scenario: Confirming removes only the selected item
    Given I am a user on the shopping list page with the items "Milk" and "Bread"
    When I remove the shopping list item "Milk"
    And I confirm the shopping list item removal
    Then the item "Milk" should not be in the shopping list
    And the item "Bread" should still be in the shopping list

  @AC04
  Scenario: Cancelling keeps the item unchanged
    Given I am a user on the shopping list page with the item "Milk"
    When I remove the shopping list item "Milk"
    And I cancel the shopping list item removal
    Then the item "Milk" should still be in the shopping list
    And the item "Milk" should have the status "To buy"

  @AC05
  Scenario: Removing an item does not modify pantry stock
    Given I am a user on the shopping list page with the item "Milk"
    When I remove the shopping list item "Milk"
    And I confirm the shopping list item removal
    Then the item "Milk" should not be in the shopping list
    And the pantry stock should be unchanged by the shopping list removal

  @AC06
  Scenario: The removal persists after restarting the application
    Given I am a user on the shopping list page with the items "Milk" and "Bread"
    When I remove the shopping list item "Milk"
    And I confirm the shopping list item removal
    And I restart the application on the shopping list
    Then the item "Milk" should not be in the shopping list
    And the item "Bread" should still be in the shopping list
