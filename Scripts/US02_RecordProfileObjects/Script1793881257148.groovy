import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject
import com.kms.katalon.core.checkpoint.Checkpoint as Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testcase.TestCase as TestCase
import com.kms.katalon.core.testdata.TestData as TestData
import com.kms.katalon.core.testng.keyword.TestNGBuiltinKeywords as TestNGKW
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows
import internal.GlobalVariable as GlobalVariable
import org.openqa.selenium.Keys as Keys

WebUI.openBrowser('')

WebUI.navigateToUrl('http://localhost:5173/')

WebUI.setText(findTestObject('Page_Smart Pantry/input_e.g. Peanuts'), 'Bruh')

WebUI.click(findTestObject('Page_Smart Pantry/form_Typical Serving CountHow many people do you'))

WebUI.click(findTestObject('Page_Smart Pantry/button_Add Allergy'))

WebUI.click(findTestObject('Page_Smart Pantry/button_Complete Household Setup'))

WebUI.click(findTestObject('Page_Smart Pantry/a_Profile'))

WebUI.click(findTestObject('Page_Smart Pantry/a_Manage profiles'))

WebUI.click(findTestObject('Page_Smart Pantry/Profiles/Page_Smart Pantry/h1_Household profiles'))

WebUI.click(findTestObject('Page_Smart Pantry/Profiles/Page_Smart Pantry/a_New profile'))

WebUI.click(findTestObject('Page_Smart Pantry/button_Complete Household Setup'))

WebUI.click(findTestObject('Page_Smart Pantry/Profiles/Page_Smart Pantry/p_alert'))

WebUI.setText(findTestObject('Page_Smart Pantry/Profiles/Page_Smart Pantry/input_Profile name'), 'Kids')

WebUI.selectOptionByValue(findTestObject('Page_Smart Pantry/Profiles/Page_Smart Pantry/select_Serving count'), 
    '2', false)

WebUI.selectOptionByValue(findTestObject('Page_Smart Pantry/Profiles/Page_Smart Pantry/select_Dietary lifestyle'), 
    'Vegetarian', false)

WebUI.setText(findTestObject('Page_Smart Pantry/Profiles/Page_Smart Pantry/input_Allergies'), 'Peanuts')

WebUI.setText(findTestObject('Page_Smart Pantry/Profiles/Page_Smart Pantry/input_Excluded ingredients'), 
    'Mushrooms')

WebUI.click(findTestObject('Page_Smart Pantry/Profiles/Page_Smart Pantry/input_Set as active profile'))

WebUI.click(findTestObject('Page_Smart Pantry/button_Complete Household Setup'))

