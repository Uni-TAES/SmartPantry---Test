package transferPurchased

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonSlurper

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

// US59 - Transfer purchased items into the pantry.
class TransferPurchased {

	private TestObject byXpath(String name, String xpath) {
		TestObject object = new TestObject(name)
		object.addProperty('xpath', ConditionType.EQUALS, xpath)
		return object
	}

	private TestObject byTestId(String id) {
		return byXpath('testid ' + id, "//*[@data-testid='" + id + "']")
	}

	private String rowXpath(String name) {
		return "//*[@data-testid='transfer-row'][.//*[@data-testid='transfer-item-name' and normalize-space()='" + name + "']]"
	}

	private TestObject rowField(String name, String testId) {
		return byXpath(testId + ' ' + name, rowXpath(name) + "//*[@data-testid='" + testId + "']")
	}

	// Sets the value and fires the input event, so it also works on date inputs and empty values
	private void setValue(TestObject object, String value) {
		WebUI.waitForElementVisible(object, 10)
		WebUI.executeJavaScript(
			"arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input', { bubbles: true }));",
			[WebUI.findWebElement(object), value]
		)
	}

	private Map pantryState() {
		String raw = WebUI.executeJavaScript("return localStorage.getItem('pantry')", []) as String
		return raw ? (new JsonSlurper().parseText(raw) as Map) : [products: [], categories: []]
	}

	@Given('the pantry has the custom category {string}')
	def pantryHasCustomCategory(String name) {
		WebUI.executeJavaScript(
			"const state = JSON.parse(localStorage.getItem('pantry') || '{}');" +
			"state.products = state.products || [];" +
			"state.categories = (state.categories || []).concat([{ id: 'custom-' + arguments[0].toLowerCase(), name: arguments[0] }]);" +
			"localStorage.setItem('pantry', JSON.stringify(state));",
			[name]
		)
	}

	@When('I open the transfer review')
	def openTransferReview() {
		WebUI.waitForElementClickable(byTestId('shopping-list-transfer'), 10)
		WebUI.click(byTestId('shopping-list-transfer'))
		WebUI.waitForElementVisible(byTestId('transfer-dialog'), 10)
	}

	@When('I choose the category {string} for {string} in the transfer')
	def chooseCategory(String category, String name) {
		TestObject select = rowField(name, 'transfer-item-category')
		WebUI.waitForElementVisible(select, 10)
		WebUI.selectOptionByLabel(select, category, false)
	}

	@When('I set the quantity of {string} to {string} in the transfer')
	def setQuantity(String name, String quantity) {
		setValue(rowField(name, 'transfer-item-quantity'), quantity)
	}

	@When('I set the unit of {string} to {string} in the transfer')
	def setUnit(String name, String unit) {
		setValue(rowField(name, 'transfer-item-unit'), unit)
	}

	@When('I set the expiration date of {string} to {string} in the transfer')
	def setExpirationDate(String name, String date) {
		setValue(rowField(name, 'transfer-item-expiration'), date)
	}

	@When('I confirm the transfer')
	def confirmTransfer() {
		WebUI.waitForElementClickable(byTestId('transfer-confirm'), 10)
		WebUI.click(byTestId('transfer-confirm'))
	}

	@When('I cancel the transfer')
	def cancelTransfer() {
		WebUI.waitForElementClickable(byTestId('transfer-cancel'), 10)
		WebUI.click(byTestId('transfer-cancel'))
	}

	@Then('the transfer action should be available')
	def verifyTransferAvailable() {
		WebUI.waitForElementVisible(byTestId('shopping-list-transfer'), 10)
	}

	@Then('the transfer action should not be available')
	def verifyTransferNotAvailable() {
		WebUI.waitForElementVisible(byTestId('shopping-list-page'), 10)
		WebUI.verifyElementNotPresent(byTestId('shopping-list-transfer'), 3)
	}

	@Then('the transfer review should list {int} item(s)')
	def verifyReviewCount(int expected) {
		int actual = WebUI.findWebElements(byTestId('transfer-row'), 5).size()

		assert actual == expected : "Expected ${expected} items in the transfer review, but found ${actual}"
	}

	@Then('the transfer review should list {string}')
	def verifyReviewListsItem(String name) {
		WebUI.waitForElementVisible(byXpath('row ' + name, rowXpath(name)), 10)
	}

	@Then('the transfer quantity of {string} should be {string}')
	def verifyTransferQuantity(String name, String expected) {
		String actual = WebUI.getAttribute(rowField(name, 'transfer-item-quantity'), 'value')

		assert actual == expected : "Expected quantity '${expected}' for '${name}', but was '${actual}'"
	}

	@Then('the transfer unit of {string} should be {string}')
	def verifyTransferUnit(String name, String expected) {
		String actual = WebUI.getAttribute(rowField(name, 'transfer-item-unit'), 'value')

		assert actual == expected : "Expected unit '${expected}' for '${name}', but was '${actual}'"
	}

	@Then('the category options for {string} should include {string}')
	def verifyCategoryOption(String name, String category) {
		TestObject select = rowField(name, 'transfer-item-category')
		WebUI.waitForElementVisible(select, 10)

		List options = WebUI.executeJavaScript(
			"return Array.from(arguments[0].options).map(function (option) { return option.text.trim() })",
			[WebUI.findWebElement(select)]
		) as List

		assert options.contains(category) : "Expected '${category}' among the category options ${options}"
	}

	@Then('the transfer should show the error {string}')
	def verifyTransferError(String message) {
		WebUI.waitForElementVisible(byTestId('transfer-error'), 10)
		WebUI.verifyElementText(byTestId('transfer-error'), message)
	}

	@Then('the transfer row for {string} should show the error {string}')
	def verifyRowError(String name, String message) {
		TestObject errors = byXpath('errors ' + name, rowXpath(name) + "//*[@data-testid='transfer-item-error']")
		WebUI.waitForElementVisible(errors, 10)

		List texts = WebUI.findWebElements(errors, 5).collect { it.getText().trim() }

		assert texts.contains(message) : "Expected the error '${message}' for '${name}', but found ${texts}"
	}

	@Then('the {word} field of {string} should be highlighted in the transfer')
	def verifyFieldHighlighted(String field, String name) {
		String invalid = WebUI.getAttribute(rowField(name, 'transfer-item-' + field), 'aria-invalid')

		assert invalid == 'true' : "Expected the ${field} of '${name}' to be highlighted"
	}

	@Then('the {word} field of {string} should not be highlighted in the transfer')
	def verifyFieldNotHighlighted(String field, String name) {
		String invalid = WebUI.getAttribute(rowField(name, 'transfer-item-' + field), 'aria-invalid')

		assert invalid != 'true' : "Expected the ${field} of '${name}' not to be highlighted"
	}

	@Then('the transfer dialog should be closed')
	def verifyDialogClosed() {
		WebUI.verifyElementNotPresent(byTestId('transfer-dialog'), 5)
	}

	@Then('the transfer success message should be {string}')
	def verifySuccessMessage(String message) {
		TestObject alert = byTestId('shopping-list-transfer-success')
		WebUI.waitForElementVisible(alert, 10)

		String text = WebUI.getText(alert).trim()

		assert text.contains(message) : "Expected '${message}', but the message was '${text}'"
	}

	@Then('the pantry should contain {string} in category {string} with quantity {string} and unit {string}')
	def verifyPantryContains(String name, String category, String quantity, String unit) {
		List products = pantryState().products as List
		def product = products.find { it.name == name }

		assert product != null : "Expected '${name}' in the pantry, but found ${products*.name}"
		assert product.storage == category : "Expected category '${category}', but was '${product.storage}'"
		assert product.quantity.toString() == quantity : "Expected quantity '${quantity}', but was '${product.quantity}'"
		assert product.measurementUnit == unit : "Expected unit '${unit}', but was '${product.measurementUnit}'"
	}

	@Then('the pantry should be empty')
	def verifyPantryEmpty() {
		List products = pantryState().products as List

		assert products.isEmpty() : "Expected an empty pantry, but found ${products*.name}"
	}
}