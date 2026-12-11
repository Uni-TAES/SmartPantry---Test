package recipeSearch

import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput

import internal.GlobalVariable
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

/**
 * US10 - Search recipes based on pantry stock.
 *
 * Also has the steps and helpers shared by the other recipe features
 * (US55 AddMissingIngredients, US23 ExpiringRecipes): opening the recipe
 * screen, searching, and the fake Spoonacular API.
 */
class RecipeSearch {

    private static final String BASE_URL = GlobalVariable.G_APP_URL

    // How the fake recipe API answers in this scenario
    private String apiMode = 'ok'
    private int apiDelayMs = 0

    // ---------- Helpers (also used by the US55 and US23 steps) ----------

    static TestObject byXpath(String name, String xpath) {
        TestObject object = new TestObject(name)
        object.addProperty('xpath', ConditionType.EQUALS, xpath)
        return object
    }

    static TestObject byTestId(String id) {
        return byXpath('testid ' + id, "//*[@data-testid='" + id + "']")
    }

    static String cardXpath(String title) {
        return "//*[@data-testid='recipe-card'][.//*[@data-testid='recipe-card-title' and normalize-space()='" +
            title + "']]"
    }

    static TestObject inCard(String title, String testId) {
        return byXpath(testId + ' ' + title, cardXpath(title) + "//*[@data-testid='" + testId + "']")
    }

    static void waitForCards() {
        WebUI.waitForElementVisible(byTestId('recipe-results'), 10)
    }

    static List<String> texts(String testId) {
        return WebUI.findWebElements(byTestId(testId), 5).collect { it.getText().trim() }
    }

    static List<String> splitList(String value) {
        return value.split(',').collect { it.trim() }.findAll { it }
    }

    // The shopping list confirmation is fixed at the bottom of the screen, so
    // scroll the button to the middle first to make sure nothing covers it
    static void clickCentered(TestObject object) {
        WebUI.waitForElementClickable(object, 10)
        WebUI.executeJavaScript(
            "arguments[0].scrollIntoView({ block: 'center' })", [WebUI.findWebElement(object, 10)])
        WebUI.click(object)
    }

    // Each row reads like "0.5 cup brown sugar", so match rows whose text ends with the name
    private static TestObject ingredientRow(String name) {
        String text = "normalize-space(span[1])"
        return byXpath('ingredient ' + name,
            "//*[@data-testid='recipe-details-ingredient'][substring(" + text + ", string-length(" + text +
            ") - " + (name.length() - 1) + ") = '" + name + "']")
    }

    private static void seedPantry(List<String> names) {
        List products = names.collect { String name ->
            [
                id: UUID.randomUUID().toString(),
                name: name,
                storage: 'Pantry',
                quantity: '1',
                measurementUnit: 'unit',
                expirationDate: null
            ]
        }

        String storageJson = JsonOutput.toJson([products: products, categories: []])

        WebUI.executeJavaScript(
            "localStorage.setItem('pantry', ${JsonOutput.toJson(storageJson)})",
            []
        )
    }

    // ---------- Fake Spoonacular API ----------
    // The browser's fetch for api.spoonacular.com is replaced by fixed answers,
    // so the tests use no API quota and always get the same recipes.

    private static Map ingredient(int id, String name, BigDecimal amount, String unit) {
        return [id: id, name: name, amount: amount, unit: unit, image: name.replace(' ', '-') + '.jpg']
    }

    private static final Map EGGS = ingredient(1123, 'eggs', 2, 'large')
    private static final Map MILK = ingredient(1077, 'milk', 2, 'cups')
    private static final Map RICE = ingredient(20444, 'rice', 1, 'cup')
    private static final Map BROWN_SUGAR = ingredient(19334, 'brown sugar', 0.5, 'cup')
    private static final Map VANILLA = ingredient(1052050, 'vanilla', 0.5, 'teaspoon')
    private static final Map SOY_SAUCE = ingredient(16124, 'soy sauce', 2, 'tablespoons')

    private static Map recipe(int id, String title, String summary, List used, List missed) {
        return [
            id: id,
            title: title,
            image: "https://img.spoonacular.com/recipes/${id}-312x231.jpg".toString(),
            summary: summary,
            sourceUrl: "https://example.com/recipes/${id}".toString(),
            readyInMinutes: 30,
            servings: 4,
            usedIngredients: used,
            missedIngredients: missed,
            unusedIngredients: []
        ]
    }

    // GET /recipes/complexSearch, in the order the API returns them
    private static final List SEARCH_RESULTS = [
        recipe(101, 'Baked Custard', '<b>Creamy</b> baked custard.', [EGGS, MILK], [BROWN_SUGAR, VANILLA]),
        recipe(102, 'Egg Fried Rice', 'A quick <i>fried rice</i>.', [EGGS, RICE], [SOY_SAUCE]),
        recipe(103, 'Rice Pudding', 'Sweet rice pudding.', [RICE, MILK], [])
    ]

    // GET /recipes/{id}/information. Spoonacular adds lines it could not
    // recognise with id -1; the app must leave them out. Every recipe has two
    // preparation steps, so Cook Mode can be used (US45-US65).
    private static final Map INFORMATION = SEARCH_RESULTS.collectEntries { Map result ->
        Map info = result.findAll { key, value -> !(key in ['usedIngredients', 'missedIngredients', 'unusedIngredients']) }
        List ingredients = (result.usedIngredients + result.missedIngredients).sort { it.name }
        info.extendedIngredients = ingredients +
            [[id: -1, name: 'other things needed', amount: 4, unit: 'servings', image: null]]
        info.analyzedInstructions = [[
            name: '',
            steps: [
                [number: 1, step: 'Prepare the ingredients.',
                    ingredients: ingredients.collect { [id: it.id, name: it.name] }],
                [number: 2, step: 'Cook and serve.', ingredients: []]
            ]
        ]]
        [(result.id.toString()): info]
    }

    /**
     * Must run before the recipe page is opened: the app keeps a reference to
     * fetch when the page is created. Reloading the page removes it.
     *
     * @param mode ok | empty (no recipes) | error (503) | limit (402, daily limit reached)
     */
    private static void installFakeApi(String mode, int delayMs) {
        WebUI.executeJavaScript("""
            window.__recipeApi = {
                mode: ${JsonOutput.toJson(mode)},
                delay: ${delayMs},
                lastIncludeIngredients: null
            };

            const search = ${JsonOutput.toJson(SEARCH_RESULTS)};
            const information = ${JsonOutput.toJson(INFORMATION)};
            const original = window.__originalFetch || window.fetch;
            window.__originalFetch = original;

            const json = (status, body) => new Response(JSON.stringify(body), {
                status,
                headers: { 'Content-Type': 'application/json' }
            });

            window.fetch = async (input, init) => {
                const url = new URL(input instanceof Request ? input.url : String(input));

                if (url.hostname !== 'api.spoonacular.com') return original(input, init);

                const api = window.__recipeApi;

                if (api.delay) await new Promise((resolve) => setTimeout(resolve, api.delay));
                if (api.mode === 'error') return json(503, { status: 'failure', code: 503 });
                if (api.mode === 'limit') {
                    return json(402, { status: 'failure', code: 402, message: 'Your daily points limit has been reached.' });
                }

                if (url.pathname === '/recipes/complexSearch') {
                    api.lastIncludeIngredients = url.searchParams.get('includeIngredients');
                    const results = api.mode === 'empty' ? [] : search;
                    return json(200, { results, offset: 0, number: results.length, totalResults: results.length });
                }

                const match = url.pathname.match(/^\\/recipes\\/(\\d+)\\/information\$/);
                if (match && information[match[1]]) return json(200, information[match[1]]);

                return json(404, { status: 'failure', code: 404 });
            };
        """.toString(), [])
    }

    // ---------- Pantry ----------

    @Given('the pantry contains the products {string}')
    def pantryWithProducts(String names) {
        seedPantry(splitList(names))
    }

    @Given('the pantry contains no products')
    def emptyPantry() {
        seedPantry([])
    }

    // ---------- Recipe API ----------

    @Given('the recipe API takes {int} second(s) to answer')
    def apiTakesSeconds(int seconds) {
        apiDelayMs = seconds * 1000
    }

    @Given('the recipe API is unavailable')
    def apiUnavailable() {
        apiMode = 'error'
    }

    @Given('the recipe API returns no recipes')
    def apiReturnsNothing() {
        apiMode = 'empty'
    }

    @Given('the recipe API daily limit has been reached')
    def apiLimitReached() {
        apiMode = 'limit'
    }

    @When('the recipe API becomes available again')
    def apiAvailableAgain() {
        apiMode = 'ok'
        apiDelayMs = 0
        WebUI.executeJavaScript(
            "if (window.__recipeApi) { window.__recipeApi.mode = 'ok'; window.__recipeApi.delay = 0; }", [])
    }

    // ---------- Recipe discovery screen ----------

    @When('I open the recipe discovery screen')
    def openRecipeScreen() {
        // Load the app on another page, install the fake API, then open the
        // recipe screen through the navigation so the page uses it
        WebUI.navigateToUrl("${BASE_URL}/dashboard")
        installFakeApi(apiMode, apiDelayMs)

        boolean desktop = WebUI.waitForElementVisible(
            byTestId('desktop-navigation-recipes'), 5, FailureHandling.OPTIONAL)
        String link = desktop ? 'desktop-navigation-recipes' : 'mobile-navigation-recipes'

        WebUI.waitForElementClickable(byTestId(link), 10)
        WebUI.click(byTestId(link))
        WebUI.waitForElementVisible(byTestId('recipe-search'), 10)
    }

    @When('I search for recipes')
    def searchRecipes() {
        WebUI.waitForElementClickable(byTestId('recipe-search'), 10)
        WebUI.click(byTestId('recipe-search'))
    }

    @When('I retry the recipe search')
    def retrySearch() {
        WebUI.waitForElementClickable(byTestId('recipe-retry'), 10)
        WebUI.click(byTestId('recipe-retry'))
    }

    @When('I open the recipe {string}')
    def openRecipe(String title) {
        waitForCards()
        clickCentered(inCard(title, 'recipe-card-link'))
        WebUI.waitForElementVisible(byTestId('recipe-details'), 10)
    }

    @When('I go back to the recipe results')
    def backToResults() {
        WebUI.click(byTestId('recipe-details-back'))
        WebUI.waitForElementVisible(byTestId('recipe-search'), 10)
    }

    @Then('the recipe search should use the pantry ingredients {string}')
    def verifyPantryIngredients(String names) {
        WebUI.waitForElementVisible(byTestId('recipe-pantry-ingredients'), 10)

        List<String> actual = texts('recipe-pantry-ingredient')

        assert actual == splitList(names) :
            "Expected the pantry ingredients ${splitList(names)}, but found ${actual}"
    }

    @Then('the recipe API should have been asked for recipes with {string}')
    def verifyApiIngredients(String expected) {
        waitForCards()

        String actual = WebUI.executeJavaScript(
            'return window.__recipeApi ? window.__recipeApi.lastIncludeIngredients : null', [])

        assert actual == expected :
            "Expected the recipe API to be asked for '${expected}', but it was asked for '${actual}'"
    }

    @Then('I should see {int} recipe card(s)')
    def verifyCardCount(int expected) {
        waitForCards()

        int actual = WebUI.findWebElements(byTestId('recipe-card'), 5).size()

        assert actual == expected : "Expected ${expected} recipe cards, but found ${actual}"
    }

    @Then('the recipe card {string} should show an image')
    def verifyCardImage(String title) {
        waitForCards()
        WebUI.verifyElementPresent(inCard(title, 'recipe-card-image'), 5)
    }

    @Then('the recipe card {string} should show the summary {string}')
    def verifyCardSummary(String title, String summary) {
        waitForCards()
        WebUI.verifyElementText(inCard(title, 'recipe-card-summary'), summary)
    }

    @Then('I should see the recipe loading state')
    def verifyLoading() {
        WebUI.waitForElementVisible(byTestId('recipe-loading'), 5)
    }

    @Then('I should not see the recipe loading state')
    def verifyNotLoading() {
        WebUI.verifyElementNotPresent(byTestId('recipe-loading'), 5)
    }

    @Then('the recipe card {string} should use {int} of my ingredients')
    def verifyCardUsed(String title, int count) {
        waitForCards()
        WebUI.verifyElementText(inCard(title, 'recipe-card-used'), "Uses ${count} of your ingredients".toString())
    }

    @Then('the recipe card {string} should be missing {string}')
    def verifyCardMissing(String title, String names) {
        waitForCards()

        List<String> missing = splitList(names)

        WebUI.verifyElementText(
            inCard(title, 'recipe-card-missing'), "Missing ${missing.size()}: ${missing.join(', ')}".toString())
    }

    @Then('the recipe card {string} should show that nothing is missing')
    def verifyCardNothingMissing(String title) {
        waitForCards()
        WebUI.verifyElementText(inCard(title, 'recipe-card-nothing-missing'), 'Nothing to buy')
    }

    @Then('I should see the recipe error {string}')
    def verifyRecipeError(String message) {
        WebUI.waitForElementVisible(byTestId('recipe-error'), 10)

        String text = WebUI.getText(byTestId('recipe-error'))

        assert text.contains(message) : "Expected the error to contain '${message}', but it was '${text}'"
    }

    @Then('I should see the no recipes found message')
    def verifyNoResults() {
        WebUI.waitForElementVisible(byTestId('recipe-no-results'), 10)
    }

    @Then('I should see the empty pantry message on the recipe screen')
    def verifyEmptyPantryMessage() {
        WebUI.waitForElementVisible(byTestId('recipe-pantry-empty'), 10)
    }

    @Then('the recipe search button should be disabled')
    def verifySearchDisabled() {
        WebUI.verifyElementHasAttribute(byTestId('recipe-search'), 'disabled', 5)
    }

    // ---------- Recipe page ----------

    @Then('I should see the recipe page for {string}')
    def verifyRecipePage(String title) {
        WebUI.waitForElementVisible(byTestId('recipe-details'), 10)
        WebUI.verifyElementText(byTestId('recipe-details-title'), title)
    }

    @Then('the recipe page should list {int} ingredient(s)')
    def verifyIngredientCount(int expected) {
        WebUI.waitForElementVisible(byTestId('recipe-details'), 10)

        int actual = WebUI.findWebElements(byTestId('recipe-details-ingredient'), 5).size()

        assert actual == expected : "Expected ${expected} ingredients on the recipe page, but found ${actual}"
    }

    @Then('the recipe page ingredient {string} should be in the pantry')
    def verifyIngredientInPantry(String name) {
        WebUI.waitForElementVisible(ingredientRow(name), 10)
        WebUI.verifyElementAttributeValue(ingredientRow(name), 'data-in-pantry', 'true', 5)
    }

    @Then('the recipe page ingredient {string} should be missing')
    def verifyIngredientMissing(String name) {
        WebUI.waitForElementVisible(ingredientRow(name), 10)
        WebUI.verifyElementAttributeValue(ingredientRow(name), 'data-in-pantry', 'false', 5)
    }
}
