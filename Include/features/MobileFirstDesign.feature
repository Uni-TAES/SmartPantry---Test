@US76
Feature: Mobile first application design
  As a household user
  I want the application to be designed primarily for mobile devices
  So that I can comfortably manage my pantry, shopping list and recipes on the go

  @Core
  Scenario Outline: The main pages fit the screen of a phone
    Given I am a returning user
    And I use a phone screen of <width> by <height> pixels
    When I open the "<page>" page on the phone
    Then the mobile navigation should be shown instead of the desktop one
    And the page should not scroll sideways

    Examples:
      | width | height | page          |
      | 360   | 640    | dashboard     |
      | 360   | 640    | pantry        |
      | 390   | 844    | shopping-list |
      | 390   | 844    | recipes       |
      | 430   | 932    | dashboard     |
      | 430   | 932    | pantry        |

  Scenario: The main navigation items are large enough to touch
    Given I am a returning user
    And I use a phone screen of 390 by 844 pixels
    When I open the "dashboard" page on the phone
    Then every main navigation item should be at least 44 pixels wide and tall

  Scenario: The primary action of the shopping list is large enough to touch
    Given I am a returning user
    And I use a phone screen of 390 by 844 pixels
    When I open the "shopping-list" page on the phone
    Then the "shopping-list-add-first" control should be at least 44 pixels tall

  Scenario: Forms open as a sheet at the bottom of the screen
    Given I am a returning user
    And I use a phone screen of 390 by 844 pixels
    When I open the "shopping-list" page on the phone
    And I tap the "shopping-list-add-first" control on the phone
    Then the "shopping-item-dialog" dialog should be a sheet at the bottom of the screen
    And the "shopping-item-save" control should be in the lower half of the screen