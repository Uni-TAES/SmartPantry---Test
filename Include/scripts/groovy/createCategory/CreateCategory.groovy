package createCategory

import com.kms.katalon.core.model.FailureHandling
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

import internal.GlobalVariable

class CreateCategory {

	static final String BASE_URL = GlobalVariable.G_APP_URL

	static final String PROFILE_ID = 'profile-123'

	// Number of categories that exist right after the Given step
	int seededCategories = 0

	// SELECTORS

	TestObject byXpath(String xpath) {

		TestObject object = new TestObject()

		object.addProperty('xpath', ConditionType.EQUALS, xpath)

		return object
	}

	// Matches the data-testid if it exists, otherwise any button outside a dialog
	// whose text contains "add" (case-insensitive), e.g. "Add Product" / "+ Add Product"
	TestObject addProductButton() {
		return byXpath(
			"//*[@data-testid='add-product-button'] | //*[@data-testid='dashboard-add-product'] | " +
			"//button[not(ancestor::*[@role='dialog']) and (" +
			"contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'add') or " +
			"contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'new') or " +
			"contains(translate(@aria-label, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'add'))]"
		)
	}

	TestObject nameInput() {
		return byXpath("//*[@data-testid='product-name-input'] | //input[@id='product-name']")
	}

	TestObject quantityInput() {
		return byXpath("//*[@data-testid='product-quantity-input'] | //input[@id='product-quantity']")
	}

	TestObject unitInput() {
		return byXpath("//*[@data-testid='product-unit-input'] | //input[@id='product-unit']")
	}

	TestObject submitButton() {
		return byXpath("//*[@data-testid='add-product-save'] | //*[@data-testid='save-product-button'] | //form//button[@type='submit']")
	}

	// Category UI (same data-testid values as the edit dialog)

	TestObject createCategoryButton() {
		return byXpath("//*[@data-testid='add-category-button']")
	}

	TestObject categoryNameInput() {
		return byXpath("//*[@data-testid='new-category-input']")
	}

	TestObject categorySelect() {
		return byXpath("//*[@data-testid='product-category-select'] | //select[@id='product-category']")
	}

	TestObject categoryError() {
		return byXpath("//*[@data-testid='category-error']")
	}

	// Edit flow selectors

	TestObject productDetailsDialog() {
		return byXpath("//*[@data-testid='product-details-dialog']")
	}

	TestObject editProductButton() {
		return byXpath("//*[@data-testid='edit-product-button']")
	}

	TestObject editProductForm() {
		return byXpath("//*[@data-testid='edit-product-form']")
	}

	// HELPERS

	def readPantry() {

		String raw = WebUI.executeJavaScript(
			"return localStorage.getItem('pantry')",
			null
		)

		assert raw != null : "Pantry data is missing in localStorage"

		return new JsonSlurper().parseText(raw)
	}

	// Works whether the store keeps categories as strings or as { id, name } objects
	List<String> storedCategoryNames() {

		def categories = readPantry().categories ?: []

		return categories.collect { it instanceof Map ? it.name.toString() : it.toString() }
	}

	// Opens the app with a profile (required, otherwise the router redirects to /onboarding)
	// and a pantry with the given products and categories
	def seedAndOpenPantry(List<String> categoryNames, List products = []) {

		WebUI.openBrowser('')

		WebUI.navigateToUrl(BASE_URL + '/')

		WebUI.waitForPageLoad(15)

		String now = new Date().toInstant().toString()

		def profiles = [
			profiles: [[
				id: PROFILE_ID,
				name: 'My Household',
				servingCount: 4,
				dietaryLifestyle: 'None',
				allergies: ['Peanuts'],
				excludedIngredients: ['Mushrooms'],
				noAllergies: false,
				noExcludedIngredients: false,
				isDefault: true,
				createdAt: now,
				updatedAt: now
			]],
			activeProfileId: PROFILE_ID
		]

		def categories = categoryNames.withIndex().collect { name, i ->
			[id: "category-${i}".toString(), name: name]
		}

		def pantry = [
			products: products,
			categories: categories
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

		seededCategories = categoryNames.size()
	}

	// GIVEN

	@Given("I am a user on the pantry page")
	def userOnPantryPage() {

		seedAndOpenPantry([])

		WebUI.waitForElementVisible(addProductButton(), 15, FailureHandling.STOP_ON_FAILURE)
	}

	@Given("I am a user on the pantry page with the category {string}")
	def userOnPantryPageWithCategory(String name) {

		seedAndOpenPantry([name])

		WebUI.waitForElementVisible(addProductButton(), 15, FailureHandling.STOP_ON_FAILURE)
	}

	@Given("I am a user with a seeded product in the pantry")
	def userWithSeededProduct() {

		seedAndOpenPantry(['Fridge'], [[
			id: 'product-1',
			name: 'Milk',
			categoryId: 'category-0',
			quantity: '2',
			measurementUnit: 'liters',
			imageUrl: null,
			expirationDate: null
		]])

		WebUI.waitForElementVisible(
			byXpath("//*[contains(normalize-space(.), 'Milk')]"),
			15,
			FailureHandling.STOP_ON_FAILURE
		)
	}

	// WHEN

	@When("I open the add product modal")
	def openAddProductModal() {

		// Debug: if the add button is missing, print the page URL and every button/link on it
		if (!WebUI.waitForElementPresent(addProductButton(), 10, FailureHandling.OPTIONAL)) {

			def info = WebUI.executeJavaScript(
				"return window.location.href + ' | ' + Array.from(document.querySelectorAll('button, a, [role=button]'))" +
				".map(b => '[' + (b.getAttribute('data-testid') || '') + ' / ' + (b.getAttribute('aria-label') || '') + ' / ' + b.innerText.trim() + ']').join(' ')",
				null
			)

			println("[DEBUG] Add product button not found. ${info}")
		}

		WebUI.waitForElementClickable(addProductButton(), 10, FailureHandling.STOP_ON_FAILURE)

		WebUI.click(addProductButton())

		WebUI.waitForElementVisible(nameInput(), 10, FailureHandling.STOP_ON_FAILURE)
	}

	@When("I open the details of the seeded product")
	def openSeededProductDetails() {

		// Smallest element whose text contains the product name (the card/row title)
		TestObject productItem = byXpath(
			"(//*[not(self::html or self::body or self::script or self::style)]" +
			"[contains(normalize-space(text()), 'Milk')])[1]"
		)

		WebUI.waitForElementClickable(productItem, 15, FailureHandling.STOP_ON_FAILURE)

		WebUI.click(productItem)

		WebUI.waitForElementVisible(productDetailsDialog(), 10, FailureHandling.STOP_ON_FAILURE)
	}

	@And("I open the edit form of the product")
	def openEditProductForm() {

		WebUI.waitForElementClickable(editProductButton(), 10, FailureHandling.STOP_ON_FAILURE)

		WebUI.click(editProductButton())

		WebUI.waitForElementVisible(editProductForm(), 10, FailureHandling.STOP_ON_FAILURE)
	}

	@And("I fill the product name with {string}")
	def fillProductName(String name) {

		WebUI.waitForElementVisible(nameInput(), 10, FailureHandling.STOP_ON_FAILURE)

		WebUI.setText(nameInput(), name)
	}

	// The category input is always visible: type the name (empty allowed) and click Create/Add
	@And("I create the category {string}")
	def createCategory(String name) {

		WebUI.waitForElementVisible(categoryNameInput(), 10, FailureHandling.STOP_ON_FAILURE)

		WebUI.clearText(categoryNameInput())

		if (name != '') {
			WebUI.setText(categoryNameInput(), name)
		}

		WebUI.waitForElementClickable(createCategoryButton(), 10, FailureHandling.STOP_ON_FAILURE)

		WebUI.click(createCategoryButton())
	}

	@And("I fill in the required product details")
	def fillRequiredDetails() {

		// The name may already be filled in; set it only if it is empty
		String current = WebUI.getAttribute(nameInput(), 'value')

		if (!current) {
			WebUI.setText(nameInput(), 'Quinoa')
		}

		WebUI.setText(quantityInput(), '1')

		WebUI.setText(unitInput(), 'kg')
	}

	// Different wording from US15's "I save the product" (that one targets "Save changes")
	@And("I submit the product form")
	def submitProductForm() {

		WebUI.waitForElementClickable(submitButton(), 10, FailureHandling.STOP_ON_FAILURE)

		WebUI.click(submitButton())

		// The modal closes after a successful submit
		WebUI.waitForElementNotPresent(nameInput(), 10, FailureHandling.STOP_ON_FAILURE)

		// If the page is not showing the add button after saving, reload the pantry page
		if (!WebUI.waitForElementPresent(addProductButton(), 5, FailureHandling.OPTIONAL)) {

			// Wait until the store has persisted the new product before reloading
			for (int i = 0; i < 10; i++) {

				def stored = readPantry()

				if ((stored.products ?: []).size() > 0) break

				WebUI.delay(1)
			}

			WebUI.delay(1)

			WebUI.navigateToUrl(BASE_URL + '/pantry')

			WebUI.waitForPageLoad(15)
		}
	}

	// AC01

	@Then("I should see the option to create a category")
	def verifyCreateCategoryAvailable() {

		WebUI.waitForElementVisible(createCategoryButton(), 10, FailureHandling.STOP_ON_FAILURE)

		println("AC01 PASSED")
	}

	// AC02

	@Then("the category {string} should be selected")
	def verifyCategorySelected(String name) {

		WebUI.waitForElementVisible(categorySelect(), 10, FailureHandling.STOP_ON_FAILURE)

		boolean selected = WebUI.verifyOptionSelectedByLabel(
			categorySelect(), name, false, 5, FailureHandling.OPTIONAL
		)

		assert selected : "Expected category '${name}' to be selected"

		println("AC02 PASSED (category selected)")
	}

	@And("the product name should still be {string}")
	def verifyNameKept(String name) {

		String value = WebUI.getAttribute(nameInput(), 'value')

		assert value == name:
			"Expected '${name}', got '${value}'"

		println("AC02 PASSED (form data kept)")
	}

	// AC03

	@Then("the category {string} should be available in the category list")
	def verifyCategoryAvailable(String name) {

		boolean present = false

		// The modal can close by itself after the previous save, so reopen it if the select is gone
		for (int attempt = 0; attempt < 3 && !present; attempt++) {

			if (!WebUI.waitForElementPresent(categorySelect(), 5, FailureHandling.OPTIONAL)) {

				if (WebUI.waitForElementPresent(addProductButton(), 3, FailureHandling.OPTIONAL)) {

					WebUI.click(addProductButton())

					WebUI.delay(1)
				}

				continue
			}

			present = WebUI.verifyOptionPresentByLabel(
				categorySelect(), name, false, 5, FailureHandling.OPTIONAL
			)
		}

		String debugInfo = ''

		if (!present) {

			def testIds = WebUI.executeJavaScript(
				"return Array.from(document.querySelectorAll('[data-testid]')).map(e => e.getAttribute('data-testid')).join(', ')",
				null
			)

			def options = WebUI.executeJavaScript(
				"const s = document.querySelector('select#product-category, [data-testid=product-category-select]'); " +
				"return s ? (s.tagName + ': ' + Array.from(s.options || []).map(o => o.text).join(' | ')) : 'no select found'",
				null
			)

			debugInfo = " || URL: ${WebUI.getUrl()} || SELECT OPTIONS: ${options} || TESTIDS ON PAGE: ${testIds}"
		}

		assert present : "Category '${name}' is not available in the list${debugInfo}"

		// The pantry store persists asynchronously, so wait for it
		for (int i = 0; i < 10; i++) {

			if (storedCategoryNames().contains(name)) break

			WebUI.delay(1)
		}

		assert storedCategoryNames().contains(name):
			"Category '${name}' was not persisted"

		println("AC03 PASSED")
	}

	// AC04 / AC05

	@Then("the category should be rejected and not saved")
	def verifyCategoryRejected() {

		// The form stays open and shows the validation error
		WebUI.waitForElementVisible(categoryError(), 5, FailureHandling.STOP_ON_FAILURE)

		def names = storedCategoryNames()

		assert names.size() == seededCategories:
			"Expected ${seededCategories} categories, found ${names.size()}: ${names}"

		println("AC04/AC05 PASSED")
	}

	// AFTER (only runs for scenarios tagged @US19)

	@After('@US19')
	void closeBrowserAfterScenario() {

		try {
			WebUI.closeBrowser()
		} catch (Exception e) {
			println("Browser already closed")
		}
	}
}