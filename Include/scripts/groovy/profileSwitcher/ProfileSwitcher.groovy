
package profileSwitcher

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import internal.GlobalVariable

import io.cucumber.java.en.And
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

class ProfileSwitcher {

    private static final String BASE_URL = GlobalVariable.G_APP_URL

    private static final String PROFILE_TRIGGER =
        'desktop-navigation-profile'

    private static final String ACTIVE_PROFILE =
        'desktop-navigation-active-profile'

    private static final String PROFILE_OPTION_PREFIX =
        'desktop-navigation-profile-option-'

    private static final String ACTIVE_INDICATOR =
        'desktop-navigation-profile-active-indicator'

    private TestObject elementByTestId(String testId) {
        TestObject object = new TestObject(testId)

        object.addProperty(
            'xpath',
            ConditionType.EQUALS,
            "//*[@data-testid='${testId}']"
        )

        return object
    }

    private String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'${value}'"
        }

        if (!value.contains('"')) {
            return "\"${value}\""
        }

        return "concat('${value.replace("'", "',\"'\",'")}')"
    }

    private TestObject profileOption(String profileName) {
        String name = xpathLiteral(profileName)

        TestObject object = new TestObject("profile-option-${profileName}")

        object.addProperty(
            'xpath',
            ConditionType.EQUALS,
            "//*[starts-with(@data-testid, '${PROFILE_OPTION_PREFIX}')]" +
            "[.//span[normalize-space(.)=${name}]]"
        )

        return object
    }

    private TestObject activeIndicator(String profileName) {
        String name = xpathLiteral(profileName)

        TestObject object = new TestObject("active-indicator-${profileName}")

        object.addProperty(
            'xpath',
            ConditionType.EQUALS,
            "//*[starts-with(@data-testid, '${PROFILE_OPTION_PREFIX}')]" +
            "[.//span[normalize-space(.)=${name}]]" +
            "//*[@data-testid='${ACTIVE_INDICATOR}']"
        )

        return object
    }

    @When('I access the dashboard')
    def accessDashboard() {
        WebUI.navigateToUrl("${BASE_URL}/dashboard")
    }

    @Then('I should see a profile switcher component')
    def seeProfileSwitcher() {
        WebUI.verifyElementVisible(
            elementByTestId(PROFILE_TRIGGER)
        )

        WebUI.verifyElementVisible(
            elementByTestId(ACTIVE_PROFILE)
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

        WebUI.click(
            elementByTestId(PROFILE_TRIGGER)
        )

        TestObject option = profileOption(profileName)

        WebUI.waitForElementVisible(option, 10)

        WebUI.click(option)
    }

    @Then('the profile switcher should display {string}')
    def verifySelectedProfile(String expectedProfile) {

        TestObject activeProfile = elementByTestId(ACTIVE_PROFILE)

        WebUI.waitForElementVisible(activeProfile, 10)

        String selectedProfile = WebUI.getText(activeProfile)

        assert selectedProfile == expectedProfile :
            "Expected '${expectedProfile}' to be the active profile, but found '${selectedProfile}'"

        WebUI.click(
            elementByTestId(PROFILE_TRIGGER)
        )

        TestObject indicator = activeIndicator(expectedProfile)

        WebUI.verifyElementVisible(indicator)

    }

}
