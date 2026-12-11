package cookMode

import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.driver.DriverFactory
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput


import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import selectors.Selectors

class CookModeSteps {

    private static final String RECIPE_ID = '900001'
    private static final String RECIPE_TITLE = 'Cook Mode Test Rice'
    private static final int TIMEOUT = 10

    private TestObject byId(String id) {
        Selectors.byTestId(id)
    }

    private void visible(String id) {
        assert WebUI.waitForElementVisible(byId(id), TIMEOUT):
            "Expected element to be visible: ${id}"
    }

    private void click(String id) {
        visible(id)

        assert WebUI.waitForElementClickable(byId(id), TIMEOUT):
            "Expected element to be clickable: ${id}"

        WebUI.click(byId(id))
    }

    private void absent(String id) {
        assert WebUI.waitForElementNotPresent(byId(id), TIMEOUT):
            "Expected element not to be present: ${id}"
    }

    private String recipeInformationResponse(boolean includeSteps = true) {
        List steps = includeSteps ? [
            [
                number: 1,
                step: 'Rinse the rice thoroughly.',
                ingredients: [[id: 1001, name: 'rice', amount: 100, unit: 'g']],
                length: [number: 3, unit: 'seconds']
            ],
            [
                number: 2,
                step: 'Cook the rice until tender.',
                ingredients: [],
                length: null
            ],
            [
                number: 3,
                step: 'Serve the cooked rice.',
                ingredients: [[id: 1001, name: 'rice', amount: 50, unit: 'g']],
                length: [number: 2, unit: 'seconds']
            ]
        ] : []

        return JsonOutput.toJson([
            id: 900001,
            title: RECIPE_TITLE,
            summary: 'A deterministic recipe used by the Cook Mode browser tests.',
            readyInMinutes: 10,
            servings: 2,
            extendedIngredients: [
                [id: 1001, name: 'rice', amount: 200, unit: 'g']
            ],
            analyzedInstructions: includeSteps ? [[steps: steps]] : []
        ])
    }

    /**
     * Install the fetch stub before the application bundle executes.
     * The Spoonacular client captures fetch when its module is initialized,
     * so replacing window.fetch after the SPA has loaded is too late.
     */
    private void installRecipeRequestStub(String mode) {
        String responseBody = recipeInformationResponse(mode != 'no-steps')
        String responseLiteral = JsonOutput.toJson(responseBody)

        String source = """
            (() => {
                const originalFetch = window.fetch.bind(window);

                window.fetch = async (input, init) => {
                    const url = input instanceof Request ? input.url : String(input);

                    if (url.includes('/recipes/${RECIPE_ID}/information')) {
                        if ('${mode}' === 'error') {
                            return new Response(
                                JSON.stringify({ message: 'Fixture unavailable' }),
                                {
                                    status: 503,
                                    headers: { 'Content-Type': 'application/json' }
                                }
                            );
                        }

                        return new Response(${responseLiteral}, {
                            status: 200,
                            headers: { 'Content-Type': 'application/json' }
                        });
                    }

                    return originalFetch(input, init);
                };
            })();
        """

        def driver = DriverFactory.getWebDriver()
        driver.executeCdpCommand(
            'Page.addScriptToEvaluateOnNewDocument',
            [source: source]
        )
    }

    private void seedBrowserStores(boolean includeRice) {
        Map pantry = [
            products: includeRice ? [[
                id: 'cook-mode-rice',
                name: 'rice',
                storage: 'Pantry',
                quantity: '1',
                measurementUnit: 'kg',
                expirationDate: null
            ]] : [],
            categories: [
                [id: 'storage-fridge', name: 'Fridge'],
                [id: 'storage-freezer', name: 'Freezer'],
                [id: 'storage-pantry', name: 'Pantry']
            ]
        ]

        // CookMode calls recipeBook.markAsPrepared(). Seed the recipe there
        // so completion is observable without relying on another test.
        Map recipeBook = [
            recipes: [[
                id: RECIPE_ID,
                title: RECIPE_TITLE,
                summary: 'A deterministic recipe used by the Cook Mode browser tests.',
                readyInMinutes: 10,
                servings: 2,
                ingredients: [[id: 1001, name: 'rice', amount: 200, unit: 'g']],
                steps: [],
                preparationCount: 0
            ]],
            collections: []
        ]

        WebUI.executeJavaScript('''
            localStorage.setItem('pantry', arguments[0]);
            localStorage.setItem('recipeBook', arguments[1]);
        ''', [
            JsonOutput.toJson(pantry),
            JsonOutput.toJson(recipeBook)
        ])
    }

    private void prepareFixture(boolean includeRice, String mode) {
        seedBrowserStores(includeRice)
        installRecipeRequestStub(mode)

        WebUI.refresh()
        WebUI.waitForPageLoad(TIMEOUT)
    }

    private void openCookRoute() {
        WebUI.executeJavaScript("""
            window.history.pushState({}, '', '/recipes/${RECIPE_ID}/cook');
            window.dispatchEvent(new PopStateEvent('popstate'));
        """, [])

        visible('cook-mode')
    }

    @Given('the Cook Mode fixture has all ingredients and instructions')
    void fixtureWithIngredientsAndInstructions() {
        prepareFixture(true, 'success')
    }

    @Given('the Cook Mode fixture has a missing pantry ingredient')
    void fixtureWithMissingIngredient() {
        prepareFixture(false, 'success')
    }

    @Given('the Cook Mode fixture has no instructions')
    void fixtureWithoutInstructions() {
        prepareFixture(true, 'no-steps')
    }

    @Given('the Cook Mode fixture request will fail')
    void fixtureRequestFails() {
        prepareFixture(true, 'error')
    }

    @When('I open Cook Mode for the test recipe')
    void openCookMode() {
        openCookRoute()

        // Wait for any terminal page state; some scenarios intentionally have
        // no step counter (missing ingredients, no instructions, or API error).
        long deadline = System.currentTimeMillis() + (TIMEOUT * 1000)

        List<String> resultIds = [
            'cook-mode-step-counter',
            'cook-mode-missing-ingredients',
            'cook-mode-no-steps',
            'cook-mode-error'
        ]

        while (System.currentTimeMillis() < deadline) {
            for (String id : resultIds) {
                if (WebUI.verifyElementPresent(
                    byId(id),
                    1,
                    com.kms.katalon.core.model.FailureHandling.OPTIONAL
                )) {
                    return
                }
            }
        }

        assert false: 'Cook Mode did not reach a loaded, empty, or error state'
    }

    @Then('the first cooking step should be displayed')
    void firstStep() {
        WebUI.verifyElementText(
            byId('cook-mode-step-counter'),
            'Step 1 of 3'
        )

        WebUI.verifyElementText(
            byId('cook-mode-instruction'),
            'Rinse the rice thoroughly.'
        )

        assert WebUI.getAttribute(byId('cook-mode-previous'), 'disabled') != null
    }

    @Then('the second cooking step should be displayed')
    void secondStep() {
        WebUI.verifyElementText(
            byId('cook-mode-step-counter'),
            'Step 2 of 3'
        )

        WebUI.verifyElementText(
            byId('cook-mode-instruction'),
            'Cook the rice until tender.'
        )

        visible('cook-mode-no-step-ingredients')
    }

    @Then('the final cooking step should be displayed')
    void finalStep() {
        WebUI.verifyElementText(
            byId('cook-mode-step-counter'),
            'Step 3 of 3'
        )

        WebUI.verifyElementText(
            byId('cook-mode-instruction'),
            'Serve the cooked rice.'
        )

        absent('cook-mode-next')
        visible('cook-mode-finish')
    }

    @When('I move to the next cooking step')
    void nextStep() {
        click('cook-mode-next')
    }

    @When('I return to the previous cooking step')
    void previousStep() {
        click('cook-mode-previous')
    }

    @When('I move to the final cooking step')
    void moveToFinalStep() {
        click('cook-mode-next')
        click('cook-mode-next')
    }

    @Then('the previous step action should be disabled')
    void previousDisabled() {
        assert WebUI.getAttribute(byId('cook-mode-previous'), 'disabled') != null
    }

    @Then('the next step action should not be displayed')
    void nextNotDisplayed() {
        absent('cook-mode-next')
    }

    @Then('the finish recipe action should be displayed')
    void finishDisplayed() {
        visible('cook-mode-finish')
    }

    @When('I start the step timer')
    void startTimer() {
        click('cook-mode-timer-start')
    }

    @When('I pause the step timer')
    void pauseTimer() {
        click('cook-mode-timer-pause')
    }

    @When('I resume the step timer')
    void resumeTimer() {
        click('cook-mode-timer-resume')
    }

    @When('I reset the step timer')
    void resetTimer() {
        click('cook-mode-timer-reset')
    }

    @Then('the step timer should be running')
    void timerRunning() {
        WebUI.verifyElementAttributeValue(
            byId('cook-mode-timer'),
            'data-timer-status',
            'running',
            5
        )
    }

    @Then('the step timer should be paused')
    void timerPaused() {
        WebUI.verifyElementAttributeValue(
            byId('cook-mode-timer'),
            'data-timer-status',
            'paused',
            5
        )
    }

    @Then('the step timer should be idle')
    void timerIdle() {
        WebUI.verifyElementAttributeValue(
            byId('cook-mode-timer'),
            'data-timer-status',
            'idle',
            5
        )
    }

    @Then('the step timer should show {string}')
    void timerShows(String value) {
        WebUI.verifyElementText(byId('cook-mode-timer-time'), value)
    }

    @When('I open the step timer editor')
    void openTimerEditor() {
        click('cook-mode-timer-edit')
        visible('cook-mode-timer-editor')
    }

    
        
    
    @Then('the timer editor should show the current duration')
    void editorCurrentDuration() {
        WebUI.verifyElementAttributeValue(
            byId('cook-mode-timer-minutes'),
            'value',
            '0',
            5
        )

        WebUI.verifyElementAttributeValue(
            byId('cook-mode-timer-seconds'),
            'value',
            '3',
            5
        )
    }

    private void enterValue(String id, String value) {
        visible(id)

        WebUI.clearText(byId(id))
        WebUI.setText(byId(id), value)
    }

    @When('I set the timer duration to zero')
    void setZeroDuration() {
        enterValue('cook-mode-timer-minutes', '0')
        enterValue('cook-mode-timer-seconds', '0')
    }

    @When('I set the step timer duration to {int} minute(s) and {int} second(s)')
    void setTimerDuration(int minutes, int seconds) {
        enterValue('cook-mode-timer-minutes', String.valueOf(minutes))
        enterValue('cook-mode-timer-seconds', String.valueOf(seconds))
    }

    @Then('the timer duration should be invalid')
    void durationInvalid() {
        visible('cook-mode-timer-validation')

        assert WebUI.getAttribute(byId('cook-mode-timer-save'), 'disabled') != null
    }

    @When('I save the step timer duration')
    void saveTimerDuration() {
        click('cook-mode-timer-save')
        absent('cook-mode-timer-editor')
    }

    @When('I cancel the timer editor')
    void cancelTimerEditor() {
        visible('cook-mode-timer-editor')

        WebUI.click(byId('cook-mode-timer-editor'))

        WebUI.executeJavaScript("""
            const editor = document.querySelector('[data-testid="cook-mode-timer-editor"]');
            const buttons = [...editor.querySelectorAll('button')];

            buttons.find(button => button.textContent.trim() === 'Cancel')?.click();
        """, [])

        absent('cook-mode-timer-editor')
    }

    @Then('the current step should not show a timer')
    void currentStepHasNoTimer() {
        absent('cook-mode-timer')
    }

    @Then('the step timer completion alert should be displayed')
    void timerAlertDisplayed() {
        visible('cook-mode-timer-alert')
    }

    @When('I dismiss the step timer completion alert')
    void dismissTimerAlert() {
        click('cook-mode-timer-dismiss')
    }

    @Then('the step timer completion alert should not be displayed')
    void timerAlertDismissed() {
        absent('cook-mode-timer-alerts')
    }

    @When('I finish the recipe')
    void finishRecipe() {
        click('cook-mode-finish')
		visible('meal-summary')
		click('meal-summary-skip')
    }

    @Then('the recipe completion message should be displayed')
    void completionMessage() {
        visible('cook-mode-completion')

        assert WebUI.getText(byId('cook-mode-completion'))
            .contains("You made ${RECIPE_TITLE}")
    }

    private int preparationCount() {
        return (WebUI.executeJavaScript("""
            const book = JSON.parse(localStorage.getItem('recipeBook') || '{}');
            const recipe = (book.recipes || []).find(item => item.id === '${RECIPE_ID}');

            return recipe ? recipe.preparationCount : -1;
        """, []) as Number).intValue()
    }

    @Then('the recipe should be marked as prepared')
    void recipePrepared() {
        assert preparationCount() == 1
    }

    @Then('the recipe should not be marked as prepared')
    void recipeNotPrepared() {
        assert preparationCount() == 0
    }

    @When('I exit Cook Mode')
    void exitCookMode() {
        click('cook-mode-exit')
    }

    @When('I return to the recipe')
    void returnToRecipe() {
        click('cook-mode-finish-exit')
    }

    @Then('the recipe details page should be displayed')
    void recipeDetails() {
        visible('recipe-details')

        WebUI.verifyElementText(
            byId('recipe-details-title'),
            RECIPE_TITLE
        )
    }

    @Then('the missing ingredients message should list {string}')
    void missingIngredient(String ingredient) {
        visible('cook-mode-missing-ingredients')

        assert WebUI.getText(byId('cook-mode-missing-ingredients'))
            .contains(ingredient)
    }

    @Then('cooking instructions and step navigation should not be displayed')
    void cookingUiBlocked() {
        [
            'cook-mode-instruction',
            'cook-mode-timer',
            'cook-mode-next',
            'cook-mode-finish'
        ].each { absent(it) }
    }

    @Then('the no cooking instructions message should be displayed')
    void noInstructions() {
        visible('cook-mode-no-steps')

        assert WebUI.getText(byId('cook-mode-no-steps'))
            .contains('does not include preparation steps')
    }

    @Then('the finish recipe action should not be displayed')
    void finishNotDisplayed() {
        absent('cook-mode-finish')
    }

    @Then('the recipe unavailable message should be displayed')
    void recipeUnavailable() {
        visible('cook-mode-error')

        assert WebUI.getText(byId('cook-mode-error'))
            .contains('We could not load this recipe right now.')
    }

    @When('I retry loading the recipe')
    void retryRecipe() {
        click('cook-mode-retry')
    }
}