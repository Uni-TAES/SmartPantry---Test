package expirationAlerts

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then

import java.time.LocalDate

class ExpirationAlerts {

    // One instance per scenario: products accumulate across the Given steps
    private List products = []

    private TestObject byXpath(String name, String xpath) {
        TestObject object = new TestObject(name)
        object.addProperty('xpath', ConditionType.EQUALS, xpath)
        return object
    }

    private TestObject byTestId(String id) {
        return byXpath('testid ' + id, "//*[@data-testid='" + id + "']")
    }

    private String itemXpath(String container, String item, String nameId, String name) {
        return "//*[@data-testid='" + container + "']//*[@data-testid='" + item + "'][.//*[@data-testid='" +
            nameId + "' and normalize-space()='" + name + "']]"
    }

    private String soonXpath(String name) {
        return itemXpath('expiration-alerts-soon', 'expiration-alert-item', 'expiration-alert-name', name)
    }

    private String expiredXpath(String name) {
        return itemXpath('expiration-alerts-expired', 'expiration-expired-item', 'expiration-expired-name', name)
    }

    private void addProduct(String name, LocalDate expiration) {
        products << [
            id: UUID.randomUUID().toString(),
            name: name,
            storage: 'Fridge',
            quantity: '1',
            measurementUnit: 'unit',
            expirationDate: expiration.toString() + 'T12:00:00.000Z'
        ]

        String storageJson = JsonOutput.toJson([products: products, categories: []])

        WebUI.executeJavaScript(
            "localStorage.setItem('pantry', ${JsonOutput.toJson(storageJson)})",
            []
        )
    }

    @Given('the pantry has the product {string} expiring in {int} day(s)')
    def productExpiringIn(String name, int days) {
        addProduct(name, LocalDate.now().plusDays(days))
    }

    @Given('the pantry has the product {string} that expired {int} day(s) ago')
    def productExpiredAgo(String name, int days) {
        addProduct(name, LocalDate.now().minusDays(days))
    }

    @Then('I should see the expiration alerts area')
    def verifyAlertsArea() {
        WebUI.waitForElementVisible(byTestId('expiration-alerts'), 10)
    }

    @Then('the product {string} should appear in the expiring soon alerts')
    def verifyInSoon(String name) {
        WebUI.waitForElementVisible(byTestId('expiration-alerts'), 10)
        WebUI.verifyElementPresent(byXpath('soon ' + name, soonXpath(name)), 5)
    }

    @Then('the product {string} should not appear in the expiring soon alerts')
    def verifyNotInSoon(String name) {
        WebUI.waitForElementVisible(byTestId('expiration-alerts'), 10)
        WebUI.verifyElementNotPresent(byXpath('soon ' + name, soonXpath(name)), 5)
    }

    @Then('the product {string} should appear in the expired alerts')
    def verifyInExpired(String name) {
        WebUI.waitForElementVisible(byTestId('expiration-alerts'), 10)
        WebUI.verifyElementPresent(byXpath('expired ' + name, expiredXpath(name)), 5)
    }

    @Then('the product {string} should not appear in the expired alerts')
    def verifyNotInExpired(String name) {
        WebUI.waitForElementVisible(byTestId('expiration-alerts'), 10)
        WebUI.verifyElementNotPresent(byXpath('expired ' + name, expiredXpath(name)), 5)
    }

    @Then('the expiring soon alert for {string} should show the date in {int} day(s)')
    def verifyAlertDate(String name, int days) {
        LocalDate date = LocalDate.now().plusDays(days)

        WebUI.waitForElementVisible(byXpath('soon ' + name, soonXpath(name)), 10)

        // "19 Nov 2026": the month name varies with the browser locale, so only day and year are checked
        String text = WebUI.getText(
            byXpath('alert date ' + name, soonXpath(name) + "//*[@data-testid='expiration-alert-date']")).trim()

        assert text.startsWith("${date.dayOfMonth} ") && text.endsWith("${date.year}") :
            "Expected a date for day ${date.dayOfMonth} of ${date.year}, but found '${text}'"
    }

    @Then('I should see the no expiring products message')
    def verifyEmptyMessage() {
        WebUI.waitForElementVisible(byTestId('expiration-alerts-empty'), 10)
    }
}