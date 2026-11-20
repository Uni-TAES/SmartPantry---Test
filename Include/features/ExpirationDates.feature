# Passed (Nov 20)
@US30
Feature: Track pantry expiration dates
  Products keep their selected calendar date and show consistent expiration warnings.

  Scenario: Classify products and show consistent dashboard alerts
    Given US30 has a household with products covering each expiration state
    Then US30 cards and details show the appropriate expiration indicators
    And US30 dashboard alerts separate expiring and expired products
    When US30 reloads the dashboard
    Then US30 cards and details show the appropriate expiration indicators
    And US30 dashboard alerts separate expiring and expired products

  Scenario: Create and edit an expiration date without losing the selected day
    Given US30 has a household with an empty pantry
    When US30 creates a product with a summer expiration date
    Then US30 keeps the selected date after reloading
    When US30 cancels an expiration date change
    Then US30 keeps the selected date after reloading
    When US30 saves an expired date
    Then US30 keeps the selected date after reloading
    And US30 shows the edited product as expired in its card and alerts
    When US30 removes the expiration date
    Then US30 keeps the selected date after reloading
    And US30 shows no expiration warning for the edited product
