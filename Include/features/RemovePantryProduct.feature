# Passes (Nov 24)

@US17
Feature: US17 - Remove a product from the pantry

  Background:
    Given I am a returning user
    And I have the pantry products "Milk" and "Eggs"

  Scenario: Ask for confirmation before removing a product
    When I request the removal of the product "Milk"
    Then I should see the removal confirmation for "Milk"

  Scenario: Confirm the removal
    When I request the removal of the product "Milk"
    And I confirm the removal
    Then the product "Milk" should not be in the pantry list
    And the product "Eggs" should be in the pantry list

  Scenario: Cancel the removal
    When I request the removal of the product "Milk"
    And I cancel the removal
    Then the product "Milk" should be in the pantry list

  Scenario: The removal persists after reloading the page
    When I request the removal of the product "Milk"
    And I confirm the removal
    And I reload the page
    Then the product "Milk" should not be in the pantry list