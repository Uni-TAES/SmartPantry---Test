import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW

// Isolate these steps from the common onboarding and profile step definitions.
CucumberKW.GLUE = ['navigation']
CucumberKW.runFeatureFile('Include/features/Navigation.feature')
