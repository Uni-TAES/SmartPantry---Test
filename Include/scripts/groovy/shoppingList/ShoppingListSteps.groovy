package shoppingList

import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput

import internal.GlobalVariable
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

class ShoppingListSteps {

    private static final String BASE_URL = GlobalVariable.G_APP_URL

    private List items = []

    private TestObject byXpath(String name, String xpath) {
        TestObject object = new TestObject(name)
        object.addProperty('xpath', ConditionType.EQUALS, xpath)
        return object
    }

    private TestObject byTestId(String id) {
        return byXpath('testid ' + id, "//*[@data-testid='" + id + "']")
    }

    private String itemXpath(String name) {
        return "//*[@data-testid='shopping-list-item'][.//*[@data-testid='shopping-list-item-name' and normalize-space()='" +
            name + "']]"
    }

    private void seed() {
        String storageJson = JsonOutput.toJson([items: items])

        WebUI.executeJavaScript(
            "localStorage.setItem('shoppingList', ${JsonOutput.toJson(storageJson)})",
            []
        )
    }

    @Given('the shopping list has no items')
    def emptyList() {
        items = []
        seed()
    }

    @Given('the shopping list has the item {string} with quantity {string} and unit {string}')
    def listWithItem(String name, String quantity, String unit) {
        items << [
            id: UUID.randomUUID().toString(),
            name: name,
            quantity: quantity.toBigDecimal(),
            unit: unit,
            checked: false
        ]
        seed()
    }

    @Given('the shopping list has the purchased item {string}')
    def listWithPurchasedItem(String name) {
        items << [
            id: UUID.randomUUID().toString(),
            name: name,
            quantity: null,
            unit: '',
            checked: true
        ]
        seed()
    }
	
	@Given('the shopping list has the purchased item {string} with quantity {string} and unit {string}')
	def listWithPurchasedItemDetails(String name, String quantity, String unit) {
		items << [
			id: UUID.randomUUID().toString(),
			name: name,
			quantity: quantity.toBigDecimal(),
			unit: unit,
			checked: true
		]
		seed()
	}

    @When('I open the shopping list')
    def openShoppingList() {
        WebUI.navigateToUrl("${BASE_URL}/shopping-list")
        WebUI.waitForElementVisible(byTestId('shopping-list-page'), 10)
    }

    @When('I reload the shopping list page')
    def reloadShoppingList() {
        WebUI.refresh()
        WebUI.waitForElementVisible(byTestId('shopping-list-page'), 10)
    }

    @When('I open the add shopping item form')
    def openAddForm() {
        // The empty state has its own add button; the header one only appears with items
        boolean isEmpty = WebUI.verifyElementPresent(byTestId('shopping-list-empty'), 2, FailureHandling.OPTIONAL)
        String buttonId = isEmpty ? 'shopping-list-add-first' : 'shopping-list-add'

        WebUI.waitForElementClickable(byTestId(buttonId), 10)
        WebUI.click(byTestId(buttonId))
        WebUI.waitForElementVisible(byTestId('shopping-item-dialog'), 10)
    }

    @When('I enter {string} as the shopping item name')
    def enterName(String name) {
        WebUI.setText(byTestId('shopping-item-name'), name)
    }

    @When('I enter {string} as the shopping item quantity')
    def enterQuantity(String quantity) {
        WebUI.setText(byTestId('shopping-item-quantity'), quantity)
    }

    @When('I enter {string} as the shopping item unit')
    def enterUnit(String unit) {
        WebUI.setText(byTestId('shopping-item-unit'), unit)
    }

    @When('I save the shopping item')
    def saveItem() {
        WebUI.click(byTestId('shopping-item-save'))
    }

    @When('I cancel adding the shopping item')
    def cancelItem() {
        WebUI.click(byTestId('shopping-item-cancel'))
    }

    @When('I open the shopping list from the mobile navigation')
    def openFromNavigation() {
        WebUI.setViewPortSize(390, 844)
        WebUI.waitForElementClickable(byTestId('mobile-navigation-shopping-list'), 10)
        WebUI.click(byTestId('mobile-navigation-shopping-list'))
    }

    @Then('I should see the empty shopping list message')
    def verifyEmptyMessage() {
        WebUI.waitForElementVisible(byTestId('shopping-list-empty'), 10)
        WebUI.verifyElementText(
            byXpath('empty title', "//*[@data-testid='shopping-list-empty']//h2"), 'Your shopping list is empty')
    }

    @Then('I should see the option to add the first shopping item')
    def verifyAddFirstOption() {
        WebUI.verifyElementVisible(byTestId('shopping-list-add-first'))
    }

    @Then('the shopping list should show {int} item(s)')
    def verifyCount(int expected) {
        WebUI.waitForElementVisible(byTestId('shopping-list-page'), 10)

        if (expected == 0) {
            WebUI.verifyElementNotPresent(byTestId('shopping-list-item'), 3)
            return
        }

        int actual = WebUI.findWebElements(byTestId('shopping-list-item'), 5).size()

        assert actual == expected :
            "Expected ${expected} shopping list items, but found ${actual}"
    }

    @Then('the shopping list item {string} should show quantity {string}')
    def verifyQuantity(String name, String quantity) {
        WebUI.waitForElementVisible(byXpath('item ' + name, itemXpath(name)), 10)
        WebUI.verifyElementText(
            byXpath('quantity ' + name, itemXpath(name) + "//*[@data-testid='shopping-list-item-quantity']"), quantity)
    }

    @Then('the shopping list item {string} should be marked as to buy')
    def verifyToBuy(String name) {
        WebUI.waitForElementVisible(byXpath('item ' + name, itemXpath(name)), 10)
        WebUI.verifyElementText(
            byXpath('status ' + name, itemXpath(name) + "//*[@data-testid='shopping-list-item-status']"), 'To buy')
    }

    @Then('the shopping list item {string} should be marked as purchased')
    def verifyPurchased(String name) {
        WebUI.waitForElementVisible(byXpath('item ' + name, itemXpath(name)), 10)
        WebUI.verifyElementText(
            byXpath('status ' + name, itemXpath(name) + "//*[@data-testid='shopping-list-item-status']"), 'Purchased')
    }

    @Then('I should see the shopping item error {string}')
    def verifyError(String message) {
        WebUI.waitForElementVisible(byTestId('shopping-item-error'), 10)
        WebUI.verifyElementText(byTestId('shopping-item-error'), message)
    }

    @Then('I should see the shopping list page')
    def verifyShoppingListPage() {
        WebUI.waitForElementVisible(byTestId('shopping-list-page'), 10)
    }
}