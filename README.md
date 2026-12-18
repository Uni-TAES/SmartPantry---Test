# SmartPantry — Test

## Base URL Configuration

The application base URL must be accessible through the following global variable.

### 1. Import the GlobalVariable class

Add the following import at the top of your Groovy test file:

```groovy
import internal.GlobalVariable
```

### 2. Retrieve the application URL

Use the following to access the application URL:

```groovy
GlobalVariable.G_APP_URL
```

### 3. Configure the Global Variable

`G_APP_URL` is already set in the `default` and `SmartPantry` execution profiles (`https://localhost:5173`). Change it only if the app runs on another address.

To create it in another Katalon Execution Profile, use:

| Property | Value |
|---|---|
| Name | `G_APP_URL` |
| Value | Your SmartPantry application URL |

For example:

```text
https://localhost:5173
```

For more information, see the [Katalon documentation on Global Variables and Execution Profiles](https://docs.katalon.com/katalon-studio/data-driven-testing/global-variables-and-execution-profile).

## Running the tests

The tests are Cucumber features in `Include/features`, grouped by functionality, with their step definitions in `Include/scripts/groovy`. Some features cover more than one user story.

Before running:

1. Start the [SmartPantry application](https://github.com/Uni-TAES/SmartPantry) with `yarn dev`, following its README for dependencies and environment variables.
2. Open `TAES-Projeto-Testes.prj` in Katalon Studio.
3. Select an execution profile and set `G_APP_URL` as described above. Use the exact URL printed by Vite, including HTTPS and the actual port.
4. Select the browser to use for execution. Keep the application running throughout the tests.

Some features replace API responses in the browser so that they do not consume API quota. The app still needs a nonempty key for the relevant service to enable those flows; a dummy key is sufficient only for scenarios that mock that service. Scenarios that use a real provider require a valid key and internet access. See the comments and setup in the relevant feature/step definitions.

### Test suites

The suites are stored in `Test Suites` and use the test cases under `Test Cases/Areas`.

Run a suite from **Test Suites** in Katalon Studio: open it, choose a browser and execution profile, then click **Run**.

| Test suite | Test case | Features |
| --- | --- | --- |
| `TestesMain` | `RunAllFeatures` | Every feature in `Include/features` |
| `Smoke` | `Areas/Smoke` | Onboarding, PantryItemsDisplay, ShoppingList, SousChef, MealCompletion |
| `Pantry` | `Areas/Pantry` | PantryItemsDisplay, EditProduct, RemovePantryProduct, CreateCategory, ExpirationDates, ExpirationAlerts, BarcodeFallback |
| `ShoppingList` | `Areas/ShoppingList` | ShoppingList, EditShoppingItem, RemoveShoppingListItem, MarkPurchasedItems, TransferPurchasedItems |
| `ProfilesAndSettings` | `Areas/ProfilesAndSettings` | Onboarding, ProfileManagement, UpdateProfile, ProfileDeletion, ProfileSwitcher, Settings, Navigation |
| `RecipesAndSousChef` | `Areas/RecipesAndSousChef` | RecipeSearch, RecipeDiscovery, ExpiringRecipes, RecipeMissingIngredients, AddMissingIngredients, OfflineRecipes, SousChef, SousChefIngredientsAndProfile, SousChefRegenerateAndSave, SousChefRetryAndServings, UiPolish |
| `CookMode` | `Areas/CookMode` | CookMode, MealCompletion |
| `DataAndOffline` | `Areas/DataAndOffline` | ImportValidation, ImportOverwrite, ImportMerge, MobileDataPortability, MobileFirstDesign, OfflineFirst |
| `Pwa` | `Areas/Pwa` | Pwa (needs the production build running, see below) |

Test case paths in the table are relative to **Test Cases**. Feature names omit the `.feature` extension.

Use `Smoke` for a quick check after a change, an area suite when you touch that part of the app, and `TestesMain` before merging. `TestesMain` runs the whole feature folder, so new features are included automatically. Area suites list their features explicitly and use `CONTINUE_ON_FAILURE`, allowing the next feature to run after a failure; check the final results rather than assuming that reaching the end means everything passed.

The `Pwa` suite is different: the service worker only runs in the production build, so it uses `G_PREVIEW_URL` (`http://localhost:4173`, already set in both profiles). In the app run `yarn build && yarn preview` and keep it open, then run the suite. Because `TestesMain` runs every feature, a full run also needs `yarn preview` running next to the dev server. Katalon cannot put the browser offline, so the offline reload itself is checked manually in DevTools.

### Running a single feature

Open a `.feature` file in `Include/features` and run it from Katalon Studio, or call it from the **Script** tab of a test case:

```groovy
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW

CucumberKW.runFeatureFile("Include/features/PantryItemsDisplay.feature")
```

### Checking results

Review the execution's **Log Viewer** and **Reports** for failed scenarios, the failing step and its error message. If a failure depends on the application version, record the application commit/branch, the feature or suite, the selected browser and execution profile when reporting it. Do not include real API keys in logs or screenshots.

### Adding a new feature

1. Create `Include/features/<Name>.feature` and its step definitions in `Include/scripts/groovy/<package>/`.
2. Reuse existing step definitions where possible. Do not add a definition with the same or an overlapping expression, because ambiguous matches break the run.
3. Open the matching test case under **Test Cases → Areas**, switch to its **Script** tab and add the feature name to its list. Add it to one area suite; include it in `Smoke` only if it belongs in the quick checks.
4. Run the new feature and its area suite. `RunAllFeatures` needs no manual update because it discovers the whole folder.

The executable Groovy scripts associated with test cases are stored under `Scripts/Areas/`; edit their feature lists through the test case in Katalon Studio. Keep the `.feature` filename and the name in the list consistent.
