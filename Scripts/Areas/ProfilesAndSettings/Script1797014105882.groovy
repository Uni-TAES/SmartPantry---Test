import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.model.FailureHandling

['Onboarding', 'ProfileManagement', 'UpdateProfile', 'ProfileDeletion', 'ProfileSwitcher', 'Settings', 'Navigation'].each { feature ->
    CucumberKW.runFeatureFile("Include/features/${feature}.feature", FailureHandling.CONTINUE_ON_FAILURE)
}