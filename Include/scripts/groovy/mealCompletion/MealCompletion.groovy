package mealCompletion

import static recipeSearch.RecipeSearch.byTestId
import static recipeSearch.RecipeSearch.byXpath
import static recipeSearch.RecipeSearch.clickCentered
import static recipeSearch.RecipeSearch.splitList

import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput

import internal.GlobalVariable
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import recipeSearch.RecipeSearch

/**
 * US45, US49, US58, US61, US64, US65 - Meal completion after Cook Mode.
 *
 * Uses the fake recipe API and the recipe steps of RecipeSearch. The pantry
 * and the Recipe Book are read from localStorage, where the app saves them.
 */
class MealCompletion {

    private static final String BASE_URL = GlobalVariable.G_APP_URL

    // ---------- Helpers ----------

    private static String itemXpath(String name) {
        return "//*[@data-testid='meal-summary-item'][.//*[@data-testid='meal-summary-name' and normalize-space()='" +
            name + "']]"
    }

    private static TestObject inItem(String name, String testId) {
        return byXpath(testId + ' ' + name, itemXpath(name) + "//*[@data-testid='" + testId + "']")
    }

    private static void waitForSummary() {
        WebUI.waitForElementVisible(byTestId('meal-summary'), 10)
    }

    private static void waitForResult() {
        WebUI.waitForElementVisible(byTestId('cook-mode-completion'), 10)
    }

    // The quantity of a pantry product, or null when it is not in the pantry
    private static String pantryQuantity(String name) {
        return WebUI.executeJavaScript("""
            const pantry = JSON.parse(localStorage.getItem('pantry') || '{"products":[]}');
            const product = pantry.products.find((item) => item.name === ${JsonOutput.toJson(name)});
            return product ? String(product.quantity) : null;
        """.toString(), [])
    }

    // How many times the saved recipe was cooked, or -1 when it is not saved.
    // Also checks that the recipe is saved only once.
    private static int timesCooked(String title) {
        return WebUI.executeJavaScript("""
            const book = JSON.parse(localStorage.getItem('recipeBook') || '{"recipes":[]}');
            const saved = book.recipes.filter((recipe) => recipe.title === ${JsonOutput.toJson(title)});
            if (saved.length > 1) return -2;
            return saved.length ? saved[0].preparationCount : -1;
        """.toString(), []) as int
    }

    // ---------- Pantry and Recipe Book ----------

    // "Rice: 3 cups, Milk: 2 cups"
    @Given('the pantry has the stock {string}')
    def pantryWithStock(String stock) {
        List products = splitList(stock).collect { String entry ->
            String[] parts = entry.split(':')
            String[] amount = parts[1].trim().split(' ', 2)

            [
                id: UUID.randomUUID().toString(),
                name: parts[0].trim(),
                storage: 'Pantry',
                quantity: amount[0],
                measurementUnit: amount.length > 1 ? amount[1] : 'units',
                expirationDate: null
            ]
        }

        String storageJson = JsonOutput.toJson([products: products, categories: []])

        WebUI.executeJavaScript("localStorage.setItem('pantry', ${JsonOutput.toJson(storageJson)})", [])
    }

    @Given('the Recipe Book contains {string} cooked {int} time(s)')
    def recipeBookWith(String title, int count) {
        // Same id as the recipe in the fake API, so the app knows it is saved
        Map recipe = [id: '103', title: title, ingredients: [], steps: [], preparationCount: count]
        String storageJson = JsonOutput.toJson([recipes: [recipe], collections: []])

        WebUI.executeJavaScript("localStorage.setItem('recipeBook', ${JsonOutput.toJson(storageJson)})", [])
    }

    // ---------- Cook Mode ----------

    @When('I finish cooking the recipe {string}')
    def finishCooking(String title) {
        RecipeSearch steps = new RecipeSearch()
        steps.openRecipeScreen()
        steps.searchRecipes()
        steps.openRecipe(title)

        clickCentered(byTestId('recipe-details-start-cooking'))
        WebUI.waitForElementVisible(byTestId('cook-mode-instruction'), 10)

        while (!WebUI.verifyElementPresent(byTestId('cook-mode-finish'), 1, FailureHandling.OPTIONAL)) {
            WebUI.click(byTestId('cook-mode-next'))
        }

        WebUI.click(byTestId('cook-mode-finish'))
        waitForSummary()
    }

    @Then('the Start Cooking button should be disabled')
    def verifyStartCookingDisabled() {
        WebUI.verifyElementHasAttribute(byTestId('recipe-details-start-cooking'), 'disabled', 5)
        WebUI.verifyElementVisible(byTestId('recipe-details-missing-ingredients'))
    }

    // ---------- Meal summary ----------

    @When('I increase the quantity of {string} in the meal summary')
    def increaseQuantity(String name) {
        clickCentered(inItem(name, 'meal-summary-increase'))
    }

    @When('I set the quantity of {string} in the meal summary to {string}')
    def setQuantity(String name, String quantity) {
        TestObject input = inItem(name, 'meal-summary-quantity')
        WebUI.waitForElementVisible(input, 10)
        WebUI.clearText(input)
        WebUI.setText(input, quantity)
    }

    @When('I choose to save the recipe to my Recipe Book')
    def chooseToSave() {
        clickCentered(byTestId('meal-summary-save'))
    }

    @When('I confirm the meal')
    def confirmMeal() {
        clickCentered(byTestId('meal-summary-confirm'))
        waitForResult()
    }

    @When('I skip the pantry update')
    def skipUpdate() {
        clickCentered(byTestId('meal-summary-skip'))
        waitForResult()
    }

    @When('I go back to the cooking steps')
    def backToSteps() {
        clickCentered(byTestId('meal-summary-back'))
        WebUI.waitForElementVisible(byTestId('cook-mode-finish'), 10)
    }

    @Then('the meal summary should list {int} ingredient(s)')
    def verifyItemCount(int expected) {
        waitForSummary()

        int actual = WebUI.findWebElements(byTestId('meal-summary-item'), 5).size()

        assert actual == expected : "Expected ${expected} ingredients in the meal summary, but found ${actual}"
    }

    @Then('the meal summary should show {string} with quantity {string} and unit {string}')
    def verifyItem(String name, String quantity, String unit) {
        TestObject input = inItem(name, 'meal-summary-quantity')
        WebUI.waitForElementVisible(input, 10)

        String actual = WebUI.getAttribute(input, 'value')

        assert actual == quantity : "Expected ${name} to show quantity '${quantity}', but it showed '${actual}'"
        WebUI.verifyElementText(inItem(name, 'meal-summary-unit'), unit)
    }

    @Then('the meal summary should offer to confirm and to skip the pantry update')
    def verifyOptions() {
        WebUI.verifyElementVisible(byTestId('meal-summary-confirm'))
        WebUI.verifyElementVisible(byTestId('meal-summary-skip'))
    }

    @Then('the meal summary should show a quantity error')
    def verifyQuantityError() {
        WebUI.waitForElementVisible(byTestId('meal-summary-error'), 5)
    }

    @Then('the confirm meal button should be disabled')
    def verifyConfirmDisabled() {
        WebUI.verifyElementHasAttribute(byTestId('meal-summary-confirm'), 'disabled', 5)
    }

    @Then('the meal summary should warn that only {string} of {string} are available')
    def verifyShortage(String amount, String name) {
        TestObject warning = inItem(name, 'meal-summary-shortage')
        WebUI.waitForElementVisible(warning, 5)

        String text = WebUI.getText(warning)

        assert text.contains("You only have ${amount}") :
            "Expected a warning about having only ${amount}, but it was '${text}'"
    }

    @Then('the meal summary should not offer to save the recipe')
    def verifyNoSaveOption() {
        WebUI.verifyElementNotPresent(byTestId('meal-summary-save'), 5)
    }

    // ---------- Result ----------

    @Then('I should see that the pantry was updated')
    def verifyStockUpdated() {
        WebUI.verifyElementVisible(byTestId('cook-mode-stock-updated'))
    }

    @Then('I should see that the pantry was not changed')
    def verifyStockSkipped() {
        WebUI.verifyElementVisible(byTestId('cook-mode-stock-skipped'))
    }

    @Then('I should see that {string} was used up')
    def verifyUsedUp(String name) {
        String text = WebUI.getText(byTestId('cook-mode-removed'))

        assert text.contains(name) : "Expected '${name}' to be listed as used up, but it was '${text}'"
    }

    @Then('I should see that I cooked this recipe {string}')
    def verifyCookedCount(String times) {
        String text = WebUI.getText(byTestId('cook-mode-cooked-count'))

        assert text.contains("cooked this recipe ${times}") :
            "Expected 'cooked this recipe ${times}', but it was '${text}'"
    }

    @Then('the pantry product {string} should have quantity {string}')
    def verifyPantryQuantity(String name, String quantity) {
        String actual = pantryQuantity(name)

        assert actual == quantity : "Expected ${name} to have quantity '${quantity}', but it had '${actual}'"
    }

    @Then('the pantry should no longer contain {string}')
    def verifyNotInPantry(String name) {
        String actual = pantryQuantity(name)

        assert actual == null : "Expected ${name} to be removed from the pantry, but it has quantity '${actual}'"
    }

    @Then('the Recipe Book should contain {string} cooked {int} time(s)')
    def verifyTimesCooked(String title, int expected) {
        int actual = timesCooked(title)

        assert actual != -1 : "Expected '${title}' to be saved in the Recipe Book"
        assert actual != -2 : "Expected '${title}' to be saved only once in the Recipe Book"
        assert actual == expected : "Expected '${title}' to be cooked ${expected} time(s), but it was ${actual}"
    }

    // ---------- Recipe Book page ----------

    @When('I open the Recipe Book')
    def openRecipeBook() {
        WebUI.navigateToUrl("${BASE_URL}/recipes/book")
        WebUI.waitForElementVisible(byTestId('saved-recipe-card'), 10)
    }

    @Then('the Recipe Book card {string} should show {string}')
    def verifyRecipeBookCard(String title, String text) {
        TestObject card = byXpath('saved recipe ' + title,
            "//*[@data-testid='saved-recipe-card'][contains(normalize-space(), '" + title + "')]")
        WebUI.waitForElementVisible(card, 10)

        String actual = WebUI.getText(card)

        assert actual.contains(text) : "Expected the '${title}' card to show '${text}', but it showed '${actual}'"
    }
}
