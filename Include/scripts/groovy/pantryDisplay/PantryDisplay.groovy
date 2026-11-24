package pantryDisplay

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then

class PantryDisplay {

    private TestObject byXpath(String name, String xpath) {
        TestObject object = new TestObject(name)
        object.addProperty('xpath', ConditionType.EQUALS, xpath)
        return object
    }

    private TestObject byTestId(String id) {
        return byXpath('testid ' + id, "//*[@data-testid='" + id + "']")
    }

    private String cardXpath(String name) {
        return "//*[@data-testid='dashboard-products']//*[@role='button' and @aria-label='View details for " + name + "']"
    }

    private Map product(String name, String storage, String quantity, String unit) {
        return [
            id: UUID.randomUUID().toString(),
            name: name,
            storage: storage,
            quantity: quantity,
            measurementUnit: unit,
            expirationDate: '2027-12-31T12:00:00.000Z'
        ]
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
        seedPantry([product(name, storage, quantity, unit)])
    }

    @Given('the pantry has the items {string} and {string}')
    def pantryWithTwoItems(String first, String second) {
        seedPantry([
            product(first, 'Fridge', '1', 'unit'),
            product(second, 'Fridge', '12', 'units')
        ])
    }

    @Then('I should see the empty pantry message')
    def verifyEmptyState() {
        WebUI.verifyElementVisible(byTestId('dashboard-empty-pantry'))
        WebUI.verifyElementPresent(
            byXpath('empty title', "//*[@data-testid='dashboard-empty-pantry']//h3[normalize-space()='Your pantry is empty']"), 5)
    }

    @Then('the dashboard should show {int} product(s)')
    def verifyProductCount(int expected) {
        String label = expected + (expected == 1 ? ' product' : ' products')

        WebUI.waitForElementVisible(byTestId('dashboard-product-count'), 10)
        WebUI.verifyElementText(byTestId('dashboard-product-count'), label)

        if (expected > 0) {
            int actual = WebUI.findWebElements(
                byXpath('dashboard cards', "//*[@data-testid='dashboard-products']/div"), 5).size()

            assert actual == expected :
                "Expected ${expected} cards on the dashboard, but found ${actual}"
        }
    }

    @Then('the dashboard product {string} should show storage {string}, quantity {string} and unit {string}')
    def verifyItemDetails(String name, String storage, String quantity, String unit) {
        WebUI.verifyElementPresent(
            byXpath('details ' + name,
                cardXpath(name) + "[contains(normalize-space(), '" + storage + "') and contains(normalize-space(), '" +
                quantity + " " + unit + "')]"),
            5)
    }

    @Then('the dashboard product {string} should show an expiration date')
    def verifyExpiration(String name) {
        // Seeded as 31 Dec 2027; the card shows it formatted (en-GB)
        WebUI.verifyElementPresent(
            byXpath('expiration ' + name, cardXpath(name) + "[contains(normalize-space(), '31 Dec 2027')]"), 5)
    }

    @Then('the dashboard should list the products {string} and {string}')
    def verifyBothProducts(String first, String second) {
        WebUI.verifyElementPresent(byXpath('card ' + first, cardXpath(first)), 5)
        WebUI.verifyElementPresent(byXpath('card ' + second, cardXpath(second)), 5)
    }
}