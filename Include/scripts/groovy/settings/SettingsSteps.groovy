package settings

import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.SelectorMethod
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import internal.GlobalVariable

import io.cucumber.java.After
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import selectors.Selectors

class SettingsSteps {

    private static final int TIMEOUT = 10

    private TestObject byXpath(String xpath) {
        TestObject target = new TestObject('settings: ' + xpath)
        target.setSelectorMethod(SelectorMethod.XPATH)
        target.setSelectorValue(SelectorMethod.XPATH, xpath)
        return target
    }

    private String profileRow(String name) {
        return "//*[@data-testid='settings-page']//div[span[normalize-space()='${name}']]"
    }

    @When('I open the settings page')
    void openSettingsPage() {
        WebUI.navigateToUrl(GlobalVariable.G_APP_URL + '/settings')

        assert WebUI.waitForElementVisible(Selectors.byTestId('settings-page'), TIMEOUT) :
            'Expected the settings page to be displayed'
    }

    @Then('the settings page should list the profile {string}')
    void listsProfile(String name) {
        assert WebUI.waitForElementVisible(byXpath(profileRow(name)), TIMEOUT) :
            "Expected the profile '${name}' to be listed in Settings"
    }

    @Then('the profile {string} should be marked as active')
    void profileIsActive(String name) {
        TestObject badge = byXpath(profileRow(name) + "//*[@data-testid='active-profile-badge']")

        assert WebUI.waitForElementVisible(badge, TIMEOUT) :
            "Expected '${name}' to show the Active badge"
    }

    @Then('the profile {string} should not be marked as active')
    void profileIsNotActive(String name) {
        TestObject badge = byXpath(profileRow(name) + "//*[@data-testid='active-profile-badge']")

        assert WebUI.verifyElementNotPresent(badge, 2, FailureHandling.OPTIONAL) :
            "Expected '${name}' not to show the Active badge"
    }

    @When('I export my data')
    void exportMyData() {
        WebUI.executeJavaScript('''
            window.__exportText = null;
            const original = URL.createObjectURL.bind(URL);
            URL.createObjectURL = (blob) => {
                new Response(blob).text().then((text) => { window.__exportText = text; });
                return original(blob);
            };
        ''', [])

        assert WebUI.waitForElementClickable(Selectors.byTestId('export-button'), TIMEOUT)
        WebUI.click(Selectors.byTestId('export-button'))
    }

    @Then('the export success message should be displayed')
    void exportSuccessDisplayed() {
        assert WebUI.waitForElementVisible(Selectors.byTestId('export-success'), TIMEOUT) :
            'Expected the export success message'
    }

    @Then('the exported file should contain the profile {string}')
    void exportedFileContains(String name) {
        String text = null

        for (int i = 0; i < 10 && !text; i++) {
            text = WebUI.executeJavaScript('return window.__exportText;', [])
            if (!text) WebUI.delay(1)
        }

        assert text : 'The app did not create an export file'
        assert text.contains('"smartpantry-export"') : 'The file is not a SmartPantry export'
        assert text.contains(name) : "The export does not contain the profile '${name}'"
    }

    @After('@US53 or @US56')
    void closeBrowser() {
        try {
            WebUI.closeBrowser()
        } catch (Exception ignored) {
        }
    }
}