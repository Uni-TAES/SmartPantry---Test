package sousChef

import com.kms.katalon.core.testobject.SelectorMethod
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

import internal.GlobalVariable
import org.openqa.selenium.Keys

import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

class SousChefSteps {
    private static final String RESULT = "//*[@data-testid='sous-chef-result']"
    // The application labels AI recipes after parsing the provider response.
    // Keep provider fixtures unprefixed so the test verifies that behaviour.
    private static final String RECIPE_TITLE = '[AI] Lemon rice'
    private static final String ALTERNATIVE_TITLE = '[AI] Herb rice'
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

    private Map fixedRecipe(int servings) {
        return [
            title: 'Lemon rice',
            servings: servings,
            preparationTime: 5,
            cookingTime: 15,
            ingredients: [[name: 'Rice', quantity: 150, unit: 'g']],
            instructions: ['Rinse the rice.', 'Cook the rice.']
        ]
    }

    private void stubGenerationResponses(List<Map> responses) {
        // Keep real clicks and capture each UI request; replace only the generation response.
        WebUI.executeJavaScript(
            '''
            const responses = JSON.parse(arguments[0]);
            const originalFetch = window.fetch.bind(window);
            window.sousChefTestRequests = [];
            window.fetch = (input, options) => {
                const url = new URL(input instanceof Request ? input.url : input, location.href);
                if (url.origin !== 'https://generativelanguage.googleapis.com' || !url.pathname.endsWith(':generateContent')) {
                    return originalFetch(input, options);
                }
                if (options?.method?.toUpperCase() !== 'POST') {
                    return Promise.resolve(new Response(null, { status: 405 }));
                }
                const payload = JSON.parse(options.body);
                window.sousChefTestRequests.push(JSON.parse(payload.contents[0].parts[0].text));
                const result = responses.shift();
                if (!result) {
                    return Promise.reject(new Error('Unexpected recipe generation request.'));
                }
                if (result.status === 'timeout') {
                    return Promise.reject(new DOMException('Recipe generation timed out.', 'TimeoutError'));
                }
                const text = JSON.stringify(result);
                return Promise.resolve(new Response(
                    JSON.stringify({ candidates: [{ content: { parts: [{ text }] } }] }),
                    { status: 200, headers: { 'Content-Type': 'application/json' } }
                ));
            };
            ''',
            [JsonOutput.toJson(responses)]
        )
    }

    private List generationRequests() {
        String requestJson = WebUI.executeJavaScript(
            'return JSON.stringify(window.sousChefTestRequests);', []
        ) as String
        return new JsonSlurper().parseText(requestJson) as List
    }

    private void clickGenerate() {
        TestObject generate = testId('sous-chef-generate')
        assert WebUI.waitForElementClickable(generate, 5)
        WebUI.click(generate)
    }

    @When('I select only Rice and generate using a fixed recipe response')
    void generateFromRice() {
        stubGenerationResponses([[status: 'generated', recipe: fixedRecipe(4)]])
        selectRice()
        clickGenerate()
    }
    @Then('the recipe request contains only Rice and the active household constraints')
    void verifyRecipeRequest() {
        assert WebUI.waitForElementVisible(testId('sous-chef-result'), 10)
        assert generationRequests() == [[
            ingredients: ['Rice'],
            servings: 4,
            dietaryLifestyle: 'Vegan',
            allergies: ['Peanuts'],
            excludedIngredients: ['Onion']
        ]]
    }

    @Then('the recipe shows its title, portions, times, measured ingredient and ordered steps')
    void verifyStructuredRecipe() {
        WebUI.verifyElementText(element(RESULT + '//h2'), RECIPE_TITLE)
        String summary = WebUI.getText(element(RESULT + '/p'))
        assert summary.contains('4 servings')
        assert summary.contains('5 min prep')
        assert summary.contains('15 min cooking')

        WebUI.verifyElementText(element(RESULT + '//ul/li[1]'), '150 g — Rice')
        WebUI.verifyElementText(element(RESULT + '//ol/li[1]'), 'Rinse the rice.')
        WebUI.verifyElementText(element(RESULT + '//ol/li[2]'), 'Cook the rice.')
    }

    @When('I select Rice in the Sous-Chef')
    void selectRice() {
        WebUI.click(testId('sous-chef-ingredient-sous-chef-rice'))
    }

    @When('I change the Sous-Chef servings to {string}')
    void changeServings(String servings) {
        WebUI.setText(testId('sous-chef-servings'), servings)
    }

    @Then('the Sous-Chef servings field shows {string}')
    void verifyServingsField(String servings) {
        TestObject target = testId('sous-chef-servings')
        assert WebUI.waitForElementVisible(target, 10)
        WebUI.verifyElementAttributeValue(target, 'value', servings, 5)
    }

    @When('I generate with a simulated timeout followed by a successful recipe')
    void generateWithTimeoutThenSuccess() {
        stubGenerationResponses([
            [status: 'timeout'],
            [status: 'generated', recipe: fixedRecipe(2)]
        ])
        clickGenerate()
    }

    @Then('I see a timeout message and can try again')
    void verifyTimeout() {
        TestObject alert = element("//*[@role='alert' and contains(., 'Recipe generation timed out.')]")
        assert WebUI.waitForElementVisible(alert, 10)
        WebUI.verifyElementText(testId('sous-chef-generate'), 'Try again')
    }

    @When('I retry generation without editing the form')
    void retryGeneration() {
        clickGenerate()
    }

    @Then('both generation requests contain the same ingredients and servings')
    void verifyRetryRequest() {
        assert WebUI.waitForElementVisible(testId('sous-chef-result'), 10)
        List requests = generationRequests()
        assert requests.size() == 2
        assert requests[0].ingredients == ['Rice']
        assert requests[0].servings == 2
        assert requests[1] == requests[0]
    }

    @When('I generate with a fixed recipe for {int} servings')
    void generateForServings(int servings) {
        stubGenerationResponses([[status: 'generated', recipe: fixedRecipe(servings)]])
        clickGenerate()
    }

    @Then('the recipe request uses {int} servings')
    void verifyRequestedServings(int servings) {
        assert WebUI.waitForElementVisible(testId('sous-chef-result'), 10)
        List requests = generationRequests()
        assert requests.size() == 1
        assert requests[0].servings == servings
    }

    @Then('the Sous-Chef recipe shows {string}')
    void verifyRecipeServings(String servingsText) {
        assert WebUI.waitForElementVisible(testId('sous-chef-result'), 10)
        assert WebUI.getText(element(RESULT + '/p')).contains(servingsText)
    }

    @When('I reload the Sous-Chef page')
    void reloadSousChef() {
        WebUI.refresh()
    }

    @When('I generate with an explicit no-recipe response')
    void generateWithNoRecipe() {
        stubGenerationResponses([[status: 'no_recipe', recipe: null]])
        clickGenerate()
    }

    @Then('I see guidance to change ingredients and Rice stays selected')
    void verifyNoRecipeGuidance() {
        TestObject alert = element("//*[@role='alert' and contains(., 'Try adding or changing ingredients.')]")
        assert WebUI.waitForElementVisible(alert, 10)
        WebUI.verifyElementChecked(testId('sous-chef-ingredient-sous-chef-rice'), 5)
        WebUI.verifyElementNotPresent(testId('sous-chef-result'), 1)
    }

    @Then('filtering the Sous-Chef pantry preserves the selected Rice')
    void verifyPantrySearch() {
        TestObject search = testId('sous-chef-pantry-search')
        TestObject rice = testId('sous-chef-ingredient-sous-chef-rice')
        TestObject carrots = testId('sous-chef-ingredient-sous-chef-carrots')

        WebUI.setText(search, 'CARROT')
        WebUI.verifyElementVisible(carrots)
        WebUI.verifyElementNotPresent(rice, 2)

        WebUI.setText(search, 'banana')
        assert WebUI.waitForElementVisible(
            element("//*[normalize-space(text())='No pantry ingredients match your search.']"), 5
        )

        WebUI.sendKeys(search, Keys.chord(Keys.CONTROL, 'a'))
        WebUI.sendKeys(search, Keys.BACK_SPACE.toString())
        assert WebUI.waitForElementVisible(rice, 5)
        WebUI.verifyElementChecked(rice, 5)
        WebUI.verifyElementVisible(carrots)
    }

    @Given('two households with different Sous-Chef constraints')
    void seedTwoHouseholds() {
        seedHouseholdAndPantry()
        WebUI.executeJavaScript(
            '''
            const state = JSON.parse(localStorage.getItem('profiles'));
            state.profiles.push({
                ...state.profiles[0],
                id: 'sous-chef-second-household',
                name: 'Second test household',
                servingCount: 2,
                dietaryLifestyle: 'Vegetarian',
                allergies: ['Sesame'],
                excludedIngredients: ['Mushrooms'],
                isDefault: false
            });
            localStorage.setItem('profiles', JSON.stringify(state));
            ''',
            []
        )
        WebUI.refresh()
    }

    @When('I switch to the second household from the Sous-Chef')
    void switchHousehold() {
        verifyServingsField('4')
        changeServings('6')

        TestObject menu = testId('desktop-navigation-profile')
        assert WebUI.waitForElementClickable(menu, 10)
        WebUI.click(menu)

        TestObject option = testId('desktop-navigation-profile-option-sous-chef-second-household')
        assert WebUI.waitForElementClickable(option, 10)
        WebUI.click(option)
    }

    @Then('the request uses the second household constraints')
    void verifySecondHouseholdRequest() {
        assert WebUI.waitForElementVisible(testId('sous-chef-result'), 10)
        assert generationRequests() == [[
            ingredients: ['Rice'],
            servings: 2,
            dietaryLifestyle: 'Vegetarian',
            allergies: ['Sesame'],
            excludedIngredients: ['Mushrooms']
        ]]
    }

    @When('I enter the Sous-Chef preference {string}')
    void enterPreference(String preference) {
        WebUI.setText(testId('sous-chef-preferences'), preference)
    }

    @When('I generate a recipe with a second response ready for an alternative')
    void generateWithAlternativeReady() {
        stubGenerationResponses([
            [status: 'generated', recipe: fixedRecipe(4)],
            [status: 'generated', recipe: fixedRecipe(4) + [title: 'Herb rice']]
        ])
        clickGenerate()
        assert WebUI.waitForElementVisible(testId('sous-chef-result'), 10)
        WebUI.verifyElementText(element(RESULT + '//h2'), RECIPE_TITLE)
    }

    @When('I select Carrots in the Sous-Chef')
    void selectCarrots() {
        WebUI.click(testId('sous-chef-ingredient-sous-chef-carrots'))
    }

    @When('I request another Sous-Chef recipe')
    void requestAnotherRecipe() {
        TestObject button = testId('sous-chef-generate-another')
        assert WebUI.waitForElementClickable(button, 10)
        WebUI.click(button)
    }

    @Then('the alternative uses the original Sous-Chef request and previous title')
    void verifyAlternativeRequest() {
        assert WebUI.waitForElementVisible(element(RESULT + "//h2[normalize-space(.)='${ALTERNATIVE_TITLE}']"), 10)
        List requests = generationRequests()
        assert requests.size() == 2
        assert requests[0] == [
            ingredients: ['Rice'],
            servings: 4,
            dietaryLifestyle: 'Vegan',
            allergies: ['Peanuts'],
            excludedIngredients: ['Onion'],
            preferences: 'Keep it mild.'
        ]
        assert requests[1] == requests[0] + [previousRecipeTitle: RECIPE_TITLE]
    }

    @When('I save the generated recipe without a collection')
    void saveGeneratedRecipe() {
        TestObject save = testId('sous-chef-save-recipe')
        assert WebUI.waitForElementClickable(save, 10)
        WebUI.click(save)

        TestObject withoutCollection = testId('save-without-collection')
        assert WebUI.waitForElementClickable(withoutCollection, 10)
        WebUI.click(withoutCollection)
        WebUI.verifyElementText(save, 'Recipe saved')
    }

    @When('I open the recipe book and reload it')
    void reloadRecipeBook() {
        WebUI.navigateToUrl(baseUrl + '/recipes/book')
        assert WebUI.waitForElementVisible(testId('saved-recipe-card'), 10)
        WebUI.refresh()
    }

    @Then('I can open the saved generated recipe and see its cooking instructions')
    void verifySavedRecipe() {
        String card = "//*[@data-testid='saved-recipe-card'][.//h3[normalize-space(.)='${RECIPE_TITLE}']]"
        TestObject link = element(card + "//a[normalize-space(.)='View recipe']")
        assert WebUI.waitForElementClickable(link, 10)
        WebUI.click(link)
        assert WebUI.waitForElementVisible(testId('recipe-details-title'), 10)
        WebUI.verifyElementText(testId('recipe-details-title'), RECIPE_TITLE)

        TestObject startCooking = testId('recipe-details-start-cooking')
        assert WebUI.waitForElementClickable(startCooking, 10)
        WebUI.click(startCooking)
        assert WebUI.waitForElementVisible(testId('cook-mode-instruction'), 10)
        WebUI.verifyElementText(testId('cook-mode-instruction'), 'Rinse the rice.')
    }


    @After
    void closeSousChefBrowser() {
        if (browserOpened) {
            WebUI.closeBrowser()
        }
    }
}
