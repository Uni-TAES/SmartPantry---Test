package profileDeletion

import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import io.cucumber.java.en.And
import io.cucumber.java.en.Then
import io.cucumber.java.After

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

class ProfileDeletion {

	static final String BASE_URL = 'http://localhost:5173'

	static final String PROFILE_ID_1 = 'profile-123'
	static final String PROFILE_ID_2 = 'profile-456'

	// CREATE PROFILE

	def createProfile(String id, String name, boolean isDefault) {

		String now = new Date().toInstant().toString()

		return [
			id: id,
			name: name,
			servingCount: 4,
			dietaryLifestyle: 'None',
			allergies: ['Peanuts'],
			excludedIngredients: ['Mushrooms'],
			isDefault: isDefault,
			createdAt: now,
			updatedAt: now
		]
	}

	// CSS SELECTOR

	TestObject findByCss(String selector) {

		TestObject object = new TestObject()

		object.addProperty(
			'css',
			ConditionType.EQUALS,
			selector
		)

		return object
	}

	// FIX: read localStorage as a String and parse it in Groovy

	def readProfilesData() {

		String raw = WebUI.executeJavaScript(
			"return localStorage.getItem('profiles')",
			null
		)

		assert raw != null : "Profiles data is missing"

		return new JsonSlurper().parseText(raw)
	}

	// PREPARE PROFILES

	def prepareProfiles(boolean multiple) {

		def profiles = [
			createProfile(
				PROFILE_ID_1,
				'My Household',
				true
			)
		]

		if (multiple) {

			profiles.add(
				createProfile(
					PROFILE_ID_2,
					'Second Household',
					false
				)
			)
		}

		def data = [
			profiles: profiles,
			activeProfileId: PROFILE_ID_1
		]

		String json = JsonOutput.toJson(data)

		WebUI.navigateToUrl(BASE_URL + '/')

		WebUI.waitForPageLoad(15)

		// FIX: .toString() to avoid GString coercion problems
		WebUI.executeJavaScript(
			"localStorage.setItem('profiles', ${JsonOutput.toJson(json)})".toString(),
			null
		)

		// Reload application so Pinia loads test data

		WebUI.navigateToUrl(BASE_URL + '/profile')

		WebUI.waitForPageLoad(15)

		WebUI.waitForElementVisible(
			findByCss('.delete-button'),
			15
		)
	}

	// START

	def startTest(boolean multiple) {

		WebUI.openBrowser('')

		WebUI.navigateToUrl(BASE_URL)

		WebUI.waitForPageLoad(15)

		prepareProfiles(multiple)
	}

	// GIVEN

	@Given("I am a user with multiple household profiles")
	def userWithMultipleProfiles() {

		startTest(true)
	}

	@Given("I am a user with an existing household profile")
	def userWithExistingProfile() {

		// AC02 also needs another profile because
		// the application prevents deleting the last profile.

		startTest(true)
	}

	@And("one household profile is active")
	def oneProfileIsActive() {

		// FIX: use the helper
		def profilesData = readProfilesData()

		assert profilesData.activeProfileId == PROFILE_ID_1:
			"Expected profile-123 to be active, got ${profilesData.activeProfileId}"
	}

	// WHEN

	@When("I open the profile menu")
	def openProfileMenu() {

		WebUI.navigateToUrl(BASE_URL + '/profile')

		WebUI.waitForPageLoad(15)

		WebUI.waitForElementVisible(
			findByCss('.delete-button'),
			15
		)
	}

	@And("I click on the delete button")
	def clickDeleteButton() {

		TestObject button = findByCss('.delete-button')

		WebUI.waitForElementVisible(button, 15)

		WebUI.waitForElementClickable(button, 15)

		WebUI.click(button)
	}

	@When("I delete the active household profile")
	def deleteActiveProfile() {

		TestObject button = findByCss('.delete-button')

		WebUI.waitForElementVisible(button, 15)

		WebUI.waitForElementClickable(button, 15)

		WebUI.click(button)
	}

	@And("I confirm the deletion")
	def confirmDeletion() {

		WebUI.waitForAlert(10)

		WebUI.acceptAlert()
	}

	// AC01

	@Then("the selected household profile should no longer be displayed")
	def verifyProfileDeleted() {

		WebUI.waitForPageLoad(15)

		// FIX: after deleting, the app goes to /profiles, which has
		// the "New profile" link (a[href="/profiles"] does not exist there)
		WebUI.waitForElementVisible(
			findByCss('a[href="/profiles/new"]'),
			15
		)

		def profilesData = readProfilesData()

		assert profilesData.profiles.size() == 1:
			"Expected one profile, found ${profilesData.profiles.size()}"

		assert !profilesData.profiles.any {
			it.id == PROFILE_ID_1
		}:
			"Deleted profile still exists"

		assert profilesData.profiles.any {
			it.id == PROFILE_ID_2
		}:
			"Second Household was not found"

		println("AC01 PASSED")
	}

	// AC02

	@Then("a confirmation dialog should be displayed")
	def verifyConfirmationDialog() {

		WebUI.waitForAlert(10)

		WebUI.verifyAlertPresent(5)

		// Cancel deletion

		WebUI.dismissAlert()

		def profilesData = readProfilesData()

		assert profilesData.profiles.size() == 2:
			"Profile was deleted without confirmation"

		assert profilesData.profiles.any {
			it.id == PROFILE_ID_1
		}:
			"Profile should remain after cancellation"

		println("AC02 PASSED")
	}

	// AC03

	@Then("another available household profile should become active")
	def verifyAnotherProfileIsActive() {

		WebUI.waitForPageLoad(15)

		// FIX: wait for the redirect to /profiles before reading storage
		WebUI.waitForElementVisible(
			findByCss('a[href="/profiles/new"]'),
			15
		)

		def profilesData = readProfilesData()

		assert profilesData.profiles.size() == 1:
			"Expected one remaining profile"

		assert profilesData.profiles[0].id == PROFILE_ID_2:
			"Second Household should remain"

		assert profilesData.activeProfileId == PROFILE_ID_2:
			"Expected profile-456 to become active, got ${profilesData.activeProfileId}"

		println("AC03 PASSED")
	}

	// AFTER

	@After
	void closeBrowserAfterScenario() {

		try {
			WebUI.closeBrowser()
		} catch (Exception e) {
			println("Browser already closed")
		}
	}
}