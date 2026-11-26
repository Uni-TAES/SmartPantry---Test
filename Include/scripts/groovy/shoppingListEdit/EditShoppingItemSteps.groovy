package shoppingListEdit

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import com.kms.katalon.core.util.KeywordUtil
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import io.cucumber.java.en.Then
import io.cucumber.datatable.DataTable
import org.openqa.selenium.Keys
import org.openqa.selenium.By
import org.openqa.selenium.support.ui.WebDriverWait
import java.time.Duration
import shoppingList.ShoppingListSteps

class EditShoppingItemSteps {
    private final ShoppingListSteps shopping = new ShoppingListSteps()
    private final List originals = [
        [id: 'us52-milk', name: 'Milk', quantity: 2, unit: 'liters', checked: true],
        [id: 'us52-bread', name: 'Bread', quantity: null, unit: '', checked: false]
    ]

    private TestObject css(String selector) {
        TestObject object = new TestObject('US52 ' + selector)
        object.addProperty('css', ConditionType.EQUALS, selector)
        return object
    }

    private TestObject field(String id) {
        return css('[data-testid="' + id + '"]')
    }

    // Do not wait for an absent element: one bounded polling wait avoids fixed sleeps.
    private void waitFor(String reason, Closure condition) {
        try {
            new WebDriverWait(DriverFactory.getWebDriver(), Duration.ofSeconds(8))
                .until { condition.call() ? true : null }
        } catch (org.openqa.selenium.TimeoutException failure) {
            KeywordUtil.markFailedAndStop('US52: ' + reason)
        }
    }

    private List savedItems() {
        String json = WebUI.executeJavaScript(
            "return localStorage.getItem('shoppingList');", []) as String
        assert json : 'US52: shoppingList was not persisted in localStorage.'
        return new JsonSlurper().parseText(json).items as List
    }

    // Empty setText can leave Vue's model unchanged. Keyboard deletion emits input.
    private void fillField(String id, String value) {
        if (value) {
            WebUI.setText(field(id), value)
        } else {
            WebUI.sendKeys(field(id), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(field(id), Keys.BACK_SPACE.toString())
        }
        assert WebUI.getAttribute(field(id), 'value') == value :
            "US52: failed to fill ${id} with '${value}'."
    }

    @When('I clear the optional shopping item fields in US52')
    def clearOptionalFields() {
        fillField('shopping-item-quantity', '')
        fillField('shopping-item-unit', '')
    }
    private void verifyFields(String name, String quantity, String unit) {
        [name: name, quantity: quantity, unit: unit].each { key, expected ->
            String actual = WebUI.getAttribute(field('shopping-item-' + key), 'value')
            assert actual == expected :
                "US52: field ${key} should contain '${expected}', but contains '${actual}'."
        }
    }

    @Given('US52 has an isolated shopping list with purchased Milk and unpurchased Bread')
    def seedItems() {
        // Common opens a fresh browser and seeds the profile. Only synthetic shopping
        // data is seeded here; the behaviour under test is exercised through the UI.
        WebUI.executeJavaScript('localStorage.setItem("shoppingList", arguments[0]);',
            [JsonOutput.toJson([items: originals])])
        WebUI.setViewPortSize(390, 844)
        WebUI.comment('US52: prepare two known items at mobile viewport; no pantry data is changed.')
    }

    @When('I edit shopping item {string} in US52')
    def editItem(String name) {
        // Locate the row by its visible name, not its position or generated ID.
        String xpath = "//*[@data-testid='shopping-list-item'][.//*[@data-testid='shopping-list-item-name' and normalize-space()='${name}']]//*[@data-testid='shopping-list-item-edit']"
        TestObject button = new TestObject('US52 edit ' + name)
        button.addProperty('xpath', ConditionType.EQUALS, xpath)
        WebUI.comment('US52: open Edit for ' + name + '; missing button may mean the application is on the wrong branch.')
        assert WebUI.waitForElementClickable(button, 8) : 'US52: Edit button unavailable for ' + name
        WebUI.click(button)
        assert WebUI.waitForElementVisible(field('shopping-item-dialog'), 8) : 'US52: edit dialog did not open.'
        WebUI.verifyElementText(field('shopping-item-save'), 'Save changes')
    }

    @Then('the US52 edit form contains {string}, {string} and {string}')
    def currentFields(String name, String quantity, String unit) {
        verifyFields(name, quantity, unit)
    }

    @Then('the US52 edit form is closed')
    def closed() {
        waitFor('The dialog should close after a successful save or cancellation.') {
            DriverFactory.getWebDriver().findElements(By.cssSelector('[data-testid="shopping-item-dialog"]'))
                .every { !it.isDisplayed() }
        }
    }

    @Then('US52 saved items retain their original IDs and purchase states')
    def preservedIdentity() {
        waitFor('Edited details, IDs and purchase states were not persisted correctly.') {
            savedItems() == [
                [id: 'us52-milk', name: 'Oat milk', quantity: 3, unit: 'bottles', checked: true],
                [id: 'us52-bread', name: 'Wholemeal bread', quantity: 2, unit: 'loaves', checked: false]
            ]
        }
    }

    @Then('US52 original shopping items are unchanged')
    def unchanged() {
        assert savedItems() == originals :
            'US52: cancelling or rejecting an edit changed the saved items. Actual: ' + savedItems()
        shopping.verifyCount(2)
        shopping.verifyQuantity('Milk', '2 liters')
        shopping.verifyPurchased('Milk')
        shopping.verifyToBuy('Bread')
    }

    @Then('the US52 add form is empty')
    def emptyAdd() {
        verifyFields('', '', '')
        WebUI.verifyElementText(field('shopping-item-save'), 'Add item')
    }

    @Then('these US52 edits are rejected without changing saved items:')
    def invalidEdits(DataTable table) {
        // All validation rows share one browser and one open form, keeping this fast.
        table.asMaps(String, String).each { row ->
            WebUI.comment("US52: reject name='${row.name}', quantity='${row.quantity}', unit='${row.unit}'; expected: ${row.error}")
            fillField('shopping-item-name', row.name ?: '')
            fillField('shopping-item-quantity', row.quantity ?: '')
            fillField('shopping-item-unit', row.unit ?: '')
            shopping.saveItem()
            assert WebUI.waitForElementVisible(field('shopping-item-error'), 8) :
                'US52: expected validation error but none appeared. Input: ' + row
            WebUI.verifyElementText(field('shopping-item-error'), row.error)
            WebUI.verifyElementVisible(field('shopping-item-dialog'))
            assert savedItems() == originals :
                'US52: invalid input changed persisted data. Input: ' + row + '; actual: ' + savedItems()
        }
    }

    @Then('US52 Milk has no optional quantity or unit and remains purchased')
    def clearedOptionalFields() {
        List expected = [
            [id: 'us52-milk', name: 'Milk', quantity: null, unit: '', checked: true],
            originals[1]
        ]
        waitFor('Clearing optional fields should persist without changing IDs or purchase status.') {
            savedItems() == expected
        }
        shopping.verifyPurchased('Milk')
        TestObject quantity = new TestObject('US52 Milk quantity must be absent')
        quantity.addProperty('xpath', ConditionType.EQUALS,
            "//*[@data-testid='shopping-list-item'][.//*[@data-testid='shopping-list-item-name' and normalize-space()='Milk']]//*[@data-testid='shopping-list-item-quantity']")
        WebUI.verifyElementNotPresent(quantity, 1)
    }

    @After(value = '@US52', order = 1000)
    void closeUS52Browser() {
        // Other packages already have untagged cleanup hooks. Avoid closing twice.
        try {
            if (DriverFactory.getWebDriver() != null) WebUI.closeBrowser()
        } catch (com.kms.katalon.core.webui.exception.BrowserNotOpenedException ignored) {
            // Another package's untagged After hook has already closed this session.
        }
    }
}
