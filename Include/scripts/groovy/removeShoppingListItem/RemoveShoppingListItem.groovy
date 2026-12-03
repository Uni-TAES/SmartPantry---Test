package removeShoppingListItem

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

class RemoveShoppingListItem {

	static final String BASE_URL = GlobalVariable.G_APP_URL

	// Adjust if the shopping list route is different
	static final String SHOPPING_LIST_PATH = '/shopping-list'

	static final String PROFILE_ID = 'profile-123'

	// Pantry state right after the page loads, used to check that removal does not change it
	def pantrySnapshot = null

	// SELECTORS

	TestObject byXpath(String xpath) {

		TestObject object = new TestObject()

		object.addProperty('xpath', ConditionType.EQUALS, xpath)

		return object
	}

	TestObject shoppingListPage() {
		return byXpath("//*[@data-testid='shopping-list-page']")
	}

	String itemXpath(String name) {
		return "//li[@data-testid='shopping-list-item']" +
			"[.//*[@data-testid='shopping-list-item-name' and normalize-space(.)='${name}']]"
	}

	TestObject shoppingItem(String name) {
		return byXpath(itemXpath(name))
	}

	TestObject removeButton(String name) {
		return byXpath(itemXpath(name) + "//*[@data-testid='shopping-list-item-remove']")
	}

	TestObject itemStatus(String name) {
		return byXpath(itemXpath(name) + "//*[@data-testid='shopping-list-item-status']")
	}

	// The dialog is teleported to <body>, so it is searched in the whole document
	TestObject removeDialog() {
		return byXpath("//*[@data-testid='shopping-list-remove-dialog']")
	}

	TestObject removeConfirmButton() {
		return byXpath("//*[@data-testid='shopping-list-remove-confirm']")
	}

	TestObject removeCancelButton() {
		return byXpath("//*[@data-testid='shopping-list-remove-cancel']")
	}

	// HELPERS

	def readStorage(String key) {

		String raw = WebUI.executeJavaScript(
			"return localStorage.getItem('${key}')".toString(),
			null
		)

		assert raw != null : "'${key}' data is missing in localStorage"

		return new JsonSlurper().parseText(raw)
	}

	List<String> storedItemNames() {

		def items = readStorage('shoppingList').items ?: []

		return items.collect { it.name.toString() }
	}

	def shoppingItemData(String id, String name, boolean checked = false) {
		return [id: id, name: name, quantity: null, unit: '', checked: checked]
	}

	// Opens the app with a profile (required, otherwise the router redirects to /onboarding),
	// a pantry with one product and a shopping list with the given items
	def seedAndOpenShoppingList(List items) {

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

		def pantry = [
			products: [[
				id: 'product-1',
				name: 'Milk',
				categoryId: 'category-0',
				quantity: '2',
				measurementUnit: 'liters',
				imageUrl: null,
				expirationDate: null
			]],
			categories: [[id: 'category-0', name: 'Fridge']]
		]

		def shoppingList = [items: items]

		String profilesJson = JsonOutput.toJson(JsonOutput.toJson(profiles))
		String pantryJson = JsonOutput.toJson(JsonOutput.toJson(pantry))
		String shoppingListJson = JsonOutput.toJson(JsonOutput.toJson(shoppingList))

		WebUI.executeJavaScript(
			("localStorage.setItem('profiles', ${profilesJson}); " +
			"localStorage.setItem('pantry', ${pantryJson}); " +
			"localStorage.setItem('shoppingList', ${shoppingListJson});").toString(),
			null
		)

		// Reload so the stores read the test data
		WebUI.navigateToUrl(BASE_URL + SHOPPING_LIST_PATH)

		WebUI.waitForPageLoad(15)

		WebUI.waitForElementVisible(shoppingListPage(), 15, FailureHandling.STOP_ON_FAILURE)

		pantrySnapshot = readStorage('pantry')
	}

	// GIVEN

	@Given("I am a user on the shopping list page with the item {string}")
	def userWithItem(String name) {

		seedAndOpenShoppingList([shoppingItemData('item-1', name)])

		WebUI.waitForElementVisible(shoppingItem(name), 15, FailureHandling.STOP_ON_FAILURE)
	}

	@Given("I am a user on the shopping list page with the purchased item {string}")
	def userWithPurchasedItem(String name) {

		seedAndOpenShoppingList([shoppingItemData('item-1', name, true)])

		WebUI.waitForElementVisible(shoppingItem(name), 15, FailureHandling.STOP_ON_FAILURE)

		WebUI.verifyElementText(itemStatus(name), 'Purchased', FailureHandling.STOP_ON_FAILURE)
	}

	@Given("I am a user on the shopping list page with the items {string} and {string}")
	def userWithTwoItems(String first, String second) {

		seedAndOpenShoppingList([
			shoppingItemData('item-1', first),
			shoppingItemData('item-2', second)
		])

		WebUI.waitForElementVisible(shoppingItem(first), 15, FailureHandling.STOP_ON_FAILURE)

		WebUI.waitForElementVisible(shoppingItem(second), 15, FailureHandling.STOP_ON_FAILURE)
	}

	// WHEN

	@When("I remove the shopping list item {string}")
	def removeItem(String name) {

		WebUI.waitForElementClickable(removeButton(name), 10, FailureHandling.STOP_ON_FAILURE)

		WebUI.click(removeButton(name))

		WebUI.waitForElementVisible(removeDialog(), 10, FailureHandling.STOP_ON_FAILURE)
	}

	@And("I confirm the shopping list item removal")
	def confirmShoppingItemRemoval() {

		WebUI.waitForElementClickable(removeConfirmButton(), 10, FailureHandling.STOP_ON_FAILURE)

		WebUI.click(removeConfirmButton())

		WebUI.waitForElementNotPresent(removeDialog(), 10, FailureHandling.STOP_ON_FAILURE)
	}

	@And("I cancel the shopping list item removal")
	def cancelShoppingItemRemoval() {

		WebUI.waitForElementClickable(removeCancelButton(), 10, FailureHandling.STOP_ON_FAILURE)

		WebUI.click(removeCancelButton())

		WebUI.waitForElementNotPresent(removeDialog(), 10, FailureHandling.STOP_ON_FAILURE)
	}

	@And("I restart the application on the shopping list")
	def restartShoppingListApplication() {

		// The store persists asynchronously, so wait for it before reloading
		for (int i = 0; i < 10; i++) {

			if (storedItemNames().size() < 2) break

			WebUI.delay(1)
		}

		WebUI.navigateToUrl(BASE_URL + SHOPPING_LIST_PATH)

		WebUI.waitForPageLoad(15)

		WebUI.waitForElementVisible(shoppingListPage(), 15, FailureHandling.STOP_ON_FAILURE)
	}

	// AC01 / AC03 / AC06

	@Then("the item {string} should not be in the shopping list")
	def verifyItemRemoved(String name) {

		WebUI.waitForElementNotPresent(shoppingItem(name), 10, FailureHandling.STOP_ON_FAILURE)

		// The store persists asynchronously, so wait for it
		for (int i = 0; i < 10; i++) {

			if (!storedItemNames().contains(name)) break

			WebUI.delay(1)
		}

		assert !storedItemNames().contains(name):
			"Item '${name}' is still stored: ${storedItemNames()}"

		println("PASSED (item '${name}' removed)")
	}

	// AC02

	@Then("I should be asked to confirm removing {string} from the shopping list")
	def verifyConfirmationRequested(String name) {

		WebUI.waitForElementVisible(removeDialog(), 10, FailureHandling.STOP_ON_FAILURE)

		String text = WebUI.getText(removeDialog())

		assert text.contains(name):
			"Expected the confirmation to mention '${name}', got '${text}'"

		WebUI.verifyElementVisible(removeConfirmButton(), FailureHandling.STOP_ON_FAILURE)

		WebUI.verifyElementVisible(removeCancelButton(), FailureHandling.STOP_ON_FAILURE)

		println("AC02 PASSED")
	}

	// AC02 / AC03 / AC04 / AC06

	@And("the item {string} should still be in the shopping list")
	def verifyItemKept(String name) {

		WebUI.waitForElementPresent(shoppingItem(name), 10, FailureHandling.STOP_ON_FAILURE)

		assert storedItemNames().contains(name):
			"Item '${name}' is missing from storage: ${storedItemNames()}"

		println("PASSED (item '${name}' kept)")
	}

	// AC04

	@And("the item {string} should have the status {string}")
	def verifyItemStatus(String name, String status) {

		WebUI.verifyElementText(itemStatus(name), status, FailureHandling.STOP_ON_FAILURE)

		println("AC04 PASSED")
	}

	// AC05

	@And("the pantry stock should be unchanged by the shopping list removal")
	def verifyPantryUnchangedByShoppingRemoval() {

		def pantry = readStorage('pantry')

		assert pantry == pantrySnapshot:
			"Pantry changed. Before: ${pantrySnapshot} || After: ${pantry}"

		println("AC05 PASSED")
	}

	// AFTER (only runs for scenarios tagged @US54)

	@After('@US54')
	void closeBrowserAfterScenario() {

		try {
			WebUI.closeBrowser()
		} catch (Exception e) {
			println("Browser already closed")
		}
	}
}