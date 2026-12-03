package recipes

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput

/**
 * Replaces the browser's fetch for api.spoonacular.com with fixed responses.
 * The recipe tests then use no API quota and always get the same recipes.
 *
 * Must be installed before the recipe page is opened, because the app keeps
 * a reference to fetch when the page is created. Reloading the page removes it.
 */
class RecipeApiStub {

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
    static final List SEARCH_RESULTS = [
        recipe(101, 'Baked Custard', '<b>Creamy</b> baked custard.', [EGGS, MILK], [BROWN_SUGAR, VANILLA]),
        recipe(102, 'Egg Fried Rice', 'A quick <i>fried rice</i>.', [EGGS, RICE], [SOY_SAUCE]),
        recipe(103, 'Rice Pudding', 'Sweet rice pudding.', [RICE, MILK], [])
    ]

    // GET /recipes/{id}/information. Spoonacular adds lines it could not
    // recognise with id -1; the app must leave them out.
    static final Map INFORMATION = SEARCH_RESULTS.collectEntries { Map result ->
        Map info = result.findAll { key, value -> !(key in ['usedIngredients', 'missedIngredients', 'unusedIngredients']) }
        info.extendedIngredients = (result.usedIngredients + result.missedIngredients).sort { it.name } +
            [[id: -1, name: 'other things needed', amount: 4, unit: 'servings', image: null]]
        [(result.id.toString()): info]
    }

    /**
     * @param mode ok | empty (no recipes) | error (503) | limit (402, daily limit reached)
     * @param delayMs how long each answer takes
     */
    static void install(String mode, int delayMs) {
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

    static void setMode(String mode, int delayMs) {
        WebUI.executeJavaScript(
            "if (window.__recipeApi) { window.__recipeApi.mode = ${JsonOutput.toJson(mode)}; window.__recipeApi.delay = ${delayMs}; }".toString(),
            []
        )
    }

    static String lastIncludeIngredients() {
        return WebUI.executeJavaScript('return window.__recipeApi ? window.__recipeApi.lastIncludeIngredients : null', [])
    }
}
