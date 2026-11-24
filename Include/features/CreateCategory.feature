@US19
Feature: Create a category in the product form

  @AC01
  Scenario: Category creation is available inside the add product modal
    Given I am a user on the pantry page
    When I open the add product modal
    Then I should see the option to create a category

  @AC01
  Scenario: Category creation is available inside the edit product modal
    Given I am a user with a seeded product in the pantry
    When I open the details of the seeded product
    And I open the edit form of the product
    Then I should see the option to create a category

  @AC02
  Scenario: New category is selected without losing the rest of the form data
    Given I am a user on the pantry page
    When I open the add product modal
    And I fill the product name with "Quinoa"
    And I create the category "Grains"
    Then the category "Grains" should be selected
    And the product name should still be "Quinoa"

  @AC03
  Scenario: Created category is available for future products
    Given I am a user on the pantry page
    When I open the add product modal
    And I create the category "Grains"
    And I fill in the required product details
    And I submit the product form
    And I open the add product modal
    Then the category "Grains" should be available in the category list

  @AC04
  Scenario: Category cannot be created with an empty name
    Given I am a user on the pantry page
    When I open the add product modal
    And I create the category ""
    Then the category should be rejected and not saved

  @AC05
  Scenario: Category cannot be created with a duplicate name
    Given I am a user on the pantry page with the category "Grains"
    When I open the add product modal
    And I create the category "  grains  "
    Then the category should be rejected and not saved
