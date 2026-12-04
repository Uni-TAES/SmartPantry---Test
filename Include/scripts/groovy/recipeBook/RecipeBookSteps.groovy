package recipeBook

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

import org.openqa.selenium.Keys

import selectors.Selectors

class RecipeBookSteps {
    private final String baseUrl = GlobalVariable.G_APP_URL
    private boolean browserOpened = false
    private final String profileId = 'rb-household'
    private final String recipeOneId = 'rb-pasta-primavera'
    private final String recipeTwoId = 'rb-roasted-vegetables'
    private final String recipeThreeId = 'rb-berry-oatmeal'

    private Map recipe(String id, String title, int preparationCount = 0) {
        [
            id: id, title: title,
            image: 'https://example.com/recipe.jpg',
            summary: 'A test recipe for the Recipe Book.',
            sourceUrl: 'https://example.com/recipe',
            readyInMinutes: 25, servings: 4,
            ingredients: [[id: 1001, name: 'tomato', amount: 2, unit: 'pieces']],
            preparationCount: preparationCount
        ]
    }

    private Map profileState() {
        [
            profiles: [[
                id: profileId, name: 'Recipe Book Household',
                servingCount: 4, dietaryLifestyle: 'None',
                allergies: [], noAllergies: true,
                excludedIngredients: [], noExcludedIngredients: true,
                isDefault: true,
                createdAt: '2026-01-01T10:00:00.000Z',
                updatedAt: '2026-01-01T10:00:00.000Z'
            ]],
            activeProfileId: profileId
        ]
    }

    private Map bookState(boolean empty = false) {
        [
            recipes: empty ? [] : [
                recipe(recipeOneId, 'Pasta Primavera'),
                recipe(recipeTwoId, 'Roasted Vegetables'),
                recipe(recipeThreeId, 'Berry Oatmeal')
            ],
            collections: empty ? [] : [
                [id: 'rb-weeknight', name: 'Weeknight Meals', recipeIds: [recipeTwoId]],
                [id: 'rb-meal-prep', name: 'Meal Prep', recipeIds: [recipeThreeId]]
            ]
        ]
    }

    private TestObject xpath(String expression) {
        TestObject object = new TestObject('Recipe Book: ' + expression)
        object.setSelectorMethod(SelectorMethod.XPATH)
        object.setSelectorValue(SelectorMethod.XPATH, expression)
        object
    }

    private TestObject byId(String id) { Selectors.byTestId(id) }

    private void visible(TestObject object) {
        assert WebUI.waitForElementVisible(object, 10) :
            'Expected element to be visible: ' + object.getObjectId()
    }

    private void seed(boolean empty) {
        WebUI.executeJavaScript(
            '''
            localStorage.setItem('profiles', arguments[0]);
            localStorage.setItem('recipeBook', arguments[1]);
            ''',
            [JsonOutput.toJson(profileState()), JsonOutput.toJson(bookState(empty))]
        )
    }

    private void start(boolean empty) {
        WebUI.openBrowser('')
        browserOpened = true
        WebUI.setViewPortSize(1280, 900)
        WebUI.navigateToUrl(baseUrl)
        WebUI.executeJavaScript('localStorage.clear();', [])
        seed(empty)
        WebUI.navigateToUrl(baseUrl + '/recipes/book')
        visible(xpath("//main//h1[normalize-space(.)='My Recipe Book']"))
    }

    private TestObject recipeCard(String title) {
        xpath("//*[@data-testid='saved-recipe-card'][.//*[normalize-space(.)='" + title + "']]")
    }

    private String recipeIdFor(String title) {
        title == 'Pasta Primavera' ? recipeOneId :
            title == 'Roasted Vegetables' ? recipeTwoId : recipeThreeId
    }

    private String collectionIdFor(String name) {
        WebUI.executeJavaScript(
            "return JSON.parse(localStorage.getItem('recipeBook')).collections.find(c => c.name === arguments[0])?.id || '';",
            [name]
        )
    }

    private TestObject collectionFilter(String name) {
        byId('filter-collection-' + collectionIdFor(name))
    }

    private void clickCollection(String name) {
        TestObject filter = collectionFilter(name)
        visible(filter)
        WebUI.click(filter)
    }

    @Given('the recipe book is empty')
    void emptyRecipeBook() { start(true) }

    @Given('the recipe book has saved recipes')
    void populatedRecipeBook() { start(false) }

    @When('I open the recipe book')
    void openRecipeBook() {
        if (!browserOpened) start(false)
        WebUI.navigateToUrl(baseUrl + '/recipes/book')
        visible(xpath("//main//h1[normalize-space(.)='My Recipe Book']"))
    }

    @Then('the empty recipe book state should be displayed')
    void verifyEmpty() {
        visible(byId('recipe-book-empty'))
        WebUI.verifyElementPresent(byId('recipe-book-empty'), 5)
    }

    @When('I open recipe discovery from the empty recipe book')
    void openDiscoveryFromEmpty() {
        TestObject link = xpath("//a[@href='/recipes']")
        visible(link)
        WebUI.click(link)
    }

    @Then('recipe discovery should be displayed')
    void verifyDiscovery() {
        TestObject heading = xpath(
            "//h1[normalize-space(.)='Recipe discovery']"
        )
    
        visible(heading)
        WebUI.verifyMatch(
            WebUI.getUrl(),
            '.*/recipes/?$',
            true
        )
    }

    @When('I create a collection named {string}')
    void createCollection(String name) {
        WebUI.click(byId('create-collection'))
        visible(byId('create-collection-dialog'))
        WebUI.setText(byId('collection-name-input'), name)
        WebUI.click(xpath("//*[@data-testid='create-collection-dialog']//button[@type='submit']"))
    }

    @Then('the collection {string} should be available')
    void verifyCollectionAvailable(String name) {
        visible(collectionFilter(name))
        WebUI.verifyElementPresent(collectionFilter(name), 5)
    }

    @Then('the collection {string} should be selected')
    void verifyCollectionSelected(String name) {
        visible(xpath("//main//h2[normalize-space(.)='" + name + "']"))
    }

    @When('I filter all recipes')
    void filterAll() { WebUI.click(byId('filter-all-recipes')) }

    @Then('all saved recipes should be displayed')
    void verifyAllRecipes() {
        visible(recipeCard('Pasta Primavera'))
        visible(recipeCard('Roasted Vegetables'))
        visible(recipeCard('Berry Oatmeal'))
    }

    @When('I filter uncategorized recipes')
    void filterUncategorized() { WebUI.click(byId('filter-uncategorized')) }

    @Then('only uncategorized recipes should be displayed')
    void verifyUncategorized() {
        visible(recipeCard('Pasta Primavera'))
        WebUI.verifyElementNotPresent(recipeCard('Roasted Vegetables'), 2)
        WebUI.verifyElementNotPresent(recipeCard('Berry Oatmeal'), 2)
    }

    @Then('the recipe book should show the duplicate collection error')
    void verifyDuplicateError() {
        visible(byId('recipe-book-feedback'))
        WebUI.verifyElementText(byId('recipe-book-feedback'),
            'A collection with this name already exists.')
    }

    @Then('only one collection named {string} should exist')
    void verifyOneCollection(String name) {
        Map state = new JsonSlurper().parseText(
            WebUI.executeJavaScript("return localStorage.getItem('recipeBook');", [])
        )
        assert state.collections.count { it.name.equalsIgnoreCase(name) } == 1
    }

    private void openSelector(String title) {
        visible(recipeCard(title))
        WebUI.click(byId('organize-recipe-' + recipeIdFor(title)))
        visible(byId('collection-selector-dialog'))
    }

    @When('I add {string} to the collection {string}')
    void addRecipeToCollection(String title, String collectionName) {
        openSelector(title)
        WebUI.click(byId('select-collection-' + collectionIdFor(collectionName)))
    }

    @Then('{string} should appear in the collection {string}')
    void verifyRecipeInCollection(String title, String collectionName) {
        clickCollection(collectionName)
        visible(recipeCard(title))
    }

    @Then('the recipe should no longer be uncategorized')
    void verifyCategorized() {
        WebUI.click(byId('filter-uncategorized'))
        WebUI.verifyElementNotPresent(recipeCard('Pasta Primavera'), 2)
    }

    @When('I filter the collection {string}')
    void filterCollection(String name) { clickCollection(name) }

    @Then('{string} should appear in the selected collection')
    void verifySelectedCollectionRecipe(String title) { visible(recipeCard(title)) }

    @When('I mark {string} as prepared')
    void markPrepared(String title) {
        WebUI.click(byId('mark-prepared-' + recipeIdFor(title)))
    }

    @Then('{string} should show {int} preparation')
    void verifyPreparationCountSingular(String title, int count) {
        verifyPreparationCount(title, count)
    }

    @Then('{string} should show {int} preparations')
    void verifyPreparationCountPlural(String title, int count) {
        verifyPreparationCount(title, count)
    }

    private void verifyPreparationCount(String title, int count) {
        visible(xpath("//*[@data-testid='saved-recipe-card'][.//*[normalize-space(.)='" +
            title + "']]//*[contains(normalize-space(.), 'Prepared " + count + " times')]"))
    }

    @When('I reload the recipe book')
    void reloadBook() {
        WebUI.refresh()
        visible(xpath("//main//h1[normalize-space(.)='My Recipe Book']"))
    }

    @When('I remove {string} from the recipe book')
    void removeRecipe(String title) {
        WebUI.click(byId('remove-recipe-' + recipeIdFor(title)))
    }

    @Then('{string} should not be displayed')
    void verifyRecipeNotDisplayed(String title) {
        WebUI.verifyElementNotPresent(recipeCard(title), 3)
    }

    @Then('the remaining saved recipes should be displayed')
    void verifyRemainingRecipes() {
        visible(recipeCard('Roasted Vegetables'))
        visible(recipeCard('Berry Oatmeal'))
    }

    @When('I delete the collection {string}')
    void deleteCollection(String name) {
        WebUI.click(byId('delete-collection-' + collectionIdFor(name)))
    }

    @Then('the collection {string} should not be available')
    void verifyCollectionDeleted(String name) {
        WebUI.verifyElementNotPresent(collectionFilter(name), 3)
    }

    @Then('{string} should still be saved')
    void verifyRecipeStillSaved(String title) {
        WebUI.click(byId('filter-all-recipes'))
        visible(recipeCard(title))
    }

    @When('I open the collection selector for {string}')
    void openSelectorForRecipe(String title) { openSelector(title) }

    @When('I create a collection named {string} from the selector')
    void createCollectionFromSelector(String name) {
        TestObject nameInput = byTestId('collection-name-input')

        WebUI.waitForElementVisible(
            nameInput,
            10
        )

        WebUI.setText(nameInput, name)
        WebUI.sendKeys(nameInput, Keys.ENTER)

        WebUI.waitForElementNotPresent(
            byTestId('create-collection-dialog'),
            10
        )
    }

    @After('@US28')
    void closeBrowser() {
        if (browserOpened) {
            WebUI.closeBrowser()
            browserOpened = false
        }
    }
}
