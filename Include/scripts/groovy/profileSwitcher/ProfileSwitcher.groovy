package profileSwitcher
import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.checkpoint.Checkpoint
import com.kms.katalon.core.checkpoint.CheckpointFactory
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testcase.TestCase
import com.kms.katalon.core.testcase.TestCaseFactory
import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.testdata.TestDataFactory
import com.kms.katalon.core.testobject.ObjectRepository
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import internal.GlobalVariable

import org.openqa.selenium.WebElement
import org.openqa.selenium.WebDriver
import org.openqa.selenium.By

import com.kms.katalon.core.mobile.keyword.internal.MobileDriverFactory
import com.kms.katalon.core.webui.driver.DriverFactory

import com.kms.katalon.core.testobject.RequestObject
import com.kms.katalon.core.testobject.ResponseObject
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObjectProperty

import com.kms.katalon.core.mobile.helper.MobileElementCommonHelper
import com.kms.katalon.core.util.KeywordUtil

import com.kms.katalon.core.webui.exception.WebElementNotFoundException

import io.cucumber.java.en.And
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import internal.GlobalVariable

class ProfileSwitcher {

	private static final String BASE_URL = GlobalVariable.G_APP_URL
	
	
	@When('I access the dashboard')
	def accessDashboard() {
		WebUI.navigateToUrl("${BASE_URL}/dashboard")
	}
	@Then('I should see a profile switcher component')
	def see_profile_switcher() {
			WebUI.verifyElementVisible(
				findTestObject('Object Repository/Page_Smart Pantry/Dashboard/Page_Smart Pantry/select_Active household')
			)
	} 
	
	@And('I have multiple household profiles')
	def setupMultipleProfiles() {
	
		def profiles = [
			[
				id: 'profile-1',
				name: 'My Household',
				servingCount: 4,
				dietaryLifestyle: 'None',
				allergies: ['Peanuts'],
				excludedIngredients: [],
				isDefault: true,
				createdAt: '2026-01-01T10:00:00.000Z',
				updatedAt: '2026-01-01T10:00:00.000Z'
			],
			[
				id: 'profile-2',
				name: 'Weekend Household',
				servingCount: 2,
				dietaryLifestyle: 'Vegetarian',
				allergies: ['Shellfish'],
				excludedIngredients: ['Mushrooms'],
				isDefault: false,
				createdAt: '2026-01-02T10:00:00.000Z',
				updatedAt: '2026-01-02T10:00:00.000Z'
			]
		]
	
		def storageData = [
			profiles: profiles,
			activeProfileId: 'profile-1'
		]
	
		String storageJson = groovy.json.JsonOutput.toJson(storageData)
	
		WebUI.executeJavaScript(
			"localStorage.setItem('profiles', ${groovy.json.JsonOutput.toJson(storageJson)})",
			[]
		)
	
		WebUI.refresh()
	}
	
	@When('I select the household profile {string}')
	def selectHouseholdProfile(String profileName) {
	    WebUI.selectOptionByLabel(
	        findTestObject('Object Repository/Page_Smart Pantry/Dashboard/Page_Smart Pantry/select_Active household'),
	        profileName,
	        false
		)
	}
	
	@Then('the profile switcher should display {string}')
	def verifySelectedProfile(String expectedProfile) {
	
	    String selectedProfile = WebUI.executeJavaScript(
	        """
	        const select = document.querySelector('#profile-switcher');
	        return select.options[select.selectedIndex].text;
	        """,
	        []
	    )
	
	    assert selectedProfile == expectedProfile :
	        "Expected '${expectedProfile}', but found '${selectedProfile}'"
	}
 
}