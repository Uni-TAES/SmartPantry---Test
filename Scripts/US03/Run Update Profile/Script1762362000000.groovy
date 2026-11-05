import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW

// Keep this runner isolated from the onboarding and switcher step definitions.
CucumberKW.GLUE = ['profileUpdate']
CucumberKW.runFeatureFile('Include/features/UpdateProfile.feature')
