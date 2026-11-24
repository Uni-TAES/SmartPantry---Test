package profileManagement

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

import io.cucumber.java.en.And
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

class ProfileManagement {

	private static final String BASE_URL = 'http://localhost:5173'
	private static final String OR_PATH = 'Object Repository/Page_Smart Pantry/Profiles/Page_Smart Pantry/'

	private def getStoredData() {
		def result = WebUI.executeJavaScript("return localStorage.getItem('profiles');", [])

		assert result != null : "No profiles were found in localStorage"

		return new JsonSlurper().parseText(result)
	}

	private def findStoredProfile(String name) {
		def profile = getStoredData().profiles.find { it.name == name }

		assert profile != null : "Profile '${name}' was not found in localStorage"

		return profile
	}

	private TestObject profileListItem(String name) {
		TestObject item = new TestObject('profile item ' + name)
		item.addProperty('xpath', ConditionType.EQUALS,
			"//li[strong[normalize-space()='" + name + "']]")
		return item
	}

	@Given('I have an existing household profile')
	def setupExistingProfile() {
		def storageData = [
			profiles: [[
				id: 'profile-1',
				name: 'My Household',
				servingCount: 4,
				dietaryLifestyle: 'None',
				allergies: ['Peanuts'],
				excludedIngredients: [],
				isDefault: true,
				createdAt: '2026-01-01T10:00:00.000Z',
				updatedAt: '2026-01-01T10:00:00.000Z'
			]],
			activeProfileId: 'profile-1'
		]

		String storageJson = JsonOutput.toJson(storageData)

		WebUI.executeJavaScript(
			"localStorage.setItem('profiles', ${JsonOutput.toJson(storageJson)})",
			[]
		)

		WebUI.refresh()
	}

	@When('I open the profile management screen')
	def openProfileManagement() {
		WebUI.navigateToUrl("${BASE_URL}/profiles")

		WebUI.verifyElementVisible(findTestObject(OR_PATH + 'h1_Household profiles'))
	}

	@When('I choose to create a new profile')
	def chooseNewProfile() {
		WebUI.click(findTestObject(OR_PATH + 'a_New profile'))
	}

	@When('I enter {string} as the new profile name')
	def enterNewProfileName(String name) {
		WebUI.setText(findTestObject(OR_PATH + 'input_Profile name'), name)
	}

	@When('I select {int} servings for the new profile')
	def selectNewProfileServings(int servings) {
		WebUI.selectOptionByLabel(
			findTestObject(OR_PATH + 'select_Serving count'),
			servings.toString(),
			false
		)
	}

	@When('I select {string} as the new profile dietary lifestyle')
	def selectNewProfileLifestyle(String lifestyle) {
		WebUI.selectOptionByLabel(
			findTestObject(OR_PATH + 'select_Dietary lifestyle'),
			lifestyle,
			false
		)
	}

	@When('I enter {string} as the new profile allergies')
	def enterNewProfileAllergies(String allergies) {
		WebUI.setText(findTestObject(OR_PATH + 'input_Allergies'), allergies)
	}

	@When('I enter {string} as the new profile excluded ingredients')
	def enterNewProfileExcluded(String ingredients) {
		WebUI.setText(findTestObject(OR_PATH + 'input_Excluded ingredients'), ingredients)
	}

	@When('I uncheck the option to set the new profile as active')
	def uncheckSetAsActive() {
		WebUI.uncheck(findTestObject(OR_PATH + 'input_Set as active profile'))
	}

	@When('I save the new profile')
	def saveNewProfile() {
		WebUI.click(findTestObject(OR_PATH + 'button_Create profile'))
	}

	@When('I reload the page')
	def reloadPage() {
		WebUI.refresh()
	}

	@Then('the profile {string} should appear in the list of profiles')
	def verifyProfileInList(String name) {
		WebUI.verifyElementPresent(profileListItem(name), 5)
	}

	@Then('the household should have {int} profiles')
	def verifyProfileCount(int expected) {
		int actual = getStoredData().profiles.size()

		assert actual == expected :
			"Expected ${expected} profiles, but found ${actual}"
	}

	@Then('the stored profile {string} should have {int} servings')
	def verifyStoredServings(String name, int servings) {
		def profile = findStoredProfile(name)

		int actual = profile.servingCount.toString().toInteger()

		assert actual == servings :
			"Expected ${servings} servings for '${name}', but found ${actual}"
	}

	@Then('the profile {string} should be the active profile')
	def verifyProfileIsActive(String name) {
		def data = getStoredData()
		def profile = findStoredProfile(name)

		assert data.activeProfileId == profile.id :
			"Expected '${name}' to be the active profile"
	}

	@Then('the profile {string} should not be the active profile')
	def verifyProfileIsNotActive(String name) {
		def data = getStoredData()
		def profile = findStoredProfile(name)

		assert data.activeProfileId != profile.id :
			"Expected '${name}' not to be the active profile"
	}

	@Then('I should see the profile error {string}')
	def verifyProfileError(String message) {
		WebUI.verifyElementText(findTestObject(OR_PATH + 'p_alert'), message)
	}
}