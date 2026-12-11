package mobileData

import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.SelectorMethod
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import internal.GlobalVariable

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import selectors.Selectors

class MobileDataSteps {

    private static final int TIMEOUT = 10

    private TestObject xpath(String expression) {
        TestObject target = new TestObject('US81: ' + expression)
        target.setSelectorMethod(SelectorMethod.XPATH)
        target.setSelectorValue(SelectorMethod.XPATH, expression)
        return target
    }

    private void recordDownloads() {
        WebUI.executeJavaScript('''
            HTMLAnchorElement.prototype.click = function () { window.__downloaded = this.download; };
        ''', [])
    }

    @Given('my phone screen is {int} by {int} pixels')
    void phoneScreen(int width, int height) {
        WebUI.setViewPortSize(width, height)
    }

    @Given('my phone can share files')
    void phoneCanShare() {
        recordDownloads()

        WebUI.executeJavaScript('''
            const original = window.matchMedia.bind(window);
            window.matchMedia = (query) => query.includes('pointer: coarse')
                ? { matches: true, media: query, addEventListener() {}, removeEventListener() {}, addListener() {}, removeListener() {} }
                : original(query);
            Object.defineProperty(navigator, 'canShare', { configurable: true, value: () => true });
            Object.defineProperty(navigator, 'share', {
                configurable: true,
                value: async (data) => { window.__shared = data.files[0].name; }
            });
        ''', [])
    }

    @Given('I cancel the share sheet')
    void cancelShareSheet() {
        WebUI.executeJavaScript('''
            Object.defineProperty(navigator, 'share', {
                configurable: true,
                value: async () => { throw new DOMException('cancelled', 'AbortError'); }
            });
        ''', [])
    }

    @Given('downloads are recorded instead of saved')
    void downloadsRecorded() {
        recordDownloads()
    }

    @When('I export my data from the phone')
    void exportData() {
        assert WebUI.waitForElementClickable(Selectors.byTestId('export-button'), TIMEOUT) : 'Expected the export button'
        WebUI.click(Selectors.byTestId('export-button'))
    }

    @When('I open the dashboard on my phone')
    void openDashboard() {
        WebUI.navigateToUrl(GlobalVariable.G_APP_URL + '/dashboard')
        assert WebUI.waitForElementVisible(Selectors.byTestId('mobile-navigation'), TIMEOUT) : 'Expected the mobile navigation'
    }

    @When('I switch to the profile {string} from the phone menu')
    void switchProfile(String name) {
        assert WebUI.waitForElementClickable(Selectors.byTestId('mobile-navigation-profile'), TIMEOUT) : 'Expected the profile button'
        WebUI.click(Selectors.byTestId('mobile-navigation-profile'))

        TestObject option = xpath(
            "//*[starts-with(@data-testid, 'mobile-navigation-profile-option-')][contains(., '${name}')]")

        assert WebUI.waitForElementClickable(option, TIMEOUT) : "No profile named ${name} in the menu"
        WebUI.click(option)
    }

    @Then('the export should be shared as a JSON file')
    void exportShared() {
        assert WebUI.waitForElementVisible(Selectors.byTestId('export-success'), TIMEOUT) : 'Expected the export confirmation'

        List result = WebUI.executeJavaScript('return [window.__shared || null, window.__downloaded || null];', []) as List

        assert result[0] ==~ /smartpantry-export-\d{4}-\d{2}-\d{2}\.json/ : "The shared file was ${result[0]}"
        assert result[1] == null : 'The file should be shared, not downloaded'
    }

    @Then('the export should be downloaded as a JSON file')
    void exportDownloaded() {
        assert WebUI.waitForElementVisible(Selectors.byTestId('export-success'), TIMEOUT) : 'Expected the export confirmation'

        String name = WebUI.executeJavaScript('return window.__downloaded || null;', []) as String

        assert name ==~ /smartpantry-export-\d{4}-\d{2}-\d{2}\.json/ : "The downloaded file was ${name}"
    }

    @Then('no export message should be shown')
    void noExportMessage() {
        WebUI.delay(2)

        assert WebUI.verifyElementNotPresent(Selectors.byTestId('export-success'), 2, FailureHandling.OPTIONAL) :
            'No success message should appear after cancelling'
        assert WebUI.verifyElementNotPresent(Selectors.byTestId('export-error'), 2, FailureHandling.OPTIONAL) :
            'No error message should appear after cancelling'
    }

    @Then('the phone menu should show {string} as the active profile')
    void activeProfileInMenu(String name) {
        WebUI.delay(1)

        String text = WebUI.executeJavaScript(
            'return document.querySelector(\'[data-testid="mobile-navigation-active-profile"]\').textContent;', []) as String

        assert text.contains(name) : "The active profile in the menu was '${text.trim()}'"
    }
}