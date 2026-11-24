package pantryRemoval

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput

import internal.GlobalVariable

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When


class PantryRemoval {

    private static final String BASE_URL = GlobalVariable.G_APP_URL

    private TestObject byXpath(String name, String xpath) {
        TestObject object = new TestObject(name)
        object.addProperty('xpath', ConditionType.EQUALS, xpath)
        return object
    }
    
    private TestObject byTestId(String id) {
        return byXpath('testid ' + id, "//*[@data-testid='" + id + "']")
    }
    
    private TestObject productCard(String name) {
        return byXpath('product card ' + name,
            "//*[@role='button' and @aria-label='View details for " + name + "']")
    }
    
    private TestObject confirmationProduct(String name) {
        return byXpath('confirmation product ' + name,
            "//*[@data-testid='remove-confirm-product' and normalize-space()='" + name + "']")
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

        WebUI.navigateToUrl("${BASE_URL}/pantry")
    }

    @When('I request the removal of the product {string}')
    def requestRemoval(String name) {
        WebUI.waitForElementClickable(productCard(name), 10)
        WebUI.click(productCard(name))
    
        WebUI.waitForElementClickable(byTestId('remove-product'), 10)
        WebUI.click(byTestId('remove-product'))
    }
    
    @When('I confirm the removal')
    def confirmRemoval() {
        WebUI.waitForElementClickable(byTestId('remove-confirm-confirm'), 10)
        WebUI.click(byTestId('remove-confirm-confirm'))
    }
    
    @When('I cancel the removal')
    def cancelRemoval() {
        WebUI.waitForElementClickable(byTestId('remove-confirm-cancel'), 10)
        WebUI.click(byTestId('remove-confirm-cancel'))
    }
    
    @Then('I should see the removal confirmation for {string}')
    def verifyConfirmation(String name) {
        WebUI.verifyElementVisible(byTestId('remove-confirm-dialog'))
        WebUI.verifyElementPresent(confirmationProduct(name), 5)
    }
    
    @Then('the product {string} should be in the pantry list')
    def verifyInList(String name) {
        WebUI.verifyElementPresent(productCard(name), 5)
    }
    
    @Then('the product {string} should not be in the pantry list')
    def verifyNotInList(String name) {
        WebUI.verifyElementNotPresent(productCard(name), 5)
    }
}