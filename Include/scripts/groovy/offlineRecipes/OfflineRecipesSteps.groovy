
package offlineRecipes

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.checkpoint.Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testcase.TestCase
import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.driver.DriverFactory
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows

import groovy.json.JsonOutput

import internal.GlobalVariable

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import selectors.Selectors

import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject

class OfflineRecipesSteps {

	private static final String BASE_URL = 'https://localhost:5173/'
	private static final String RECIPE_ID = '900091'
	private static final String RECIPE_TITLE = 'Offline Test Rice'
	private static final String COLLECTION_NAME = 'Offline favourites'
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

	private String recipeSearchResponse() {
		return JsonOutput.toJson([
			results: [[
				id: RECIPE_ID.toInteger(),
				title: RECIPE_TITLE,
				image: 'https://example.com/offline-test-rice.jpg',
				summary: 'A deterministic recipe used by the offline browser tests.',
				readyInMinutes: 10,
				servings: 2,
				usedIngredients: [
					[id: 1001, name: 'rice', amount: 200, unit: 'g']
				],
				missedIngredients: [],
				unusedIngredients: []
			]],
			offset: 0,
			number: 12,
			totalResults: 1
		])
	}

	private String recipeInformationResponse() {
		return JsonOutput.toJson([
			id: RECIPE_ID.toInteger(),
			title: RECIPE_TITLE,
			image: 'https://example.com/offline-test-rice.jpg',
			summary: 'A deterministic recipe used by the offline browser tests.',
			readyInMinutes: 10,
			servings: 2,
			extendedIngredients: [
				[id: 1001, name: 'rice', amount: 200, unit: 'g']
			],
			analyzedInstructions: [[
				steps: [
					[
						number: 1,
						step: 'Rinse the rice thoroughly.',
						ingredients: [[id: 1001, name: 'rice']],
						length: [number: 3, unit: 'seconds']
					],
					[
						number: 2,
						step: 'Cook the rice until tender.',
						ingredients: [],
						length: null
					]
				]
			]]
		])
	}

	/**
	 * Install the Spoonacular stub before the application bundle executes.
	 *
	 * The request counter persists in localStorage across page reloads.
	 * Requests fail when __offlineTestMode is set to offline.
	 */
	private void installSpoonacularStub() {
		String searchBody = JsonOutput.toJson(recipeSearchResponse())
		String informationBody = JsonOutput.toJson(recipeInformationResponse())

		String source = """
            (() => {
                const originalFetch = window.fetch.bind(window);

                window.fetch = async (input, init) => {
                    const url = input instanceof Request
                        ? input.url
                        : String(input);

                    if (!url.startsWith('https://api.spoonacular.com/')) {
                        return originalFetch(input, init);
                    }

                    const count = Number(
                        localStorage.getItem('__offlineTestSpoonacularRequests') || '0'
                    ) + 1;

                    localStorage.setItem(
                        '__offlineTestSpoonacularRequests',
                        String(count)
                    );

                    if (localStorage.getItem('__offlineTestMode') === 'offline') {
                        throw new TypeError('Network unavailable');
                    }

                    if (url.includes('/recipes/complexSearch')) {
                        return new Response(${searchBody}, {
                            status: 200,
                            headers: {
                                'Content-Type': 'application/json'
                            }
                        });
                    }

                    if (url.includes('/recipes/${RECIPE_ID}/information')) {
                        return new Response(${informationBody}, {
                            status: 200,
                            headers: {
                                'Content-Type': 'application/json'
                            }
                        });
                    }

                    return new Response(
                        JSON.stringify({
                            message: 'Unexpected Spoonacular request'
                        }),
                        {
                            status: 404,
                            headers: {
                                'Content-Type': 'application/json'
                            }
                        }
                    );
                };
            })();
        """

		def driver = DriverFactory.getWebDriver()

		driver.executeCdpCommand(
			'Page.addScriptToEvaluateOnNewDocument',
			[source: source]
		)
	}

	/**
	 * Simulate the browser going offline without disabling Chrome's
	 * actual network connection.
	 */
	private void setApplicationOffline(boolean offline) {
		WebUI.executeJavaScript("""
            localStorage.setItem(
                '__offlineTestMode',
                '${offline ? 'offline' : 'online'}'
            );

            Object.defineProperty(navigator, 'onLine', {
                configurable: true,
                get: () => ${!offline}
            });

            window.dispatchEvent(
                new Event('${offline ? 'offline' : 'online'}')
            );
        """, [])
	}

	private void seedPantry() {
		Map pantry = [
			products: [[
				id: 'offline-test-rice',
				name: 'rice',
				storage: 'Pantry',
				quantity: '1',
				measurementUnit: 'kg',
				expirationDate: null
			]],
			categories: [
				[id: 'storage-fridge', name: 'Fridge'],
				[id: 'storage-freezer', name: 'Freezer'],
				[id: 'storage-pantry', name: 'Pantry']
			]
		]

		WebUI.executeJavaScript('''
            localStorage.setItem('pantry', arguments[0]);
            localStorage.removeItem('recipeBook');
            localStorage.removeItem('offlineRecipes');
            localStorage.setItem('__offlineTestMode', 'online');
            localStorage.setItem('__offlineTestSpoonacularRequests', '0');
        ''', [JsonOutput.toJson(pantry)])
	}

	private void prepareOnlineFixture() {
		installSpoonacularStub()
		seedPantry()

		WebUI.refresh()
		WebUI.waitForPageLoad(TIMEOUT)

		setApplicationOffline(false)

		openRoute('/recipes')
		visible('recipe-search')
	}

	private void prepareOfflineApplication() {
		installSpoonacularStub()
		seedPantry()

		WebUI.navigateToUrl(BASE_URL)
		WebUI.waitForPageLoad(TIMEOUT)

		setApplicationOffline(true)
	}

	private void openRoute(String path) {
		WebUI.executeJavaScript("""
            window.history.pushState({}, '', '${path}');
            window.dispatchEvent(new PopStateEvent('popstate'));
        """, [])
	}

	private int spoonacularRequestCount() {
		return (WebUI.executeJavaScript("""
            return Number(
                localStorage.getItem('__offlineTestSpoonacularRequests') || '0'
            );
        """, []) as Number).intValue()
	}

	private Map readLocalStorageObject(String key) {
		return WebUI.executeJavaScript("""
            return JSON.parse(localStorage.getItem('${key}') || '{}');
        """, []) as Map
	}

	private String collectionId() {
		Map recipeBook = readLocalStorageObject('recipeBook')
		List collections = (recipeBook.collections ?: []) as List

		def collection = collections.find {
			it.name == COLLECTION_NAME
		}

		assert collection != null:
			"Expected collection '${COLLECTION_NAME}' to exist in localStorage"

		return collection.id.toString()
	}

	private void saveFixtureRecipe() {
		click('recipe-search')
		visible('recipe-card')

		WebUI.verifyElementText(
			byId('recipe-card-title'),
			RECIPE_TITLE
		)

		click('recipe-card-save')
		visible('collection-selector-dialog')
		click('save-without-collection')

		assert WebUI.waitForElementNotPresent(
			byId('collection-selector-dialog'),
			TIMEOUT
		)

		waitForOfflineRecipe()
	}

	private void waitForOfflineRecipe() {
		long deadline = System.currentTimeMillis() + (TIMEOUT * 1000)
		boolean saved = false

		while (System.currentTimeMillis() < deadline) {
			saved = WebUI.executeJavaScript("""
                const state = JSON.parse(
                    localStorage.getItem('offlineRecipes') || '{}'
                );

                return Boolean(state.compressedRecipes);
            """, []) as Boolean

			if (saved) {
				return
			}

			WebUI.delay(1)
		}

		assert saved:
			'Expected the complete recipe to be persisted in the offline recipe store'
	}

	private void openRecipeBook() {
		openRoute('/recipes/book')
		visible('create-collection')
	}

	@Given('the Spoonacular recipe fixture is available')
	void spoonacularFixtureAvailable() {
		prepareOnlineFixture()
	}

	@When('I save the fixture recipe for offline use')
	void saveFixtureRecipeForOfflineUse() {
		saveFixtureRecipe()
	}

	@Then('the full recipe should be stored offline')
	void fullRecipeStoredOffline() {
		Map offlineStore = readLocalStorageObject('offlineRecipes')

		assert offlineStore.compressedRecipes:
			'Expected compressed offline recipe data to be persisted'

		assert spoonacularRequestCount() >= 2:
			'Expected the recipe search and full recipe information requests'
	}

	@Then('the recipe should be saved in the recipe book')
	void recipeSavedInRecipeBook() {
		Map recipeBook = readLocalStorageObject('recipeBook')
		List recipes = (recipeBook.recipes ?: []) as List

		assert recipes.any {
			it.id.toString() == RECIPE_ID
		}:
			"Expected recipe ${RECIPE_ID} to be saved in the recipe book"
	}

	@When('I create a recipe collection named {string}')
	void createRecipeCollection(String name) {
		openRecipeBook()
		click('create-collection')
		visible('create-collection-dialog')

		WebUI.setText(
			byId('collection-name-input'),
			name
		)

		WebUI.executeJavaScript("""
            const dialog = document.querySelector(
                '[data-testid="create-collection-dialog"]'
            );

            const submit = dialog?.querySelector('button[type="submit"]');
            submit?.click();
        """, [])

		visible('recipe-book-feedback')
		assert collectionId() != null
	}

	@When('I add the saved recipe to that collection')
	void addSavedRecipeToCollection() {
		String id = collectionId()

		click('filter-all-recipes')
		click("organize-recipe-${RECIPE_ID}")
		visible('collection-selector-dialog')
		click("select-collection-${id}")

		assert WebUI.waitForElementNotPresent(
			byId('collection-selector-dialog'),
			TIMEOUT
		)

		Map recipeBook = readLocalStorageObject('recipeBook')

		def collection = (recipeBook.collections as List).find {
			it.id == id
		}

		assert collection.recipeIds.any {
			it.toString() == RECIPE_ID
		}:
			'Expected the saved recipe to be associated with the collection'
	}

	@When('I mark the saved recipe as prepared')
	void markSavedRecipeAsPrepared() {
		click("mark-prepared-${RECIPE_ID}")

		Map recipeBook = readLocalStorageObject('recipeBook')

		def recipe = (recipeBook.recipes as List).find {
			it.id.toString() == RECIPE_ID
		}

		assert recipe.preparationCount == 1:
			'Expected the recipe preparation count to increase to one'
	}

	@When('I enable offline mode and reload the application')
	void enableOfflineModeAndReload() {
		WebUI.navigateToUrl(BASE_URL)
		WebUI.waitForPageLoad(TIMEOUT)

		setApplicationOffline(true)

		openRoute('/recipes/book')
		visible('create-collection')
	}

	@Then('the recipe book should still contain the saved recipe')
	void recipeBookContainsSavedRecipe() {
		visible('saved-recipe-card')

		assert WebUI.getText(
			byId('saved-recipe-card')
		).contains(RECIPE_TITLE):
			'Expected the saved recipe card to remain visible while offline'
	}

	@Then('the collection should still contain the saved recipe')
	void collectionContainsSavedRecipe() {
		String id = collectionId()

		click("filter-collection-${id}")
		visible('saved-recipe-card')

		assert WebUI.getText(
			byId('saved-recipe-card')
		).contains(RECIPE_TITLE):
			'Expected the recipe to remain in its collection while offline'
	}

	@Then('the preparation count should be preserved')
	void preparationCountPreserved() {
		Map recipeBook = readLocalStorageObject('recipeBook')

		def recipe = (recipeBook.recipes as List).find {
			it.id.toString() == RECIPE_ID
		}

		assert recipe != null

		assert recipe.preparationCount == 1:
			'Expected the preparation count to persist after the offline reload'
	}

	@When('I open the saved recipe details')
	void openSavedRecipeDetails() {
		openRoute("/recipes/${RECIPE_ID}")
		visible('recipe-details')
	}

	@Then('the complete recipe details should load offline')
	void completeRecipeDetailsLoadOffline() {
		visible('recipe-details')

		WebUI.verifyElementText(
			byId('recipe-details-title'),
			RECIPE_TITLE
		)

		assert WebUI.getText(
			byId('recipe-details-ingredient')
		).contains('rice'):
			'Expected the full ingredient list to be available offline'

		assert WebUI.getAttribute(
			byId('recipe-details-start-cooking'),
			'disabled'
		) == null:
			'Expected cooking to be available when the cached recipe has steps'
	}

	@When('I start cooking the saved recipe')
	void startCookingSavedRecipe() {
		click('recipe-details-start-cooking')
		visible('cook-mode')
	}

	@Then('Cook Mode should display the first cooking step')
	void cookModeDisplaysFirstStep() {
		WebUI.verifyElementText(
			byId('cook-mode-step-counter'),
			'Step 1 of 2'
		)

		WebUI.verifyElementText(
			byId('cook-mode-instruction'),
			'Rinse the rice thoroughly.'
		)
	}

	@Then('no Spoonacular requests should be made while using the cached recipe')
	void noSpoonacularRequestsForCachedRecipe() {
		assert spoonacularRequestCount() == 2:
			"Expected no additional Spoonacular requests after caching; actual count: ${spoonacularRequestCount()}"
	}

	@Given('the application is offline')
	void applicationIsOffline() {
		prepareOfflineApplication()
	}

	@When('I open an uncached AI recipe')
	void openUncachedAiRecipe() {
		openRoute('/recipes/ai:generated-offline-test')
		visible('recipe-details-error')
	}

	@When('I open an uncached Spoonacular recipe')
	void openUncachedSpoonacularRecipe() {
		openRoute('/recipes/900092')
		visible('recipe-details-error')
	}

	@Then('Recipe unavailable message should be displayed')
	void recipeUnavailableMessage() {
		visible('recipe-details-error')

		assert WebUI.getText(
			byId('recipe-details-error')
		).contains('Recipe unavailable')
	}

	@Then('no Spoonacular requests should be made')
	void noSpoonacularRequestsShouldBeMade() {
		assert spoonacularRequestCount() == 0:
			"Expected no Spoonacular requests for an AI recipe ID; actual count: ${spoonacularRequestCount()}"
	}

	@Then('a Spoonacular request should have been attempted')
	void spoonacularRequestShouldHaveBeenAttempted() {
		assert spoonacularRequestCount() > 0:
			'Expected an uncached Spoonacular recipe to attempt an online provider request'
	}
}
