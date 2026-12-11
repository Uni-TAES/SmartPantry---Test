import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.model.FailureHandling

['RecipeSearch', 'RecipeDiscovery', 'ExpiringRecipes', 'RecipeMissingIngredients', 'AddMissingIngredients', 'OfflineRecipes', 'SousChef', 'SousChefIngredientsAndProfile', 'SousChefRegenerateAndSave', 'SousChefRetryAndServings', 'UiPolish'].each { feature ->
    CucumberKW.runFeatureFile("Include/features/${feature}.feature", FailureHandling.CONTINUE_ON_FAILURE)
}