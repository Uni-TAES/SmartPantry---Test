# test passed (Nov 20)

@US15
Feature: Edit an existing product

  @AC01
  Scenario: Edit form is pre-filled with the product data
    Given I am a user with a product in the pantry
    When I open the product details
    And I click on the edit product button
    Then the edit form should show the current product data

  @AC02
  Scenario: User can edit a product
    Given I am a user with a product in the pantry
    When I open the product details
    And I click on the edit product button
    And I change the product name to "Oat Milk"
    And I save the product
    Then the product list should show "Oat Milk"

  @AC03
  Scenario: Product cannot be saved without a name
    Given I am a user with a product in the pantry
    When I open the product details
    And I click on the edit product button
    And I clear the product name
    And I save the product
    Then the product should not be changed