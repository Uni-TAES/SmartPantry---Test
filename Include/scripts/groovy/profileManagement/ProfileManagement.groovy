
package profileManagement

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonSlurper

import internal.GlobalVariable

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.And
import io.cucumber.java.en.When

import selectors.Selectors
/* groovylint-disable-next-line ClassNameSameAsFilename */
/* groovylint-disable-next-linale ClassNameSameAsFilename */
class ProfileManagement {

    private static final String BASE_URL = GlobalVariable.G_APP_URL

    private def getStoredData() {
        def result = WebUI.executeJavaScript(
            "return localStorage.getItem('profiles');",
            null
        )

        assert result != null : "No profiles were found in localStorage"

        return new JsonSlurper().parseText(result)
    }

    private def findStoredProfile(String name) {
        def profile = getStoredData().profiles.find {
            it.name == name
        }

        assert profile != null : "Profile '${name}' was not found in localStorage"

        return profile
    }

    @Given('I have an existing household profile')
    def setupExistingProfile() {
        WebUI.navigateToUrl(BASE_URL)

        def profile = [
            id: 'profile-1',
            name: 'Test Household',
            servingCount: 4,
            dietaryLifestyle: 'None',
            allergies: [],
            noAllergies: true,
            excludedIngredients: [],
            noExcludedIngredients: true,
            isDefault: true
        ]

        def profiles = [
            profiles: [profile],
            activeProfileId: profile.id
        ]

        def json = groovy.json.JsonOutput.toJson(profiles)

        WebUI.executeJavaScript(
            "localStorage.setItem('profiles', arguments[0]);",
            [json]
        )

        WebUI.refresh()
    }

    @When('I open the profile management screen')
    def openProfileManagement() {
        WebUI.navigateToUrl("${BASE_URL}/profiles")

        WebUI.waitForElementVisible(
            Selectors.byTestId('profiles-heading'),
            10
        )
    }

    @When('I choose to create a new profile')
    def chooseNewProfile() {
        WebUI.waitForElementClickable(
            Selectors.byTestId('new-profile-button'),
            10
        )

        WebUI.click(Selectors.byTestId('new-profile-button'))
    }

    @When('I enter {string} as the new profile name')
    def enterNewProfileName(String name) {
        WebUI.setText(
            Selectors.byTestId('profile-name-input'),
            name
        )
    }

    
    @When('I select {int} servings for the new profile')
    def selectNewProfileServings(int servings) {
        WebUI.click(Selectors.byTestId('serving-count-select'))

        WebUI.waitForElementClickable(
            Selectors.byTestId("serving-count-option-${servings}"),
            5
        )

        WebUI.click(
            Selectors.byTestId("serving-count-option-${servings}")
        )
    }


   
    @When('I select {string} as the new profile dietary lifestyle')
    def selectNewProfileLifestyle(String lifestyle) {
        String optionId = lifestyle.toLowerCase().replaceAll(' ', '-')

        WebUI.click(Selectors.byTestId('dietary-lifestyle-select'))

        WebUI.waitForElementClickable(
            Selectors.byTestId("dietary-lifestyle-option-${optionId}"),
            5
        )

        WebUI.click(
            Selectors.byTestId("dietary-lifestyle-option-${optionId}")
        )
    }

    @When('I enter {string} as the new profile allergies')
    def enterNewProfileAllergies(String allergies) {
        WebUI.setText(
            Selectors.byTestId('allergies-input'),
            allergies
        )

        WebUI.click(
            Selectors.byTestId('allergies-add')
        )
    }

    @When('I enter {string} as the new profile excluded ingredients')
    def enterNewProfileExcluded(String ingredients) {
        WebUI.setText(
            Selectors.byTestId('excluded-ingredients-input'),
            ingredients
        )

        WebUI.click(
            Selectors.byTestId('excluded-ingredients-add')
        )
    }

    @When('I uncheck the option to set the new profile as active')
    def uncheckSetAsActive() {
        def switchObject = Selectors.byTestId('set-active-profile')

        if (WebUI.getAttribute(switchObject, 'aria-checked') == 'true') {
            WebUI.click(switchObject)
        }
    }

    @When('I save the new profile')
    def saveNewProfile() {
        WebUI.click(Selectors.byTestId('submit-profile-button'))
    }


    @When('I reload the page')
    def reloadPage() {
        WebUI.refresh()
    }

    @Then('the profile {string} should appear in the list of profiles')
    def verifyProfileInList(String name) {
        TestObject profileName = new TestObject("profile name ${name}")

        profileName.addProperty(
            'xpath',
            ConditionType.EQUALS,
            "//*[starts-with(@data-testid, 'profile-name-') and normalize-space(.)='${name}']"
        )

        WebUI.waitForElementVisible(profileName, 10)
        WebUI.verifyElementVisible(profileName)
    }

    @Then('the household should have {int} profiles')
    def verifyProfileCount(int expected) {
        def profiles = getStoredData().profiles

        assert profiles.size() == expected :
            "Expected ${expected} profiles, but found ${profiles.size()}"
    }

    @Then('the stored profile {string} should have {int} servings')
    def verifyStoredServings(String name, int servings) {
        def profile = findStoredProfile(name)

        assert profile.servingCount == servings :
            "Expected ${servings} servings, but found ${profile.servingCount}"
    }

    @Then('the profile {string} should be the active profile')
    def verifyProfileIsActive(String name) {
        def profile = findStoredProfile(name)
        def data = getStoredData()

        assert data.activeProfileId == profile.id :
            "Expected '${name}' to be the active profile"
    }

    @Then('the profile {string} should not be the active profile')
    def verifyProfileIsNotActive(String name) {
        def profile = findStoredProfile(name)
        def data = getStoredData()

        assert data.activeProfileId != profile.id :
            "Expected '${name}' not to be the active profile"
    }

    @Then('I should see the profile error {string}')
    def verifyProfileError(String message) {
        WebUI.verifyElementText(
            Selectors.byTestId('profile-error'),
            message
        )
    }
    
    @And("I toggle the active profile switch")
    def toggleActiveProfileSwitch() {
        def activeProfileSwitch = new TestObject('set-active-profile')
        activeProfileSwitch.addProperty(
            'css',
            ConditionType.EQUALS,
            "[data-testid='set-active-profile']"
        )
    
        WebUI.click(activeProfileSwitch)
    }
}
