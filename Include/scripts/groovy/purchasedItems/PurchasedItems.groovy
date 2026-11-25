package purchasedItems

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import internal.GlobalVariable

import io.cucumber.java.en.Then
import io.cucumber.java.en.When

// Reuses steps from US50-51 to seed the shopping list :D
class PurchasedItems {

	private static final String BASE_URL = GlobalVariable.G_APP_URL

	private TestObject byXpath(String name, String xpath) {
		TestObject object = new TestObject(name)
		object.addProperty('xpath', ConditionType.EQUALS, xpath)
		return object
	}

	private String itemXpath(String name) {
		return "//*[@data-testid='shopping-list-item'][.//*[@data-testid='shopping-list-item-name' and normalize-space()='" +
			name + "']]"
	}

	private TestObject checkboxOf(String name) {
		return byXpath('checkbox ' + name, itemXpath(name) + "//*[@data-testid='shopping-list-item-checkbox']")
	}

	private TestObject nameOf(String name) {
		return byXpath('name ' + name, itemXpath(name) + "//*[@data-testid='shopping-list-item-name']")
	}

	private void clickCheckbox(String name) {
		WebUI.waitForElementClickable(checkboxOf(name), 10)
		WebUI.click(checkboxOf(name))
	}

	@When('I mark the shopping list item {string} as purchased')
	def markPurchased(String name) {
		clickCheckbox(name)
	}

	@When('I unmark the shopping list item {string} as purchased')
	def unmarkPurchased(String name) {
		clickCheckbox(name)
	}

	@Then('the shopping list item {string} should have a purchase checkbox')
	def verifyHasCheckbox(String name) {
		WebUI.waitForElementVisible(checkboxOf(name), 10)
	}

	@Then('the shopping list item {string} should be shown as crossed out')
	def verifyCrossedOut(String name) {
		WebUI.waitForElementVisible(nameOf(name), 10)
		String classes = WebUI.getAttribute(nameOf(name), 'class')

		assert classes.contains('line-through') : "Expected '${name}' to be crossed out, but classes were: ${classes}"
	}

	@Then('the shopping list item {string} should not be shown as crossed out')
	def verifyNotCrossedOut(String name) {
		WebUI.waitForElementVisible(nameOf(name), 10)
		String classes = WebUI.getAttribute(nameOf(name), 'class')

		assert !classes.contains('line-through') : "Expected '${name}' not to be crossed out, but classes were: ${classes}"
	}

	@Then('the pantry should not contain {string}')
	def verifyNotInPantry(String name) {
		WebUI.navigateToUrl(BASE_URL)
		WebUI.waitForPageLoad(10)
		WebUI.verifyTextNotPresent(name, false)
	}
}