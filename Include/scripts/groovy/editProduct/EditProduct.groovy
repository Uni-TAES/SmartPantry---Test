package editProduct

import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

import internal.GlobalVariable

import io.cucumber.java.After
import io.cucumber.java.en.And
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

class EditProduct {

    static final String BASE_URL = GlobalVariable.G_APP_URL


    static final String PROFILE_ID = 'profile-123'
    static final String PRODUCT_ID = 'product-123'
    static final String PRODUCT_NAME = 'Milk'

    // SELECTORS
    // Each one accepts the data-testid OR an attribute/text that already exists in the app.

    TestObject byXpath(String xpath) {

        TestObject object = new TestObject()

        object.addProperty('xpath', ConditionType.EQUALS, xpath)

        return object
    }

    TestObject productCard() {
        return byXpath("//*[@data-testid='product-card'] | //*[@aria-label='View details for ${PRODUCT_NAME}']".toString())
    }

    TestObject dialog() {
        return byXpath("//*[@data-testid='product-details-dialog'] | //*[@role='dialog']")
    }

    TestObject editButton() {
        return byXpath("//*[@data-testid='edit-product-button'] | //button[normalize-space()='Edit product']")
    }

    TestObject nameInput() {
        return byXpath("//*[@data-testid='product-name-input'] | //input[@id='product-name']")
    }

    TestObject saveButton() {
        return byXpath("//*[@data-testid='save-product-button'] | //button[normalize-space()='Save changes']")
    }

    TestObject formError() {
        return byXpath("//*[@data-testid='product-form-error'] | //*[@role='dialog']//*[@role='alert']")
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

    // Prints what the browser really shows, to explain failures quickly
    def diagnose(String label) {

        println("---- DIAGNOSE (${label}) ----")
        println("URL: " + WebUI.getUrl())

        def keys = WebUI.executeJavaScript(
            "return JSON.stringify(Object.keys(localStorage))",
            null
        )
        println("localStorage keys: " + keys)

        def testIds = WebUI.executeJavaScript(
            "return JSON.stringify(Array.from(document.querySelectorAll('[data-testid]')).map(e => e.getAttribute('data-testid')))",
            null
        )
        println("data-testid on page: " + testIds)

        WebUI.takeScreenshot()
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

        diagnose("after loading /pantry")

        // Fails here, with a clear message, if the card is not on the page
        WebUI.waitForElementVisible(productCard(), 15, FailureHandling.STOP_ON_FAILURE)
    }

    // WHEN

    @When("I open the product details")
    def openProductDetails() {

        WebUI.waitForElementClickable(productCard(), 10, FailureHandling.STOP_ON_FAILURE)

        WebUI.click(productCard())

        WebUI.waitForElementVisible(dialog(), 10, FailureHandling.STOP_ON_FAILURE)
    }

    @And("I click on the edit product button")
    def clickEditProduct() {

        WebUI.waitForElementClickable(editButton(), 10, FailureHandling.STOP_ON_FAILURE)

        WebUI.click(editButton())

        WebUI.waitForElementVisible(nameInput(), 10, FailureHandling.STOP_ON_FAILURE)
    }

    @And("I change the product name to {string}")
    def changeProductName(String name) {

        WebUI.waitForElementVisible(nameInput(), 10, FailureHandling.STOP_ON_FAILURE)

        WebUI.clearText(nameInput())

        WebUI.setText(nameInput(), name)
    }

    @And("I clear the product name")
    def clearProductName() {

        WebUI.waitForElementVisible(nameInput(), 10, FailureHandling.STOP_ON_FAILURE)

        WebUI.clearText(nameInput())
    }

    @And("I save the product")
    def saveProduct() {

        WebUI.waitForElementClickable(saveButton(), 10, FailureHandling.STOP_ON_FAILURE)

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

        // After saving, the dialog goes back to the details view
        WebUI.waitForElementNotPresent(nameInput(), 10, FailureHandling.STOP_ON_FAILURE)

        // The pantry store persists asynchronously, so wait for it
        String stored = null

        for (int i = 0; i < 10; i++) {

            stored = readPantry().products[0].name

            if (stored == name) break

            WebUI.delay(1)
        }

        def pantry = readPantry()

        assert pantry.products.size() == 1:
            "Expected one product, found ${pantry.products.size()}"

        assert pantry.products[0].id == PRODUCT_ID:
            "Product id should not change"

        assert stored == name:
            "Expected '${name}', got '${stored}'"

        println("AC02 PASSED")
    }

    // AC03

    @Then("the product should not be changed")
    def verifyProductNotChanged() {

        // The form stays open and shows the validation error
        WebUI.waitForElementVisible(formError(), 5, FailureHandling.STOP_ON_FAILURE)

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