package sousChef

import com.kms.katalon.core.testobject.SelectorMethod
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

import internal.GlobalVariable

import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

class SousChefSteps {
    private static final String RESULT = "//*[@data-testid='sous-chef-result']"
    private final String baseUrl = GlobalVariable.G_APP_URL.toString().replaceAll('/+$', '')
    private boolean browserOpened = false

    private TestObject element(String xpath) {
        TestObject target = new TestObject('US13/US27: ' + xpath)
        target.setSelectorMethod(SelectorMethod.XPATH)
        target.setSelectorValue(SelectorMethod.XPATH, xpath)
        return target
    }

    private TestObject testId(String id) {
        return element("//*[@data-testid='${id}']")
    }

    private void openCleanBrowser() {
        WebUI.openBrowser('')
        browserOpened = true
        WebUI.navigateToUrl(baseUrl)
        WebUI.executeJavaScript('localStorage.clear();', [])
    }

    @Given('no household profile is saved for Sous-Chef')
    void noHousehold() {
        openCleanBrowser()
    }

    @When('I visit the Sous-Chef directly')
    void visitSousChefDirectly() {
        WebUI.navigateToUrl(baseUrl + '/sous-chef')
    }

    @Then('I see household onboarding instead of the Sous-Chef')
    void verifyOnboarding() {
        assert WebUI.waitForElementVisible(testId('onboarding'), 10)
        assert java.net.URI.create(WebUI.getUrl()).path == '/onboarding'
    }

    @Given('an active household with four servings and two pantry ingredients for Sous-Chef')
    void seedHouseholdAndPantry() {
        openCleanBrowser()

        Map profile = [
            id: 'sous-chef-household',
            name: 'Sous-Chef test household',
            servingCount: 4,
            dietaryLifestyle: 'Vegan',
            allergies: ['Peanuts'],
            noAllergies: false,
            excludedIngredients: ['Onion'],
            noExcludedIngredients: false,
            isDefault: true,
            createdAt: '2026-01-01T10:00:00.000Z',
            updatedAt: '2026-01-01T10:00:00.000Z'
        ]
        Map pantry = [
            products: [
                [id: 'sous-chef-rice', name: 'Rice', storage: 'Pantry', quantity: '500',
                 measurementUnit: 'g', expirationDate: null],
                [id: 'sous-chef-carrots', name: 'Carrots', storage: 'Fridge', quantity: '2',
                 measurementUnit: 'unit', expirationDate: null]
            ],
            categories: []
        ]

        WebUI.executeJavaScript(
            '''
            localStorage.setItem('profiles', arguments[0]);
            localStorage.setItem('pantry', arguments[1]);
            ''',
            [JsonOutput.toJson([profiles: [profile], activeProfileId: profile.id]),
             JsonOutput.toJson(pantry)]
        )
        WebUI.navigateToUrl(baseUrl + '/dashboard')
    }

    @When('I open the Sous-Chef from the dashboard')
    void openSousChefFromDashboard() {
        TestObject link = testId('dashboard-open-sous-chef')
        assert WebUI.waitForElementClickable(link, 10)
        WebUI.click(link)
        assert WebUI.waitForElementVisible(testId('sous-chef-heading'), 10)
        assert java.net.URI.create(WebUI.getUrl()).path == '/sous-chef'
    }

    @Then('I can see the pantry ingredients and generation is disabled until I select one')
    void verifyIngredientSelectionStartsEmpty() {
        assert WebUI.waitForElementVisible(testId('sous-chef-ingredient-sous-chef-rice'), 10)
        WebUI.verifyElementVisible(testId('sous-chef-ingredient-sous-chef-carrots'))
        WebUI.verifyElementHasAttribute(testId('sous-chef-generate'), 'disabled', 5)
    }

    @When('I select only Rice and generate using a fixed recipe response')
    void generateFromRice() {
        Map recipe = [
            title: 'Lemon rice',
            servings: 4,
            preparationTime: 5,
            cookingTime: 15,
            ingredients: [[name: 'Rice', quantity: 150, unit: 'g']],
            instructions: ['Rinse the rice.', 'Cook the rice.']
        ]

        // Intercept Gemini and capture the recipe request inside its user message.
        WebUI.executeJavaScript(
            '''
            const result = JSON.stringify({ status: 'generated', recipe: JSON.parse(arguments[0]) });
            const originalFetch = window.fetch.bind(window);
            window.sousChefTestRequests = [];
            window.fetch = (input, options) => {
                const url = new URL(input instanceof Request ? input.url : input, location.href);
                if (url.origin === 'https://generativelanguage.googleapis.com' && url.pathname.endsWith(':generateContent')) {
                    const method = options?.method ?? (input instanceof Request ? input.method : 'GET');
                    if (method.toUpperCase() !== 'POST') {
                        return Promise.resolve(new Response(null, { status: 405 }));
                    }
                    const payload = JSON.parse(options.body);
                    window.sousChefTestRequests.push(JSON.parse(payload.contents[0].parts[0].text));
                    return Promise.resolve(new Response(JSON.stringify({ candidates: [{ content: { parts: [{ text: result }] } }] }), {
                        status: 200,
                        headers: { 'Content-Type': 'application/json' }
                    }));
                }
                return originalFetch(input, options);
            };
            ''',
            [JsonOutput.toJson(recipe)]
        )

        WebUI.click(testId('sous-chef-ingredient-sous-chef-rice'))
        TestObject generate = testId('sous-chef-generate')
        assert WebUI.waitForElementClickable(generate, 5)
        WebUI.click(generate)
    }

    @Then('the recipe request contains only Rice and the active household constraints')
    void verifyRecipeRequest() {
        assert WebUI.waitForElementVisible(testId('sous-chef-result'), 10)
        String requestJson = WebUI.executeJavaScript(
            'return JSON.stringify(window.sousChefTestRequests);', []
        ) as String

        assert new JsonSlurper().parseText(requestJson) == [[
            ingredients: ['Rice'],
            servings: 4,
            dietaryLifestyle: 'Vegan',
            allergies: ['Peanuts'],
            excludedIngredients: ['Onion']
        ]]
    }

    @Then('the recipe shows its title, portions, times, measured ingredient and ordered steps')
    void verifyStructuredRecipe() {
        WebUI.verifyElementText(element(RESULT + '//h2'), 'Lemon rice')
        String summary = WebUI.getText(element(RESULT + '/p'))
        assert summary.contains('4 servings')
        assert summary.contains('5 min prep')
        assert summary.contains('15 min cooking')

        WebUI.verifyElementText(element(RESULT + '//ul/li[1]'), '150 g — Rice')
        WebUI.verifyElementText(element(RESULT + '//ol/li[1]'), 'Rinse the rice.')
        WebUI.verifyElementText(element(RESULT + '//ol/li[2]'), 'Cook the rice.')
    }

    @After
    void closeSousChefBrowser() {
        if (browserOpened) {
            WebUI.closeBrowser()
        }
    }
}
