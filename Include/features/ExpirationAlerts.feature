# Tests passing Nov. 24

@US35
Feature: US35 - Display expiration alerts

  Background:
    Given I am a returning user

  Scenario: The dashboard shows the expiration alerts area
    When I access the dashboard
    Then I should see the expiration alerts area

  Scenario: Products expiring within 48 hours appear in the alerts
    Given the pantry has the product "Milk" expiring in 0 days
    And the pantry has the product "Yogurt" expiring in 1 day
    And the pantry has the product "Rice" expiring in 10 days
    When I access the dashboard
    Then the product "Milk" should appear in the expiring soon alerts
    And the product "Yogurt" should appear in the expiring soon alerts
    And the product "Rice" should not appear in the expiring soon alerts

  Scenario: Each alert shows the product name and its expiration date
    Given the pantry has the product "Yogurt" expiring in 1 day
    When I access the dashboard
    Then the expiring soon alert for "Yogurt" should show the date in 1 day

  Scenario: Expired products are shown separately
    Given the pantry has the product "Bread" that expired 2 days ago
    And the pantry has the product "Milk" expiring in 0 days
    When I access the dashboard
    Then the product "Bread" should appear in the expired alerts
    And the product "Bread" should not appear in the expiring soon alerts
    And the product "Milk" should not appear in the expired alerts

  Scenario: Empty state when no product is close to its expiration date
    Given the pantry has the product "Rice" expiring in 10 days
    When I access the dashboard
    Then I should see the no expiring products message