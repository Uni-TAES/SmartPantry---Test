
Feature: Barcode scanning

  Scenario: Open barcode scanner from FAB
    Given I am a returning user
    And I am on the dashboard page
    When I navigate to the Pantry page
    And I open the add product menu
    And I select Scan barcode
    Then the barcode scanner should be visible

    
	Scenario: Open barcode scanner from FAB
	  Given I open the browser with barcode image "Data Files/barcodes/dr-pepper.y4m"
	  And I am a returning user
	  And I am on the dashboard page
	  When I navigate to the Pantry page
	  And I open the add product menu
	  And I select Scan barcode
	  Then the product scanned should match "Dr Pepper"