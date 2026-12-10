package mobileDesign

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput

import internal.GlobalVariable

import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import selectors.Selectors

class MobileDesignSteps {
    private final String baseUrl = GlobalVariable.G_APP_URL

    @After
    void closeMobileDesignBrowser() {
        try {
            WebUI.closeBrowser()
        } catch (Exception ignored) {
        }
    }

    @Given("I use a phone screen of {int} by {int} pixels")
    void phoneScreen(int width, int height) {
        WebUI.setViewPortSize(width, height)
    }

    @When("I open the {string} page on the phone")
    void openPage(String page) {
        WebUI.navigateToUrl(baseUrl + '/' + page)
        assert WebUI.waitForElementVisible(Selectors.byTestId('mobile-navigation'), 10): "The mobile navigation did not appear on /${page}"
    }

    @When("I tap the {string} control on the phone")
    void tap(String testId) {
        assert WebUI.waitForElementClickable(Selectors.byTestId(testId), 10): "${testId} is not on the page"
        WebUI.click(Selectors.byTestId(testId))
    }

    @Then("the mobile navigation should be shown instead of the desktop one")
    void mobileNavigationShown() {
        WebUI.verifyElementVisible(Selectors.byTestId('mobile-navigation'))
        WebUI.verifyElementNotVisible(Selectors.byTestId('desktop-navigation'))
    }

    @Then("the page should not scroll sideways")
    void noSidewaysScroll() {
        Number overflow = WebUI.executeJavaScript('return document.documentElement.scrollWidth - window.innerWidth;', []) as Number

        assert overflow.intValue() <= 1: "The page is ${overflow} px wider than the screen"
    }

    @Then("every main navigation item should be at least {int} pixels wide and tall")
    void navigationTouchSize(int minimum) {
        List ids = ['dashboard', 'pantry', 'shopping-list', 'recipes'].collect { 'mobile-navigation-' + it }

        List sizes = WebUI.executeJavaScript('''
            return JSON.parse(arguments[0]).map(id => {
                const rect = document.querySelector('[data-testid="' + id + '"]').getBoundingClientRect();
                return Math.min(rect.width, rect.height);
            });
        ''', [JsonOutput.toJson(ids)]) as List

        sizes.eachWithIndex { size, index ->
            assert (size as Number) >= minimum: "${ids[index]} is only ${size} px"
        }
    }

    @Then("the {string} control should be at least {int} pixels tall")
    void controlHeight(String testId, int minimum) {
        assert WebUI.waitForElementVisible(Selectors.byTestId(testId), 10): "${testId} is not on the page"

        Number height = WebUI.executeJavaScript(
            'return document.querySelector(\'[data-testid="\' + arguments[0] + \'"]\').getBoundingClientRect().height;',
            [testId]
        ) as Number

        assert height >= minimum: "${testId} is only ${height} px tall"
    }

    @Then("the {string} dialog should be a sheet at the bottom of the screen")
    void dialogAtBottom(String testId) {
        assert WebUI.waitForElementVisible(Selectors.byTestId(testId), 10): "${testId} did not open"
        WebUI.delay(1)

        List values = WebUI.executeJavaScript('''
            const rect = document.querySelector('[data-testid="' + arguments[0] + '"]').getBoundingClientRect();
            return [rect.top, rect.bottom, rect.width, window.innerHeight, window.innerWidth];
        ''', [testId]) as List

        double top = values[0] as double
        double bottom = values[1] as double
        double width = values[2] as double
        double screenHeight = values[3] as double
        double screenWidth = values[4] as double

        assert Math.abs(bottom - screenHeight) <= 1: "The dialog ends at ${bottom} px, the screen at ${screenHeight} px"
        assert width >= screenWidth - 1: "The dialog is ${width} px wide on a ${screenWidth} px screen"
        assert top > 0: "The dialog covers the whole screen"
    }

    @Then("the {string} control should be in the lower half of the screen")
    void controlInLowerHalf(String testId) {
        List values = WebUI.executeJavaScript('''
            const rect = document.querySelector('[data-testid="' + arguments[0] + '"]').getBoundingClientRect();
            return [rect.top, window.innerHeight];
        ''', [testId]) as List

        assert (values[0] as double) > (values[1] as double) / 2: "${testId} starts at ${values[0]} px, above the middle of the screen"
    }
}