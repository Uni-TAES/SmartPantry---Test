import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.model.FailureHandling

['ShoppingList', 'EditShoppingItem', 'RemoveShoppingListItem', 'MarkPurchasedItems', 'TransferPurchasedItems'].each { feature ->
    CucumberKW.runFeatureFile("Include/features/${feature}.feature", FailureHandling.CONTINUE_ON_FAILURE)
}