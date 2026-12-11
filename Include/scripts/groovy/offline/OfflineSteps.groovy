package offline

import com.kms.katalon.core.testobject.SelectorMethod
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput

import internal.GlobalVariable

import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import selectors.Selectors

class OfflineSteps {

    private static final int TIMEOUT = 10

    private TestObject xpath(String expression) {
        TestObject target = new TestObject('US77: ' + expression)
        target.setSelectorMethod(SelectorMethod.XPATH)
        target.setSelectorValue(SelectorMethod.XPATH, expression)
        return target
    }

    @After('@US77')
    void closeBrowser() {
        try {
            WebUI.closeBrowser()
        } catch (Exception ignored) {
        }
    }

    @Given('my shopping list has {string}')
    void seedShoppingList(String name) {
        String json = JsonOutput.toJson([items: [[id: 'seed-1', name: name, quantity: 1, unit: 'l', checked: false]]])
        WebUI.executeJavaScript('localStorage.setItem("shoppingList", arguments[0]);', [json])
    }

    @Given('the screen is phone sized')
    void phoneSized() {
        WebUI.setViewPortSize(390, 844)
    }

    @When('I open the app at {string}')
    void openApp(String path) {
        WebUI.navigateToUrl(GlobalVariable.G_APP_URL + path)
        assert WebUI.waitForElementVisible(Selectors.byTestId('mobile-navigation'), TIMEOUT) : 'Expected the mobile navigation'
    }

    @When('my phone loses its connection')
    void loseConnection() {
        WebUI.executeJavaScript('''
            window.__fetchCalls = 0;
            window.fetch = () => {
                window.__fetchCalls++;
                return Promise.reject(new TypeError('Failed to fetch'));
            };
            Object.defineProperty(navigator, 'onLine', { configurable: true, get: () => false });
            window.dispatchEvent(new Event('offline'));
        ''', [])
    }

    @When('my phone gets its connection back')
    void connectionBack() {
        WebUI.executeJavaScript('''
            Object.defineProperty(navigator, 'onLine', { configurable: true, get: () => true });
            window.dispatchEvent(new Event('online'));
        ''', [])
    }

    @When('I go to the shopping list from the navigation')
    void openShoppingList() {
        assert WebUI.waitForElementClickable(Selectors.byTestId('mobile-navigation-shopping-list'), TIMEOUT) :
            'Expected the shopping list navigation item'
        WebUI.click(Selectors.byTestId('mobile-navigation-shopping-list'))
        assert WebUI.waitForElementVisible(Selectors.byTestId('shopping-list-page'), TIMEOUT) : 'Expected the shopping list page'
    }

    @When('I add the shopping item {string}')
    void addShoppingItem(String name) {
        assert WebUI.waitForElementClickable(Selectors.byTestId('shopping-list-add'), TIMEOUT) : 'Expected the add item button'
        WebUI.click(Selectors.byTestId('shopping-list-add'))

        assert WebUI.waitForElementVisible(Selectors.byTestId('shopping-item-name'), TIMEOUT) : 'Expected the item form'
        WebUI.setText(Selectors.byTestId('shopping-item-name'), name)
        WebUI.click(Selectors.byTestId('shopping-item-save'))
    }

    @Then('the offline notice should be shown')
    void noticeShown() {
        TestObject banner = Selectors.byTestId('offline-banner')

        assert WebUI.waitForElementVisible(banner, TIMEOUT) : 'Expected the offline notice'
        assert WebUI.getText(banner).contains('You are offline') : "The notice said '${WebUI.getText(banner)}'"
    }

    @Then('the offline notice should not be shown')
    void noticeHidden() {
        assert WebUI.waitForElementNotPresent(Selectors.byTestId('offline-banner'), 5) : 'The offline notice should not be shown'
    }

    @Then('the shopping list should show {string}')
    void shoppingListShows(String name) {
        TestObject item = xpath("//*[@data-testid='shopping-list-item-name'][normalize-space()='${name}']")

        assert WebUI.waitForElementVisible(item, TIMEOUT) : "Expected '${name}' in the shopping list"
    }

    @Then('the app should not have needed the network')
    void noNetworkNeeded() {
        Number calls = WebUI.executeJavaScript('return window.__fetchCalls;', []) as Number

        assert calls == 0 : "The app made ${calls} network request(s) while offline"
    }
}