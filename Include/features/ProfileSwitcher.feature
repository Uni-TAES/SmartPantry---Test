# Passes (Nov 24)

@US05
Feature: Household Profile Switching
   	As a user,
  	I want to switch the active household profile from the dashboard header,
	So that I can quickly change whose constraints apply without leaving the main screen.

    
    Scenario: Display the active household profile in the dashboard header
        Given I am a returning user
        And I have multiple household profiles
        When I access the dashboard
        Then I should see a profile switcher component


	Scenario: Select a different household profile
	    Given I am a returning user
	    And I have multiple household profiles
	    When I access the dashboard
	    And I select the household profile "Weekend Household"
	    Then the profile switcher should display "Weekend Household"