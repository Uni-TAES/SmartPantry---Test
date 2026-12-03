package expiringRecipes

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.Then

import static recipeSearch.RecipeSearchSteps.byTestId
import static recipeSearch.RecipeSearchSteps.inCard
import static recipeSearch.RecipeSearchSteps.splitList
import static recipeSearch.RecipeSearchSteps.texts
import static recipeSearch.RecipeSearchSteps.waitForCards

/**
 * US23 - Prioritize recipes that use expiring ingredients.
 *
 * Opening the recipe screen and searching use the US10 steps
 * (RecipeSearchSteps); products with expiration dates use the US35 steps
 * (ExpirationAlerts).
 */
class ExpiringRecipesSteps {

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
