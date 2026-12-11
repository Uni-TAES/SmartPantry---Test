import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.model.FailureHandling

['PantryItemsDisplay', 'EditProduct', 'RemovePantryProduct', 'CreateCategory', 'ExpirationDates', 'ExpirationAlerts', 'BarcodeFallback'].each { feature ->
    CucumberKW.runFeatureFile("Include/features/${feature}.feature", FailureHandling.CONTINUE_ON_FAILURE)
}