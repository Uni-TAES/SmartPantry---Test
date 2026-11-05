package pantryRemoval

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput

import io.cucumber.java.en.And
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

class PantryRemoval {

	private static final String BASE_URL = 'http://localhost:5173'
	private static final String OR_PATH = 'Object Repository/Page_Smart Pantry/Pantry/Page_Smart Pantry/'

	private TestObject byXpath(String name, String xpath) {
		TestObject object = new TestObject(name)
		object.addProperty('xpath', ConditionType.EQUALS, xpath)
		return object
	}

	private TestObject productItem(String name) {
		return byXpath('product item ' + name,
			"//li[.//strong[normalize-space()='" + name + "']]")
	}

	private TestObject removeButton(String name) {
		return byXpath('remove button ' + name,
			"//li[.//strong[normalize-space()='" + name + "']]//button[normalize-space()='Remove']")
	}

	private TestObject dialogProduct(String name) {
		return byXpath('dialog product ' + name,
			"//div[@role='dialog']//strong[normalize-space()='" + name + "']")
	}

	@Given('I have the pantry products {string} and {string}')
	def seedPantry(String first, String second) {
		def products = [first, second].collect { String name ->
			[
				id: UUID.randomUUID().toString(),
				name: name,
				storage: 'Fridge',
				quantity: '1',
				measurementUnit: 'unit',
				expirationDate: '2027-12-31T00:00:00.000Z'
			]
		}

		String storageJson = JsonOutput.toJson([products: products, categories: []])

		WebUI.executeJavaScript(
			"localStorage.setItem('pantry', ${JsonOutput.toJson(storageJson)})",
			[]
		)

		WebUI.navigateToUrl("${BASE_URL}/dashboard")
	}

	@When('I request the removal of the product {string}')
	def requestRemoval(String name) {
		WebUI.click(removeButton(name))
	}

	@When('I confirm the removal')
	def confirmRemoval() {
		WebUI.click(findTestObject(OR_PATH + 'button_Confirm removal'))
	}

	@When('I cancel the removal')
	def cancelRemoval() {
		WebUI.click(findTestObject(OR_PATH + 'button_Cancel removal'))
	}

	@Then('I should see the removal confirmation for {string}')
	def verifyConfirmation(String name) {
		WebUI.verifyElementVisible(findTestObject(OR_PATH + 'div_Remove confirmation dialog'))
		WebUI.verifyElementPresent(dialogProduct(name), 5)
	}

	@Then('the product {string} should be in the pantry list')
	def verifyInList(String name) {
		WebUI.verifyElementPresent(productItem(name), 5)
	}

	@Then('the product {string} should not be in the pantry list')
	def verifyNotInList(String name) {
		WebUI.verifyElementNotPresent(productItem(name), 5)
	}
}