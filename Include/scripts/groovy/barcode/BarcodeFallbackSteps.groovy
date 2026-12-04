
package barcode

import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable

import groovy.json.JsonOutput
import groovy.json.JsonSlurper


import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import selectors.Selectors

/**
 * US80 - Barcode scanning fallbacks.
 *
 * All element selectors use the shared Selectors.byTestId() utility.
 */
class BarcodeFallbackSteps {

    private static final String PROFILE_ID = 'barcode-test-profile'

    private String getBaseUrl() {
        return GlobalVariable.G_APP_URL?.toString()?.replaceAll('/+$', '')
    }

    // SELECTORS

    private TestObject byTestId(String id) {
        return Selectors.byTestId(id)
    }

    private TestObject barcodeScannerAction() {
        return byTestId('add-product-barcode')
    }

    private TestObject imageUploadAction() {
        return byTestId('add-product-photo')
    }

    private TestObject manualEntryAction() {
        return byTestId('manual-barcode-entry')
    }

    private TestObject manualBarcodeInput() {
        return byTestId('manual-barcode-input-field')
    }

    private TestObject manualBarcodeSubmit() {
        return byTestId('manual-barcode-submit')
    }

    private TestObject photoInput() {
        return byTestId('barcode-photo-input')
    }

    private TestObject productNameInput() {
        return byTestId('product-name')
    }

    private TestObject productConfirmation() {
        return byTestId('product-confirmation')
    }

    private TestObject notFoundDialog() {
        return byTestId('product-not-found-dialog')
    }

    private TestObject loadingIndicator() {
        return byTestId('product-loading')
    }

    private TestObject lookupError() {
        return byTestId('product-lookup-error')
    }

    private TestObject retryAction() {
        return byTestId('product-not-found-scan-again')
    }

    private TestObject confirmProductAction() {
        return byTestId('confirm-product')
    }

    private TestObject productCategorySelect() {
        return byTestId('product-category-select')
    }

    private TestObject saveProductAction() {
        return byTestId('add-product-save')
    }

    private TestObject closeScannerAction() {
        return byTestId('barcode-scanner-cancel')
    }

    private TestObject manualBarcodeError() {
        return byTestId('manual-barcode-error')
    }

    private TestObject scannerDialog() {
        return byTestId('barcode-scanner-dialog')
    }

    // HELPERS

    private boolean isDisabled(TestObject object) {
        return WebUI.executeJavaScript(
            """
            return !!arguments[0].disabled ||
                arguments[0].getAttribute('aria-disabled') === 'true'
            """,
            [WebUI.findWebElement(object)]
        ) as Boolean
    }

    private Map parseStored(String key, Map fallback = [:]) {
        String raw = WebUI.executeJavaScript(
            "return window.localStorage.getItem(arguments[0])",
            [key]
        ) as String

        if (!raw) return fallback

        def parsed = new JsonSlurper().parseText(raw)

        // The Pinia persisted state in this project is double-encoded.
        if (parsed instanceof String) {
            parsed = new JsonSlurper().parseText(parsed)
        }

        return parsed instanceof Map ? parsed as Map : fallback
    }

    private Map pantryState() {
        return parseStored('pantry', [products: [], categories: []])
    }

    private List pantryProducts() {
        return (pantryState().products ?: []) as List
    }

    private String fixture(String filename) {
        return RunConfiguration.getProjectDir() +
            '/Data Files/Barcode/' +
            filename
    }

    private void seedPantryPage() {
        WebUI.openBrowser('')
        WebUI.navigateToUrl(getBaseUrl() + '/')
        WebUI.waitForPageLoad(20)

        String now = new Date().toInstant().toString()

        def profile = [
            id: PROFILE_ID,
            name: 'Barcode Test Household',
            servingCount: 4,
            dietaryLifestyle: 'None',
            allergies: [],
            excludedIngredients: [],
            noAllergies: true,
            noExcludedIngredients: true,
            isDefault: true,
            createdAt: now,
            updatedAt: now
        ]

        def profiles = [
            profiles: [profile],
            activeProfileId: PROFILE_ID
        ]

        def pantry = [
            products: [],
            categories: [
                [id: 'category-fridge', name: 'Fridge']
            ]
        ]

        String profilesJson = JsonOutput.toJson(JsonOutput.toJson(profiles))
        String pantryJson = JsonOutput.toJson(JsonOutput.toJson(pantry))

        WebUI.executeJavaScript(
            """
            localStorage.setItem('profiles', arguments[0]);
            localStorage.setItem('pantry', arguments[1]);
            """,
            [profilesJson, pantryJson]
        )

        WebUI.navigateToUrl(getBaseUrl() + '/pantry')
        WebUI.waitForPageLoad(20)

        WebUI.waitForElementVisible(
            byTestId('toggle-add-product-menu'),
            15
        )
    }

    private void openFabMenu() {
        TestObject trigger = byTestId('toggle-add-product-menu')

        WebUI.waitForElementClickable(trigger, 10)
        WebUI.click(trigger)
    }

    private void waitForLookupOutcome(int seconds = 30) {
        long deadline = System.currentTimeMillis() + seconds * 1000L

        while (System.currentTimeMillis() < deadline) {
            boolean found = WebUI.waitForElementPresent(
                productConfirmation(),
                1,
                FailureHandling.OPTIONAL
            )

            boolean notFound = WebUI.waitForElementPresent(
                notFoundDialog(),
                1,
                FailureHandling.OPTIONAL
            )

            boolean error = WebUI.waitForElementPresent(
                lookupError(),
                1,
                FailureHandling.OPTIONAL
            )

            if (found || notFound || error) return

            WebUI.delay(1)
        }

        throw new AssertionError(
            'Barcode lookup did not reach a confirmation, not-found, or error state'
        )
    }

    private void diagnose(String label) {
        println("---- BARCODE FALLBACK DIAGNOSTICS: ${label} ----")
        println('URL: ' + WebUI.getUrl())

        def testIds = WebUI.executeJavaScript(
            """
            return Array.from(document.querySelectorAll('[data-testid]'))
                .map(element => element.getAttribute('data-testid'))
                .join(', ')
            """,
            []
        )

        println('data-testid values: ' + testIds)

        def buttons = WebUI.executeJavaScript(
            """
            return Array.from(document.querySelectorAll('button'))
                .map(button =>
                    (button.getAttribute('data-testid') || '') +
                    ' :: ' +
                    button.innerText.trim()
                )
                .join(' | ')
            """,
            []
        )

        println('Buttons: ' + buttons)
        WebUI.takeScreenshot()
    }

    // GIVEN

    @Given('I am a household user on the pantry page')
    def householdUserOnPantryPage() {
        seedPantryPage()
    }

    @Given('camera access is denied')
    def denyCameraAccess() {
        WebUI.executeJavaScript(
            """
            Object.defineProperty(navigator, 'mediaDevices', {
                configurable: true,
                value: {
                    getUserMedia: () => Promise.reject(
                        new DOMException('Permission denied', 'NotAllowedError')
                    )
                }
            });
            """,
            []
        )
    }

    @Given('no camera is available')
    def noCameraAvailable() {
        WebUI.executeJavaScript(
            """
            Object.defineProperty(navigator, 'mediaDevices', {
                configurable: true,
                value: {
                    getUserMedia: () => Promise.reject(
                        new DOMException('No camera found', 'NotFoundError')
                    )
                }
            });
            """,
            []
        )
    }

	
	@When("I navigate to the Pantry page")
	def nav_to_pantry_page() {
		WebUI.navigateToUrl(GlobalVariable.G_APP_URL + '/pantry')
	}
	
    @Given('camera access fails with an unexpected error')
    def cameraUnexpectedError() {
        WebUI.executeJavaScript(
            """
            Object.defineProperty(navigator, 'mediaDevices', {
                configurable: true,
                value: {
                    getUserMedia: () => Promise.reject(
                        new Error('Simulated camera failure')
                    )
                }
            });
            """,
            []
        )
    }

    // WHEN

    @When('I open the barcode scanner')
    def openBarcodeScanner() {
        openFabMenu()

        WebUI.waitForElementClickable(barcodeScannerAction(), 10)
        WebUI.click(barcodeScannerAction())

        WebUI.delay(2)
        diagnose('barcode scanner opened')
    }

    @When('I open the image upload option')
    def openImageUpload() {
        openFabMenu()

        WebUI.waitForElementClickable(imageUploadAction(), 10)
        WebUI.click(imageUploadAction())

        WebUI.waitForElementPresent(photoInput(), 10)
    }

    @When('I choose manual barcode entry')
    def chooseManualEntry() {
        // Some scanner states render the manual form immediately.
        // Others expose a button that expands it.
        if (!WebUI.waitForElementVisible(
            manualBarcodeInput(),
            2,
            FailureHandling.OPTIONAL
        )) {
            WebUI.waitForElementClickable(manualEntryAction(), 10)
            WebUI.click(manualEntryAction())
        }

        WebUI.waitForElementVisible(manualBarcodeInput(), 10)
    }

    @When('I enter barcode {string}')
    def enterBarcode(String barcode) {
        WebUI.waitForElementVisible(manualBarcodeInput(), 10)

        WebUI.clearText(manualBarcodeInput())

        if (barcode != '') {
            WebUI.setText(manualBarcodeInput(), barcode)
        }
    }

    @When('I submit the manual barcode')
    def submitManualBarcode() {
        WebUI.waitForElementPresent(manualBarcodeSubmit(), 10)

        if (!isDisabled(manualBarcodeSubmit())) {
            WebUI.click(manualBarcodeSubmit())
            WebUI.delay(1)
        } else {
            println(
                'Manual barcode submit is disabled for the current input, ' +
                'as expected for invalid/empty values.'
            )
        }
    }

    @When('I upload the image {string}')
    def uploadBarcodeImage(String filename) {
        // Open the image picker if it is not already available.
        if (!WebUI.waitForElementPresent(
            photoInput(),
            2,
            FailureHandling.OPTIONAL
        )) {
            openImageUpload()
        }

        WebUI.executeJavaScript(
            """
            const input = document.querySelector(
                '[data-testid="barcode-photo-input"]'
            );

            if (input) {
                input.classList.remove('hidden');
                input.style.display = 'block';
            }
            """,
            []
        )

        WebUI.uploadFile(photoInput(), fixture(filename))

        waitForLookupOutcome(35)
    }

    @When('I choose to scan again')
    def chooseScanAgain() {
        WebUI.waitForElementClickable(retryAction(), 10)
        WebUI.click(retryAction())
    }

    @When('I confirm the found product')
	def confirmFoundProduct() {
	    WebUI.waitForElementClickable(confirmProductAction(), 10)
	    WebUI.click(confirmProductAction())
	
	    WebUI.waitForElementVisible(productNameInput(), 10)
	}

    @When('I complete the product form with storage {string}')
    def completeProductForm(String category) {
        TestObject categorySelect = productCategorySelect()

        WebUI.waitForElementVisible(categorySelect, 10)

        WebUI.selectOptionByLabel(
            categorySelect,
            category,
            false
        )
    }

    @When('US80 I save the product')
    def saveProduct() {
        TestObject save = saveProductAction()

        WebUI.waitForElementClickable(save, 10)
        WebUI.click(save)

        WebUI.waitForElementNotPresent(
            save,
            15,
            FailureHandling.OPTIONAL
        )
    }

    @When('I close the barcode scanner')
    def closeBarcodeScanner() {
        TestObject close = closeScannerAction()

        WebUI.waitForElementClickable(close, 10)
        WebUI.click(close)
    }

    // THEN

    @Then('the scanner fallback options should be visible')
    def verifyScannerFallbacksVisible() {
        boolean visible =
            WebUI.waitForElementVisible(
                manualBarcodeInput(),
                5,
                FailureHandling.OPTIONAL
            ) ||
            WebUI.waitForElementPresent(
                manualEntryAction(),
                5,
                FailureHandling.OPTIONAL
            )

        if (!visible) {
            diagnose('scanner fallback options missing')
        }

        assert visible :
            'Manual-entry fallback was not visible after the camera failure'
    }

    @Then('the manual barcode entry option should be available')
    def verifyManualEntryAvailable() {
        boolean available =
            WebUI.waitForElementVisible(
                manualBarcodeInput(),
                3,
                FailureHandling.OPTIONAL
            ) ||
            WebUI.waitForElementPresent(
                manualEntryAction(),
                5,
                FailureHandling.OPTIONAL
            )

        assert available :
            'Manual barcode entry was not available'
    }

    @Then('the image upload option should be available')
    def verifyImageUploadAvailable() {
        boolean visible =
            WebUI.waitForElementVisible(
                imageUploadAction(),
                3,
                FailureHandling.OPTIONAL
            ) ||
            WebUI.waitForElementVisible(
                photoInput(),
                3,
                FailureHandling.OPTIONAL
            )

        if (!visible) {
            // The image action may live in the pantry's add-product menu
            // rather than inside the scanner dialog.
            if (WebUI.waitForElementPresent(
                closeScannerAction(),
                2,
                FailureHandling.OPTIONAL
            )) {
                WebUI.click(closeScannerAction())
            }

            openFabMenu()

            visible = WebUI.waitForElementVisible(
                imageUploadAction(),
                5,
                FailureHandling.OPTIONAL
            )
        }

        assert visible :
            'No visible image upload action was available'
    }

    @Then('the barcode image input should be available')
    def verifyPhotoInputAvailable() {
        WebUI.waitForElementPresent(photoInput(), 10)

        String accept = WebUI.getAttribute(photoInput(), 'accept')

        assert !accept || accept.contains('image') :
            "Expected an image file input, accept was '${accept}'"
    }

    @Then('the manual barcode input should be visible')
    def verifyManualInputVisible() {
        WebUI.waitForElementVisible(manualBarcodeInput(), 10)
    }

    @Then('the manual barcode input should show a validation error')
	def verifyManualInputValidation() {
	    TestObject error = manualBarcodeError()
	
	    assert WebUI.waitForElementVisible(
	        error,
	        5,
	        FailureHandling.OPTIONAL
	    ) : 'Expected the manual barcode validation error to be visible'
	
	    String message = WebUI.getText(error)
	
	    assert message == 'Please enter a barcode.' :
	        "Unexpected validation message: '${message}'"
	}
	
	@Then('the invalid barcode should be rejected')
	def verifyInvalidBarcodeRejected() {
		TestObject error = manualBarcodeError()
		TestObject dialog = notFoundDialog()
	
		boolean validationError = WebUI.waitForElementVisible(
			error,
			5,
			FailureHandling.OPTIONAL
		)
	
		boolean notFound = WebUI.waitForElementVisible(
			dialog,
			5,
			FailureHandling.OPTIONAL
		)
	
		assert validationError || notFound :
			'Expected the invalid barcode to be rejected with a validation error or product not found dialog'
	}

    @Then('the product lookup should start')
    def verifyLookupStarted() {
        boolean started =
            WebUI.waitForElementPresent(
                loadingIndicator(),
                5,
                FailureHandling.OPTIONAL
            ) ||
            WebUI.waitForElementPresent(
                productConfirmation(),
                30,
                FailureHandling.OPTIONAL
            ) ||
            WebUI.waitForElementPresent(
                notFoundDialog(),
                30,
                FailureHandling.OPTIONAL
            )

        assert started :
            'No loading, confirmation, or not-found state appeared after barcode submission'
    }

    @Then('an image barcode error should be displayed')
    def verifyImageBarcodeError() {
        boolean error =
            WebUI.waitForElementPresent(
                lookupError(),
                10,
                FailureHandling.OPTIONAL
            ) ||
            WebUI.waitForElementPresent(
                byTestId('barcode-photo-error'),
                5,
                FailureHandling.OPTIONAL
            )

        if (!error) {
            diagnose('image barcode error missing')
        }

        assert error :
            'Expected an image decoding/lookup error to be displayed'
    }

   @Then('the product not found dialog should be displayed')
	def verifyProductNotFoundDialog() {
	    assert WebUI.waitForElementVisible(
	        notFoundDialog(),
	        5,
	        FailureHandling.OPTIONAL
	    ) : 'Expected the product not found dialog to be visible'
	}
	
    @Then('the product confirmation should be displayed')
    def verifyProductConfirmation() {
        WebUI.waitForElementVisible(productConfirmation(), 35)
    }

	
	@When('I select the product category {string}')
	def selectProductCategory(String category) {
		TestObject categorySelect = byTestId('product-category-select')
	
		WebUI.waitForElementVisible(categorySelect, 10)
		WebUI.selectOptionByLabel(categorySelect, category, false)
	}
	
    @Then('the add product form should be prefilled with {string}')
	def verifyPrefilledProductName(String expected) {
	    WebUI.waitForElementVisible(
	        byTestId('product-form-dialog'),
	        10
	    )
		println("Found the Form")
		
	
	    WebUI.waitForElementVisible(productNameInput(), 10)
	
	    String actual = WebUI.getAttribute(
	        productNameInput(),
	        'value'
	    )
	
	    assert actual == expected :
	        "Expected product name '${expected}' to be prefilled, but was '${actual}'"
	}

    @Then('the pantry should contain {string}')
    def verifyPantryContains(String expectedName) {
        long deadline = System.currentTimeMillis() + 15000
        List products = pantryProducts()

        while (
            System.currentTimeMillis() < deadline &&
            !products.any { it.name == expectedName }
        ) {
            WebUI.delay(1)
            products = pantryProducts()
        }

        assert products.any { it.name == expectedName } :
            "Expected '${expectedName}' in pantry, found ${products.collect { it.name }}"
    }

    @Then('no product should be added to the pantry')
    def verifyNoProductAdded() {
        assert pantryProducts().isEmpty() :
            "Expected pantry to remain empty, found ${pantryProducts().collect { it.name }}"
    }

    @Then('the barcode scanner should be open')
    def verifyScannerOpen() {
        WebUI.waitForElementVisible(scannerDialog(), 10)
    }

    @After
    void closeBrowserAfterScenario() {
        try {
            WebUI.closeBrowser()
        } catch (Exception ignored) {
            println('Browser already closed')
        }
    }
}
