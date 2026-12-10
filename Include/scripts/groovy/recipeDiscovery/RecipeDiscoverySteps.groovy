package recipeDiscovery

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

class RecipeDiscoverySteps {
    private final String baseUrl = GlobalVariable.G_APP_URL.toString().replaceAll('/+$', '')
    private boolean browserOpened = false

    private TestObject element(String xpath) {
        TestObject target = new TestObject('Recipe Discovery: ' + xpath)
        target.setSelectorMethod(SelectorMethod.XPATH)
        target.setSelectorValue(SelectorMethod.XPATH, xpath)
        return target
    }

    private TestObject testId(String id) {
        return element("//*[@data-testid='${id}']")
    }

    private void click(TestObject target) {
        assert WebUI.waitForElementClickable(target, 10)
        WebUI.click(target)
    }

    @Given('a pantry with rice and two households for Recipe Discovery')
    void seedPantryAndProfiles() {
        WebUI.openBrowser('')
        browserOpened = true
        WebUI.navigateToUrl(baseUrl)

        Map profile = [
            id: 'recipe-discovery-home',
            name: 'Recipe test household',
            servingCount: 4,
            dietaryLifestyle: 'None',
            allergies: [],
            noAllergies: true,
            excludedIngredients: [],
            noExcludedIngredients: true,
            isDefault: true,
            createdAt: '2026-01-01T10:00:00.000Z',
            updatedAt: '2026-01-01T10:00:00.000Z'
        ]
        Map restricted = profile + [
            id: 'recipe-discovery-restricted',
            name: 'Restricted test household',
            servingCount: 2,
            dietaryLifestyle: 'Vegan',
            allergies: ['Peanut'],
            noAllergies: false,
            excludedIngredients: ['Onion'],
            noExcludedIngredients: false,
            isDefault: false
        ]
        Map rice = [
            id: 'recipe-discovery-rice', name: 'Rice', storage: 'Pantry',
            quantity: '500', measurementUnit: 'g', expirationDate: null
        ]

        WebUI.executeJavaScript(
            '''
            localStorage.clear();
            localStorage.setItem('profiles', arguments[0]);
            localStorage.setItem('pantry', arguments[1]);
            ''',
            [JsonOutput.toJson([profiles: [profile, restricted], activeProfileId: profile.id]),
             JsonOutput.toJson([products: [rice], categories: []])]
        )
        WebUI.navigateToUrl(baseUrl + '/dashboard')
        WebUI.maximizeWindow()
    }

    private void searchWithResponses(List responses) {
        // Install before routing to Recipe Discovery, where the provider captures fetch.
        WebUI.executeJavaScript(
            '''
            const responses = JSON.parse(arguments[0]);
            const originalFetch = window.fetch.bind(window);
            window.recipeDiscoveryTestRequests = [];

            window.fetch = (input, options) => {
                const url = new URL(input instanceof Request ? input.url : input, location.href);
                if (url.origin !== 'https://api.spoonacular.com' || url.pathname !== '/recipes/complexSearch') {
                    return originalFetch(input, options);
                }

                const params = url.searchParams;
                window.recipeDiscoveryTestRequests.push({
                    ingredients: params.get('includeIngredients'),
                    diet: params.get('diet'),
                    intolerances: params.get('intolerances'),
                    excluded: params.get('excludeIngredients')
                });

                if (!responses.length) {
                    return Promise.reject(new Error('Unexpected recipe search request.'));
                }

                const results = responses.shift();
                return Promise.resolve(new Response(
                    JSON.stringify({ results, offset: 0, number: results.length, totalResults: results.length }),
                    { status: 200, headers: { 'Content-Type': 'application/json' } }
                ));
            };
            ''',
            [JsonOutput.toJson(responses)]
        )

        click(testId('desktop-navigation-recipes'))
        click(testId('recipe-search'))
    }

    private List pantryMatches() {
        Map rice = [id: 20444, name: 'rice']
        Map garlic = [id: 11215, name: 'garlic', amount: 1, unit: 'cloves']
        return [
            [id: 401, title: 'Garlic rice', usedIngredients: [rice], missedIngredients: [garlic]],
            [id: 402, title: 'Plain rice', usedIngredients: [rice]]
        ]
    }

    @When('I search for recipes with fixed pantry matches')
    void searchPantryMatches() {
        searchWithResponses([pantryMatches()])
    }

    @Then('the recipe cards show their pantry match percentages')
    void verifyPantryMatches() {
        TestObject firstCard = element("(//*[@data-testid='recipe-card'])[1]")
        assert WebUI.waitForElementVisible(firstCard, 10)
        WebUI.verifyElementText(element("(//*[@data-testid='recipe-card-title'])[1]"), 'Garlic rice')
        WebUI.verifyElementText(element("(//*[@data-testid='recipe-card-overlap'])[1]"), '50% pantry match')
        WebUI.verifyElementText(element("(//*[@data-testid='recipe-card-overlap'])[2]"), '100% pantry match')
    }

    @When('I sort recipes by best pantry match')
    void sortByMatch() {
        WebUI.selectOptionByValue(testId('recipe-sort'), 'overlap', false)
    }

    @Then('the recipe with the highest pantry match appears first')
    void verifySortByMatch() {
        WebUI.verifyElementText(element("(//*[@data-testid='recipe-card-title'])[1]"), 'Plain rice')
        WebUI.verifyElementText(element("(//*[@data-testid='recipe-card-overlap'])[1]"), '100% pantry match')
    }

    @When('I search for recipes with a simulated empty result for the restricted household')
    void searchForRestrictedHousehold() {
        searchWithResponses([pantryMatches(), []])
        assert WebUI.waitForElementVisible(testId('recipe-results'), 10)
    }

    @When('I switch households from Recipe Discovery')
    void switchHouseholds() {
        click(testId('desktop-navigation-profile'))
        click(testId('desktop-navigation-profile-option-recipe-discovery-restricted'))
    }

    @Then('the new search uses the second household restrictions and explains the empty results')
    void verifyRestrictedSearch() {
        TestObject emptyState = testId('recipe-no-results')
        assert WebUI.waitForElementVisible(emptyState, 10)
        assert WebUI.getText(emptyState).contains("No recipes matched your pantry ingredients and the active profile's dietary restrictions.")
        String requestJson = WebUI.executeJavaScript(
            'return JSON.stringify(window.recipeDiscoveryTestRequests);', []
        ) as String
        assert new JsonSlurper().parseText(requestJson) == [
            [ingredients: 'Rice', diet: null, intolerances: null, excluded: null],
            [ingredients: 'Rice', diet: 'vegan', intolerances: 'Peanut', excluded: 'Onion']
        ]
    }

    @When('I add the missing ingredients from Garlic rice')
    void addMissingFromGarlicRice() {
        String card = "//*[@data-testid='recipe-card'][.//*[@data-testid='recipe-card-title' and normalize-space(.)='Garlic rice']]"
        click(element(card + "//*[@data-testid='recipe-card-add-missing']"))
    }

    private void verifyShoppingConfirmation(String message) {
        TestObject notice = element("//*[@data-testid='recipe-shopping-list-message' and contains(normalize-space(.), '${message}')]")
        assert WebUI.waitForElementVisible(notice, 5)
    }

    @Then('Recipe Discovery reports one ingredient added')
    void verifyOneIngredientAdded() {
        verifyShoppingConfirmation('Shopping list updated: 1 ingredient added.')
    }

    @Then('Recipe Discovery reports zero new ingredients and one updated entry')
    void verifyNoNewIngredients() {
        verifyShoppingConfirmation('Shopping list updated: 0 ingredients added, 1 already on the list updated.')
    }

    @Then('the shopping list contains only one garlic entry with the combined quantity')
    void verifyCombinedShoppingQuantity() {
        click(testId('desktop-navigation-shopping-list'))
        assert WebUI.waitForElementVisible(testId('shopping-list-item'), 10)
        assert WebUI.findWebElements(testId('shopping-list-item'), 5).size() == 1
        WebUI.verifyElementText(testId('shopping-list-item-name'), 'garlic')
        WebUI.verifyElementText(testId('shopping-list-item-quantity'), '2 cloves')
    }


    @After
    void closeBrowser() {
        if (browserOpened) {
            WebUI.closeBrowser()
        }
    }
}
