@US80
Feature: Barcode scanning fallbacks

  Background:
    Given I am a returning user
    And I navigate to the Pantry page

  @AC01 @camera-denied
  Scenario: Fallback options are shown when camera permission is denied
    Given camera access is denied
    When I open the barcode scanner
    Then the scanner fallback options should be visible
    And the manual barcode entry option should be available
    And the image upload option should be available

  @AC01 @camera-unavailable
  Scenario: Fallback options are shown when no camera is available
    Given no camera is available
    When I open the barcode scanner
    Then the scanner fallback options should be visible
    And the manual barcode entry option should be available

  @AC01 @camera-error
  Scenario: Fallback options remain available after a camera error
    Given camera access fails with an unexpected error
    When I open the barcode scanner
    Then the scanner fallback options should be visible

  @AC02 @image-upload
  Scenario: User can open the image picker from the add product menu
    When I open the image upload option
    Then the barcode image input should be available

  @AC02 @image-upload @valid-barcode
  Scenario: A valid barcode image is decoded and product lookup starts
    When I upload the image "dr-pepper-ean13.png"
    Then the product lookup should start

  @AC02 @image-upload @no-barcode
  Scenario: An image without a barcode is rejected with a useful error
    When I upload the image "image-without-barcode.png"
    Then an image barcode error should be displayed
    And no product should be added to the pantry

  @AC03 @manual-entry
  Scenario: User can open manual barcode entry from the scanner
    When I open the barcode scanner
    And I choose manual barcode entry
    Then the manual barcode input should be visible

  @AC03 @manual-entry @valid-barcode
  Scenario: A valid manually entered barcode starts product lookup
    When I open the barcode scanner
    And I choose manual barcode entry
    And I enter barcode "5010102100015"
    And I submit the manual barcode
    Then the product lookup should start

  @AC03 @manual-entry @whitespace
  Scenario: Manual barcode entry trims surrounding whitespace
    When I open the barcode scanner
    And I choose manual barcode entry
    And I enter barcode "  5010102100015  "
    And I submit the manual barcode
    Then the product lookup should start

  @AC03 @manual-entry @empty
  Scenario: Empty manual barcode input is not submitted
    When I open the barcode scanner
    And I choose manual barcode entry
    And I submit the manual barcode
    Then the manual barcode input should show a validation error

  @AC03 @manual-entry @invalid
  Scenario: Invalid manual barcode is rejected
    When I open the barcode scanner
    And I choose manual barcode entry
    And I enter barcode "abc"
    And I submit the manual barcode
    Then the invalid barcode should be rejected

  @AC03 @manual-entry @not-found
  Scenario: A well-formed barcode with no product match shows the not found state
    When I open the barcode scanner
    And I choose manual barcode entry
    And I enter barcode "0000000000000"
    And I submit the manual barcode
    Then the product not found dialog should be displayed

  @AC04 @retry
  Scenario: User can retry after a barcode is not found
    When I open the barcode scanner
    And I choose manual barcode entry
    And I enter barcode "0000000000000"
    And I submit the manual barcode
    And I choose to scan again
    Then the barcode scanner should be open
    And no product should be added to the pantry

  @AC04 @retry
  Scenario: User can switch to manual entry after camera permission is denied
    Given camera access is denied
    When I open the barcode scanner
    And I choose manual barcode entry
    Then the manual barcode input should be visible

  @AC04 @confirmation
  Scenario: Product found through manual entry can be confirmed
    When I open the barcode scanner
    And I choose manual barcode entry
    And I enter barcode "5010102100015"
    And I submit the manual barcode
    Then the product confirmation should be displayed

  @AC04 @confirmation @prefill
  Scenario: Confirming a scanned product opens a prefilled product form
    When I open the barcode scanner
    And I choose manual barcode entry
    And I enter barcode "5010102100015"
    And I submit the manual barcode
    And I confirm the found product
    And I select the product category "Fridge"
    Then the add product form should be prefilled with "Dr pepper reg imp"

  @AC04 @confirmation @add
  Scenario: Confirmed product can be added to the pantry
    When I open the barcode scanner
    And I choose manual barcode entry
    And I enter barcode "5010102100015"
    And I submit the manual barcode
    And I confirm the found product
    And I complete the product form with storage "Fridge"
    And US80 I save the product
    Then the pantry should contain "Dr pepper reg imp"

  @AC04 @cancel
  Scenario: Closing the scanner fallback does not add a product
    When I open the barcode scanner
    And I close the barcode scanner
    Then no product should be added to the pantry

  @AC04 @regression
  Scenario: Opening and closing the barcode scanner repeatedly remains stable
    When I open the barcode scanner
    And I close the barcode scanner
    And I open the barcode scanner
    Then the barcode scanner should be open
    And no product should be added to the pantry
