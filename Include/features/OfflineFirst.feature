@US77
Feature: Offline first
  As a household user
  I want the application to work reliably offline
  So that I can use it even without a connection

  @Core
  Scenario: No offline notice while I am online
    Given I am a returning user
    And the screen is phone sized
    When I open the app at "/dashboard"
    Then the offline notice should not be shown

  @Core
  Scenario: I am told when the connection is lost and when it returns
    Given I am a returning user
    And the screen is phone sized
    When I open the app at "/dashboard"
    And my phone loses its connection
    Then the offline notice should be shown
    When my phone gets its connection back
    Then the offline notice should not be shown

  @Core
  Scenario: My shopping list is available offline
    Given I am a returning user
    And my shopping list has "Milk"
    And the screen is phone sized
    When I open the app at "/dashboard"
    And my phone loses its connection
    And I go to the shopping list from the navigation
    Then the shopping list should show "Milk"
    And the app should not have needed the network

  @Core
  Scenario: I can add to my shopping list offline
    Given I am a returning user
    And my shopping list has "Milk"
    And the screen is phone sized
    When I open the app at "/dashboard"
    And my phone loses its connection
    And I go to the shopping list from the navigation
    And I add the shopping item "Eggs"
    Then the shopping list should show "Milk"
    And the shopping list should show "Eggs"
    And the app should not have needed the network