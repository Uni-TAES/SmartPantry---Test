import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW

// Existing features include untagged hooks; load only the US30 step package.
CucumberKW.GLUE = ['expiration']
CucumberKW.runFeatureFile('Include/features/ExpirationDates.feature')
