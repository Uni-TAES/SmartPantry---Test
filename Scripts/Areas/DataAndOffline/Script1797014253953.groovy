import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.model.FailureHandling

['ImportValidation', 'ImportOverwrite', 'ImportMerge', 'MobileDataPortability', 'MobileFirstDesign', 'OfflineFirst'].each { feature ->
    CucumberKW.runFeatureFile("Include/features/${feature}.feature", FailureHandling.CONTINUE_ON_FAILURE)
}