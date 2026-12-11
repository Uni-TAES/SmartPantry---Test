package uiPolish

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput

import internal.GlobalVariable

import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import selectors.Selectors

class UiPolishSteps {
    private static final int TIMEOUT = 20
    private static final String SUGGESTION_TITLES =
        "return Array.from(document.querySelectorAll('[data-testid=\"dashboard-suggestion\"] h3')).map(e => e.textContent.trim());"

    private final String baseUrl = GlobalVariable.G_APP_URL.toString().replaceAll('/+$', '')

    @After("@US76.1")
    void closeBrowserAfterUiPolish() {
        try {
            WebUI.closeBrowser()
        } catch (Exception ignored) {
        }
    }

    private void seedHousehold(String diet, List allergies) {
        Map profile = [
            id: 'profile-ui-polish',
            name: 'My Household',
            servingCount: 2,
            dietaryLifestyle: diet,
            allergies: allergies,
            excludedIngredients: [],
            isDefault: true,
            createdAt: '2026-01-01T00:00:00.000Z',
            updatedAt: '2026-01-01T00:00:00.000Z'
        ]
        Map store = [profiles: [profile], activeProfileId: profile.id]

        WebUI.openBrowser('')
        WebUI.navigateToUrl(baseUrl)
        WebUI.executeJavaScript('localStorage.clear(); localStorage.setItem("profiles", arguments[0]);', [JsonOutput.toJson(store)])
    }

    private List suggestedTitles() {
        return WebUI.executeJavaScript(SUGGESTION_TITLES, []) as List
    }

    @Given('a household with a {string} diet and no allergies')
    void householdWithoutAllergies(String diet) {
        seedHousehold(diet, [])
    }

    @Given('a household with a {string} diet that is allergic to {string}')
    void householdWithAllergy(String diet, String allergy) {
        seedHousehold(diet, [allergy])
    }

    @When('I go to the dashboard')
    void goToDashboard() {
        WebUI.navigateToUrl(baseUrl)
        assert WebUI.waitForElementVisible(Selectors.byTestId('dashboard-suggestions'), TIMEOUT): 'The dashboard suggestions section did not appear'
    }

    @When('I use the Sous-Chef shortcut')
    void useSousChefShortcut() {
        WebUI.click(Selectors.byTestId('dashboard-open-sous-chef'))
    }

    @Then('I should see {int} suggested recipes')
    void suggestedRecipeCount(int expected) {
        int actual = suggestedTitles().size()

        assert actual == expected: "Expected ${expected} suggested recipes but found ${actual}"
    }

    @Then('the first suggested recipe should be {string}')
    void firstSuggestedRecipe(String title) {
        List titles = suggestedTitles()

        assert titles && titles[0] == title: "Expected the first suggestion to be '${title}' but found ${titles}"
    }

    @Then('the Sous-Chef page should be displayed')
    void sousChefDisplayed() {
        assert WebUI.waitForElementVisible(Selectors.byTestId('sous-chef-heading'), TIMEOUT): 'The Sous-Chef page did not open'
    }
}
