package editProduct

import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import io.cucumber.java.en.And
import io.cucumber.java.en.Then
import io.cucumber.java.After

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

class EditProduct {

	static final String BASE_URL = 'http://localhost:5173'

	static final String PROFILE_ID = 'profile-123'
	static final String PRODUCT_ID = 'product-123'
	static final String PRODUCT_NAME = 'Milk'

	// SELECTORS (no data-testid needed)

	TestObject byXpath(String xpath) {

		TestObject object = new TestObject()

		object.addProperty(
			'xpath',
			ConditionType.EQUALS,
			xpath
		)

		return object
	}

	TestObject productCard() {
		// the card that contains the product name, inside the products list
		return byXpath("(//*[normalize-space(text())='${PRODUCT_NAME}'])[1]".toString())
	}

	TestObject dialog() {
		return byXpath("//*[@role='dialog']")
	}

	TestObject editButton() {
		return byXpath("//*[@role='dialog']//button[normalize-space()='Edit product']")
	}

	TestObject nameInput() {
		// first text input of the open dialog (the product name)
		return byXpath("(//*[@role='dialog']//input)[1]")
	}

	TestObject saveButton() {
		return byXpath("//*[@role='dialog']//button[@type='submit']")
	}

	// READ PANTRY FROM localStorage

	def readPantry() {

		String raw = WebUI.executeJavaScript(
			"return localStorage.getItem('pantry')",
			null
		)

		assert raw != null : "Pantry data is missing"

		return new JsonSlurper().parseText(raw)
	}

	// GIVEN

	@Given("I am a user with a product in the pantry")
	def userWithProduct() {

		WebUI.openBrowser('')

		WebUI.navigateToUrl(BASE_URL + '/')

		WebUI.waitForPageLoad(15)

		String now = new Date().toInstant().toString()

		// A profile is required, otherwise the router redirects to /onboarding

		def profiles = [
			profiles: [[
				id: PROFILE_ID,
				name: 'My Household',
				servingCount: 4,
				dietaryLifestyle: 'None',
				allergies: ['Peanuts'],
				excludedIngredients: ['Mushrooms'],
				isDefault: true,
				createdAt: now,
				updatedAt: now
			]],
			activeProfileId: PROFILE_ID
		]

		def pantry = [
			products: [[
				id: PRODUCT_ID,
				name: PRODUCT_NAME,
				storage: 'Fridge',
				quantity: '2',
				measurementUnit: 'liters',
				expirationDate: null
			]],
			categories: []
		]

		String profilesJson = JsonOutput.toJson(JsonOutput.toJson(profiles))
		String pantryJson = JsonOutput.toJson(JsonOutput.toJson(pantry))

		WebUI.executeJavaScript(
			"localStorage.setItem('profiles', ${profilesJson}); localStorage.setItem('pantry', ${pantryJson});".toString(),
			null
		)

		// Reload so the stores read the test data

		WebUI.navigateToUrl(BASE_URL + '/pantry')

		WebUI.waitForPageLoad(15)

		WebUI.waitForElementVisible(productCard(), 15)
	}

	// WHEN

	@When("I open the product details")
	def openProductDetails() {

		WebUI.waitForElementClickable(productCard(), 15)

		WebUI.click(productCard())

		WebUI.waitForElementVisible(dialog(), 10)
	}

	@And("I click on the edit product button")
	def clickEditProduct() {

		WebUI.waitForElementVisible(editButton(), 10)

		WebUI.waitForElementClickable(editButton(), 10)

		WebUI.click(editButton())

		// the details dialog is replaced by the edit form
		WebUI.waitForElementVisible(nameInput(), 10)
	}

	@And("I change the product name to {string}")
	def changeProductName(String name) {

		WebUI.waitForElementVisible(nameInput(), 10)

		WebUI.clearText(nameInput())

		WebUI.setText(nameInput(), name)
	}

	@And("I clear the product name")
	def clearProductName() {

		WebUI.waitForElementVisible(nameInput(), 10)

		WebUI.clearText(nameInput())
	}

	@And("I save the product")
	def saveProduct() {

		WebUI.waitForElementClickable(saveButton(), 10)

		WebUI.click(saveButton())
	}

	// AC01

	@Then("the edit form should show the current product data")
	def verifyFormIsPrefilled() {

		String value = WebUI.getAttribute(nameInput(), 'value')

		assert value == PRODUCT_NAME:
			"Expected '${PRODUCT_NAME}', got '${value}'"

		println("AC01 PASSED")
	}

	// AC02

	@Then("the product list should show {string}")
	def verifyListShows(String name) {

		WebUI.waitForElementNotPresent(nameInput(), 10)

		def pantry = readPantry()

		assert pantry.products.size() == 1:
			"Expected one product, found ${pantry.products.size()}"

		assert pantry.products[0].id == PRODUCT_ID:
			"Product id should not change"

		assert pantry.products[0].name == name:
			"Expected '${name}', got '${pantry.products[0].name}'"

		println("AC02 PASSED")
	}

	// AC03

	@Then("the product should not be changed")
    def verifyProductNotChanged() {

        // the form stays open and shows the validation error
        WebUI.waitForElementVisible(byXpath("//*[@role='dialog']//*[@role='alert']"), 5)

        def pantry = readPantry()

        assert pantry.products[0].name == PRODUCT_NAME:
            "Product was changed with an empty name"

        println("AC03 PASSED")
    }

	// AFTER

	@After
	void closeBrowserAfterScenario() {

		try {
			WebUI.closeBrowser()
		} catch (Exception e) {
			println("Browser already closed")
		}
	}
}