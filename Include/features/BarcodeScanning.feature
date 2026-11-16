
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
	  
 	Scenario: Scan invalid barcode
	    Given I open the browser with barcode image "Data Files/barcodes/invalid-barcode.y4m"
	    And I am a returning user
	    And I am on the dashboard page
	    When I navigate to the Pantry page
	    And I open the add product menu
	    And I select Scan barcode
	    Then the product not found message should be displayed
	    And no product confirmation should be displayed


	  
	Scenario: Add scanned product to pantry
	  Given I open the browser with barcode image "Data Files/barcodes/dr-pepper.y4m"
	  And I am a returning user
	  And I am on the dashboard page
	  When I navigate to the Pantry page
	  And I open the add product menu
	  And I select Scan barcode
	  And the product scanned should match "Dr Pepper"
	  And I confirm the scanned product
	  And I enter the storage location "Pantry"
	  And I add the scanned product to the pantry
	  # this is a strange name, as it comes from openfoodfacts
	  Then the product "Dr pepper reg imp" should be added to the pantry 