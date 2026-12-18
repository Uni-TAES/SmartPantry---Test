@US94
Feature: Installable app
  As a household user
  I want to install SmartPantry on my phone and open it without a connection
  So that I can use it in the kitchen or at the shop

  Background:
    Given the production build is open

  Scenario: The app declares a web manifest
    Then the page should link a web app manifest
    And the manifest should name the app "SmartPantry" and open it standalone

  Scenario: The manifest has the icons needed to install the app
    Then the manifest should declare a "192x192" icon, a "512x512" icon and a maskable icon
    And every icon in the manifest should be reachable

  Scenario: The service worker takes control of the app
    When the service worker has been activated
    And I reload the app
    Then the service worker should be controlling the page

  Scenario: The app shell is stored for offline use
    When the service worker has been activated
    Then the offline storage should contain the app page and the icons

  Scenario: The pages still open while the service worker is in control
    Given the household is set up
    And the screen is phone sized
    When the service worker has been activated
    And I open the installed app at "/pantry"
    Then the service worker should be controlling the page
    And the app navigation should be shown