package addMissingIngredients

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import static recipeSearch.RecipeSearchSteps.byTestId
import static recipeSearch.RecipeSearchSteps.clickCentered
import static recipeSearch.RecipeSearchSteps.inCard
import static recipeSearch.RecipeSearchSteps.waitForCards

/**
 * US55 - Add missing ingredients from a recipe.
 *
 * Opening the recipe screen and searching use the US10 steps
 * (RecipeSearchSteps); checking the shopping list uses the US50/US51 steps
 * (ShoppingListSteps).
 */
class AddMissingIngredientsSteps {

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
}
