package recipes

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
 * US10 - Search recipes based on pantry stock
 * US55 - Add missing ingredients from a recipe
 * US23 - Prioritize recipes that use expiring ingredients
 */
class RecipeSteps {

    private static final String BASE_URL = GlobalVariable.G_APP_URL

    // How the stubbed recipe API answers in this scenario (see RecipeApiStub)
    private String apiMode = 'ok'
    private int apiDelayMs = 0

    private TestObject byXpath(String name, String xpath) {
        TestObject object = new TestObject(name)
        object.addProperty('xpath', ConditionType.EQUALS, xpath)
        return object
    }

    private TestObject byTestId(String id) {
        return byXpath('testid ' + id, "//*[@data-testid='" + id + "']")
    }

    private String cardXpath(String title) {
        return "//*[@data-testid='recipe-card'][.//*[@data-testid='recipe-card-title' and normalize-space()='" +
            title + "']]"
    }

    private TestObject inCard(String title, String testId) {
        return byXpath(testId + ' ' + title, cardXpath(title) + "//*[@data-testid='" + testId + "']")
    }

    // Each row reads like "0.5 cup brown sugar", so match rows whose text ends with the name
    private TestObject ingredientRow(String name) {
        String text = "normalize-space(span[1])"
        return byXpath('ingredient ' + name,
            "//*[@data-testid='recipe-details-ingredient'][substring(" + text + ", string-length(" + text +
            ") - " + (name.length() - 1) + ") = '" + name + "']")
    }

    // The shopping list confirmation is fixed at the bottom of the screen, so
    // scroll the button to the middle first to make sure nothing covers it
    private void clickCentered(TestObject object) {
        WebUI.waitForElementClickable(object, 10)
        WebUI.executeJavaScript(
            "arguments[0].scrollIntoView({ block: 'center' })", [WebUI.findWebElement(object, 10)])
        WebUI.click(object)
    }

    private List<String> texts(String testId) {
        return WebUI.findWebElements(byTestId(testId), 5).collect { it.getText().trim() }
    }

    private List<String> splitList(String value) {
        return value.split(',').collect { it.trim() }.findAll { it }
    }

    private void seedPantry(List<String> names) {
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

    private void waitForCards() {
        WebUI.waitForElementVisible(byTestId('recipe-results'), 10)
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
        RecipeApiStub.setMode(apiMode, apiDelayMs)
    }

    // ---------- Recipe discovery screen ----------

    @When('I open the recipe discovery screen')
    def openRecipeScreen() {
        // Load the app on another page, install the API stub, then open the
        // recipe screen through the navigation so the page uses the stub
        WebUI.navigateToUrl("${BASE_URL}/dashboard")
        RecipeApiStub.install(apiMode, apiDelayMs)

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

        String actual = RecipeApiStub.lastIncludeIngredients()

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

    // ---------- US55 - Add missing ingredients ----------

    @When('I add the missing ingredients of {string} to the shopping list')
    def addMissingFromCard(String title) {
        waitForCards()
        clickCentered(inCard(title, 'recipe-card-add-missing'))
        WebUI.waitForElementVisible(byTestId('recipe-shopping-list-message'), 10)
    }

    @When('I add the missing ingredients from the recipe page')
    def addMissingFromRecipePage() {
        clickCentered(byTestId('recipe-details-add-missing'))
        WebUI.waitForElementVisible(byTestId('recipe-shopping-list-message'), 10)
    }

    @Then('I should see the shopping list confirmation {string}')
    def verifyShoppingListConfirmation(String message) {
        WebUI.waitForElementVisible(byTestId('recipe-shopping-list-message'), 10)

        String text = WebUI.getText(byTestId('recipe-shopping-list-message'))

        assert text.contains(message) : "Expected the confirmation to contain '${message}', but it was '${text}'"
    }

    @Then('the add missing ingredients action of {string} should be disabled')
    def verifyAddMissingDisabled(String title) {
        waitForCards()
        WebUI.verifyElementHasAttribute(inCard(title, 'recipe-card-add-missing'), 'disabled', 5)
    }

    // ---------- US23 - Expiring ingredients ----------

    @Then('the recipe cards should be in the order {string}')
    def verifyCardOrder(String titles) {
        waitForCards()

        List<String> actual = texts('recipe-card-title')

        assert actual == splitList(titles) : "Expected the recipes in the order ${splitList(titles)}, but found ${actual}"
    }

    @Then('the recipe card {string} should be the last recipe card')
    def verifyLastCard(String title) {
        waitForCards()

        List<String> actual = texts('recipe-card-title')

        assert actual && actual.last() == title : "Expected '${title}' to be the last recipe, but the order was ${actual}"
    }

    @Then('the recipe card {string} should be marked as using expiring {string}')
    def verifyCardExpiring(String title, String names) {
        waitForCards()

        String text = WebUI.getText(inCard(title, 'recipe-card-expiring'))
        String expected = "Uses expiring: ${splitList(names).join(', ')}".toString()

        assert text.contains('Use soon') && text.contains(expected) :
            "Expected '${title}' to be marked with 'Use soon' and '${expected}', but found '${text}'"
    }

    @Then('the recipe card {string} should not be marked as using expiring ingredients')
    def verifyCardNotExpiring(String title) {
        waitForCards()
        WebUI.verifyElementNotPresent(inCard(title, 'recipe-card-expiring'), 3)
    }

    @Then('no recipe card should be marked as using expiring ingredients')
    def verifyNoCardExpiring() {
        waitForCards()
        WebUI.verifyElementNotPresent(byTestId('recipe-card-expiring'), 3)
    }
}
