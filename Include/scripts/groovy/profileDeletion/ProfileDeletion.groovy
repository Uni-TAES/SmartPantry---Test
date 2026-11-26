
package profileDeletion

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput

import internal.GlobalVariable

import io.cucumber.java.After
import io.cucumber.java.en.And
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import selectors.Selectors

class ProfileDeletion {

    static final String BASE_URL = GlobalVariable.G_APP_URL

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

        WebUI.executeJavaScript(
            "localStorage.setItem('profiles', ${JsonOutput.toJson(json)})",
            null
        )

        // Reload application so Pinia loads test data

        WebUI.navigateToUrl(BASE_URL + '/profile')

        WebUI.waitForPageLoad(15)

        WebUI.waitForElementVisible(
            Selectors.byTestId('delete-profile-button'),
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


    @And("one household profile is active")
    def oneProfileIsActive() {

        def activeId = WebUI.executeJavaScript(
            "return JSON.parse(localStorage.getItem('profiles')).activeProfileId",
            null
        )

        assert activeId == PROFILE_ID_1:
            "Expected profile-123 to be active, got ${activeId}"
    }

    // WHEN

    @When("I open the profile menu")
    def openProfileMenu() {

        WebUI.navigateToUrl(BASE_URL + '/profile')

        WebUI.waitForPageLoad(15)

        WebUI.waitForElementVisible(
            Selectors.byTestId('delete-profile-button'),
            15
        )
    }

    @And("I click on the delete button")
    def clickDeleteButton() {

        TestObject button = Selectors.byTestId('delete-profile-button')
        WebUI.waitForElementVisible(button, 15)

        WebUI.waitForElementClickable(button, 15)

        WebUI.click(button)
    }

    @When("I delete the active household profile")
    def deleteActiveProfile() {

        TestObject button = Selectors.byTestId('delete-profile-button')
        WebUI.waitForElementVisible(button, 15)

        WebUI.waitForElementClickable(button, 15)

        WebUI.click(button)
    }

    @And("I confirm the deletion")
    def confirmDeletion() {
        WebUI.waitForElementVisible(
            Selectors.byTestId('confirm-deletion-button'),
            10
        )

        WebUI.click(
            Selectors.byTestId('confirm-deletion-button')
        )
    }

    // AC01

    @Then("the selected household profile should no longer be displayed")
    def verifyProfileDeleted() {

        WebUI.waitForPageLoad(15)

        WebUI.waitForElementVisible(
            findByCss('a[href="/profiles"]'),
            15
        )

        def profilesData = WebUI.executeJavaScript(
            "return JSON.parse(localStorage.getItem('profiles'))",
            null
        )

        assert profilesData != null:
            "Profiles data is missing"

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

        TestObject dialog = Selectors.byTestId('delete-profile-dialog')
        TestObject cancelButton = Selectors.byTestId('cancel-deletion-button')

        // Verify confirmation dialog is displayed
        WebUI.waitForElementVisible(dialog, 10)
        WebUI.verifyElementVisible(dialog)

        // Cancel deletion
        WebUI.waitForElementClickable(cancelButton, 10)
        WebUI.click(cancelButton)

        // Verify profiles remain unchanged
        def profilesData = WebUI.executeJavaScript(
            "return JSON.parse(localStorage.getItem('profiles'))",
            null
        )

        assert profilesData != null:
            "Profiles data is missing"

        assert profilesData.profiles.size() == 2:
            "Expected two profiles after cancellation, found ${profilesData.profiles.size()}"

        assert profilesData.profiles.any { it.id == PROFILE_ID_1 }:
            "My Household should remain after cancellation"

        assert profilesData.profiles.any { it.id == PROFILE_ID_2 }:
            "Second Household should remain after cancellation"

        println("AC02 PASSED")
    }


    // AC03

    @Then("another available household profile should become active")
    def verifyAnotherProfileIsActive() {

        WebUI.waitForPageLoad(15)

        def profilesData = WebUI.executeJavaScript(
            "return JSON.parse(localStorage.getItem('profiles'))",
            null
        )

        assert profilesData != null:
            "Profiles data is missing"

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
        /* groovylint-disable-next-line CatchException */
        } catch (Exception e) {
            println("Browser already closed")
        }
    }

    @Then("the delete button should be disabled")
    def delete_button_is_disabled() {
        TestObject deleteButton = new TestObject('delete-profile-button')
        deleteButton.addProperty(
            'data-testid',
            ConditionType.EQUALS,
            'delete-profile-button'
        )

        WebUI.verifyElementAttributeValue(
            deleteButton,
            'disabled',
            'true',
            5
        )
    }
}
