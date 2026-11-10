package pantryDisplay

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput

import io.cucumber.java.en.And
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

class PantryDisplay {

	private TestObject byXpath(String name, String xpath) {
		TestObject object = new TestObject(name)
		object.addProperty('xpath', ConditionType.EQUALS, xpath)
		return object
	}

	private void seedPantry(List products) {
		String storageJson = JsonOutput.toJson([products: products, categories: []])

		WebUI.executeJavaScript(
			"localStorage.setItem('pantry', ${JsonOutput.toJson(storageJson)})",
			[]
		)
	}

	@Given('the pantry has no items')
	def emptyPantry() {
		seedPantry([])
	}

	@Given('the pantry has the item {string} stored in {string} with quantity {string} and unit {string}')
	def pantryWithItem(String name, String storage, String quantity, String unit) {
		seedPantry([[
			id: UUID.randomUUID().toString(),
			name: name,
			storage: storage,
			quantity: quantity,
			measurementUnit: unit,
			expirationDate: '2027-12-31T00:00:00.000Z'
		]])
	}

	@When('I add the item {string} stored in {string} with quantity {string} and unit {string} through the form')
	def addItemThroughForm(String name, String storage, String quantity, String unit) {
		WebUI.click(byXpath('add product trigger', "//button[contains(normalize-space(), 'Add Product')]"))

		WebUI.setText(byXpath('name field', "//*[@id='product-name']"), name)
		WebUI.setText(byXpath('storage field', "//*[@id='product-storage']"), storage)
		WebUI.setText(byXpath('quantity field', "//*[@id='product-quantity']"), quantity)
		WebUI.setText(byXpath('unit field', "//*[@id='product-unit']"), unit)

		WebUI.click(byXpath('submit product', "//form//button[@type='submit']"))
	}

	@Then('I should see the empty pantry message')
	def verifyEmptyState() {
		WebUI.verifyElementPresent(
			byXpath('empty state', "//p[normalize-space()='No pantry items yet.']"), 5)
	}

	@Then('the pantry list should show {int} items')
	def verifyItemCount(int expected) {
		int actual = WebUI.findWebElements(byXpath('pantry items', "//ul[contains(@class,'product-list')]/li"), 5).size()

		assert actual == expected :
			"Expected ${expected} pantry items, but found ${actual}"
	}

	@Then('the pantry item {string} should show storage {string}, quantity {string} and unit {string}')
	def verifyItemDetails(String name, String storage, String quantity, String unit) {
		WebUI.verifyElementPresent(
			byXpath('item details ' + name,
				"//li[.//strong[normalize-space()='" + name + "'] and contains(normalize-space(), '" +
				storage + " · " + quantity + " " + unit + "')]"),
			5)
	}

	@Then('the pantry item {string} should show an expiration date')
	def verifyExpiration(String name) {
		WebUI.verifyElementPresent(
			byXpath('item expiration ' + name,
				"//li[.//strong[normalize-space()='" + name + "'] and contains(normalize-space(), 'Expires:')]"),
			5)
	}
}