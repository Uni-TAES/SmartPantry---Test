@US11
Feature: Add Pantry Items
	@AC1
	Scenario: User can open an item creation modal from the dashboard
		Given I am a returning user
		And I am on the dashboard page
		When I click the "Add Item" button
		Then I see the "Add Modal" modal
		