import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.model.FailureHandling as FailureHandling

CucumberKW.runFeatureFolder('Include/features', [('failedTestFilePath') : 'failed-all-features.txt'], FailureHandling.STOP_ON_FAILURE)

