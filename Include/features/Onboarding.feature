# Passes (Nov 20)

@US01
Feature: Onboarding Household Profile

	@AC01
    Scenario: Display setup flow on first launch
        Given I am a new user
        When I launch the application for the first time
        Then I should see the household profile setup before the dashboard
    
    Scenario: Does not display setup flow for subsequent launches
    	Given I am a returning user
    	When I launch the application after onboarding
    	Then I should see the dashboard
    	
    @AC02
    Scenario: User can set typical serving count
    	Given I am a new user
    	When I launch the application for the first time
    	And I enter "Profile #1" as the household profile name
    	And I select 4 servings
    	And I add "Peanuts" as a food allergy
    	And I confirm no excluded ingredients
	    And I complete the household setup
    	Then the household profile should have 4 servings
    	
    @AC03
    Scenario: User can select dietary lifestyle
    	Given I am a new user
    	When I launch the application for the first time
    	And I enter "Profile #1" as the household profile name
    	And I select "Vegetarian" as dietary lifestyle
    	And I add "Peanuts" as a food allergy
    	And I confirm no excluded ingredients
    	And I complete the household setup
    	Then the household profile should have "Vegetarian" dietary lifestyle
    
    @AC04
	Scenario: User can add multiple food allergies
	    Given I am a new user
	    When I launch the application for the first time
    	And I enter "Profile #1" as the household profile name
	    And I add "Peanuts" as a food allergy
	    And I add "Milk" as a food allergy
    	And I confirm no excluded ingredients
	    And I complete the household setup
	    Then the household profile should contain the allergies "Peanuts" and "Milk"
	    
	    
    @AC05
	Scenario: User can add multiple excluded ingredients
	    Given I am a new user
	    When I launch the application for the first time
    	And I enter "Profile #1" as the household profile name
	    And I add "Peanuts" as a food allergy
	    And I add "Mushrooms" as an excluded ingredient
	    And I add "Olives" as an excluded ingredient
	    And I complete the household setup
	    Then the household profile should contain the excluded ingredients "Mushrooms" and "Olives"
	    
	    
	@AC06
	Scenario: Created household profile becomes the active default profile
	    Given I am a new user
	    When I launch the application for the first time
    	And I enter "Profile #1" as the household profile name
	    And I select 4 servings
	    And I select "Vegetarian" as dietary lifestyle
	    And I add "Peanuts" as a food allergy
	    And I add "Mushrooms" as an excluded ingredient
	    And I complete the household setup
	    Then the household profile should be saved
	    And the household profile should be the active default profile
	@AC07

    Scenario: User can confirm having no food allergies
        Given I am a new user
        When I launch the application for the first time
    	And I enter "Profile #1" as the household profile name
        And I select no food allergies
        And I confirm no excluded ingredients
        And I complete the household setup
        Then the household profile should have no food allergies


	Scenario: Selecting no food allergies disables the input and clears existing allergies
	
	    Given I am a new user
        When I launch the application for the first time
        
	    And I add "Peanuts" as a food allergy
	    When I select no food allergies
	    Then the food allergies input should be disabled
	    And the existing food allergies should be removed

    @AC08
    Scenario: User can set a custom household profile name
        Given I am a new user
        When I launch the application for the first time
        And I enter "Family Holidays" as the household profile name
        And I add "Peanuts" as a food allergy
        And I confirm no excluded ingredients
        And I complete the household setup
        Then the household profile should have the name "Family Holidays"