package profileUpdate

import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

import internal.GlobalVariable

import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import org.openqa.selenium.Keys

import selectors.Selectors

class UpdateProfileSteps {

    private final String baseUrl = GlobalVariable.G_APP_URL
    private final String profileId = 'us03-household-1'

    private Map originalState
    private boolean browserOpened = false

    private TestObject testId(String id) {
        return Selectors.byTestId(id)
    }

    private void visible(TestObject target) {
        assert WebUI.waitForElementVisible(target, 10) :
            'Expected visible element: ' + target.getObjectId()
    }

    private void editorVisible() {
        visible(testId('profile-editor-heading'))
        visible(testId('profile-name-input'))
        visible(testId('serving-count-select'))
    }

    private void profileVisible() {
        WebUI.waitForPageLoad(10)

        visible(testId('profile-heading'))
        visible(testId('profile-update-button'))
    }

    private Map storedState() {
        String json = WebUI.executeJavaScript(
            "return localStorage.getItem('profiles');",
            []
        )

        assert json != null : 'Household data was not saved'

        return new JsonSlurper().parseText(json) as Map
    }

    private Map savedProfile() {
        return storedState().profiles.find {
            it.id == profileId
        } as Map
    }

    private List expectedItems(String text) {
        return text ? text.split(',').collect { it.trim() } : []
    }

    @Given('two saved households are available for profile editing')
    void setUpHouseholds() {
        WebUI.openBrowser('')
        browserOpened = true

        WebUI.setViewPortSize(390, 844)
        WebUI.navigateToUrl(baseUrl)

        originalState = [
            activeProfileId: profileId,
            profiles: [
                [
                    id: profileId,
                    name: 'Family Household',
                    servingCount: 4,
                    dietaryLifestyle: 'Vegetarian',
                    allergies: ['Peanuts'],
                    noAllergies: false,
                    excludedIngredients: ['Mushrooms'],
                    noExcludedIngredients: false,
                    isDefault: true,
                    createdAt: '2026-01-01T10:00:00.000Z',
                    updatedAt: '2026-01-01T10:00:00.000Z'
                ],
                [
                    id: 'us03-household-2',
                    name: 'Other Household',
                    servingCount: 2,
                    dietaryLifestyle: 'None',
                    allergies: ['Shellfish'],
                    noAllergies: false,
                    excludedIngredients: ['Olives'],
                    noExcludedIngredients: false,
                    isDefault: false,
                    createdAt: '2026-01-02T10:00:00.000Z',
                    updatedAt: '2026-01-02T10:00:00.000Z'
                ]
            ]
        ]

        // Only seed fixtures through JavaScript;
        // edits and submissions use the UI.
        WebUI.executeJavaScript(
            "localStorage.clear(); localStorage.setItem('profiles', arguments[0]);",
            [JsonOutput.toJson(originalState)]
        )

        WebUI.navigateToUrl(baseUrl + '/profile')

        profileVisible()
        verifyHeading('Family Household')
    }

    @After('@US03')
    void closeScenarioBrowser() {
        if (browserOpened) {
            WebUI.closeBrowser()
            browserOpened = false
        }
    }

    @When('I open Update Profile from the active profile page')
    void openEditor() {
        WebUI.click(testId('profile-update-button'))
        editorVisible()
    }

    @Then('the editor should display the saved household values')
    void verifyLoadedValues() {
        editorVisible()

        verifyNameInput('Family Household')

        WebUI.verifyElementText(
            testId('serving-count-select'),
            '4 people'
        )

        WebUI.verifyElementText(
            testId('dietary-lifestyle-select'),
            'Vegetarian'
        )

        verifyList('allergies', 'Peanuts')
        verifyList('excluded-ingredients', 'Mushrooms')
    }

    @When('I change the profile serving count to {int}')
    void changeServings(int servings) {
        WebUI.click(testId('serving-count-select'))

        visible(testId('serving-count-option-' + servings))

        WebUI.click(testId('serving-count-option-' + servings))

        WebUI.verifyElementText(
            testId('serving-count-select'),
            servings + (servings == 1 ? ' person' : ' people')
        )
    }

    @When('I change the profile dietary lifestyle to {string}')
    void changeLifestyle(String lifestyle) {
        WebUI.click(testId('dietary-lifestyle-select'))

        TestObject option = testId(
            'dietary-lifestyle-option-' + lifestyle.toLowerCase()
        )

        visible(option)
        WebUI.click(option)

        WebUI.verifyElementText(
            testId('dietary-lifestyle-select'),
            lifestyle
        )
    }

    @When('I change the profile name to {string}')
    void changeName(String name) {
        WebUI.setText(testId('profile-name-input'), name)
    }

    @When('I update the dietary restriction lists')
    void updateLists() {
        WebUI.setText(testId('allergies-input'), '  Milk  ')
        WebUI.click(testId('allergies-add'))
        WebUI.click(testId('allergies-remove-0'))

        WebUI.setText(testId('excluded-ingredients-input'), '  Olives  ')
        WebUI.sendKeys(
            testId('excluded-ingredients-input'),
            Keys.chord(Keys.ENTER)
        )

        WebUI.click(testId('excluded-ingredients-remove-0'))

        editorVisible()

        verifyList('allergies', 'Milk')
        verifyList('excluded-ingredients', 'Olives')
    }

    private void verifyList(String field, String expected) {
        List actual = WebUI.executeJavaScript("""
            return Array.from(
                document.querySelectorAll(
                    '[data-testid^="' + arguments[0] + '-item-"]'
                )
            ).map(item =>
                Array.from(item.childNodes)
                    .filter(node => node.nodeType === Node.TEXT_NODE)
                    .map(node => node.textContent)
                    .join('')
                    .trim()
            );
        """, [field]) as List

        assert actual == expectedItems(expected) :
            "Expected ${expected}, found ${actual}"
    }

    @When('I confirm that I have no dietary restrictions')
    void confirmNoRestrictions() {
        WebUI.click(testId('allergies-none'))
        WebUI.click(testId('excluded-ingredients-none'))

        WebUI.verifyElementAttributeValue(
            testId('allergies-none'),
            'aria-checked',
            'true',
            5
        )

        WebUI.verifyElementAttributeValue(
            testId('excluded-ingredients-none'),
            'aria-checked',
            'true',
            5
        )

        verifyList('allergies', '')
        verifyList('excluded-ingredients', '')
    }

    @When('I save the edited household')
    void save() {
        WebUI.click(testId('submit-profile-button'))
        profileVisible()
    }

    @When('I cancel editing the household')
    void cancel() {
        WebUI.click(testId('cancel-profile-button'))
        profileVisible()
    }

    @Then('no household changes should have been persisted yet')
    void verifyUnchanged() {
        assert storedState() == originalState :
            'Unsaved edits changed persisted data'
    }

    @Then('the profile heading should be {string}')
    void verifyHeading(String name) {
        visible(testId('profile-heading'))

        WebUI.verifyElementText(
            testId('profile-heading'),
            name
        )
    }

    @Then('the profile name input should be {string}')
    void verifyNameInput(String name) {
        visible(testId('profile-name-input'))

        WebUI.verifyElementAttributeValue(
            testId('profile-name-input'),
            'value',
            name,
            5
        )
    }

    @Then('the saved household name should be {string}')
    void verifySavedName(String name) {
        assert savedProfile().name == name
    }

    @Then('the updated household data should be saved without changing the other household')
    void verifyUpdatedData() {
        Map state = storedState()
        Map edited = savedProfile()

        assert state.profiles.size() == 2
        assert state.activeProfileId == profileId

        assert state.profiles.find {
            it.id == 'us03-household-2'
        } == originalState.profiles[1]

        assert edited.id == profileId
        assert edited.createdAt == originalState.profiles[0].createdAt
        assert edited.isDefault

        assert edited.updatedAt != originalState.profiles[0].updatedAt

        assert edited.name == 'Family Holidays'
        assert edited.servingCount == 6
        assert edited.dietaryLifestyle == 'Vegan'
        assert edited.allergies == ['Milk']
        assert edited.excludedIngredients == ['Olives']

        assert !edited.noAllergies
        assert !edited.noExcludedIngredients
    }

    @Then('the saved household should have no dietary restrictions')
    void verifyNoRestrictions() {
        Map profile = savedProfile()

        assert profile.allergies == []
        assert profile.excludedIngredients == []

        assert profile.noAllergies
        assert profile.noExcludedIngredients
    }

    @When('I reload the profile page')
    void reload() {
        WebUI.refresh()
        profileVisible()
    }

    @Then('the editor should show the saved changes')
    void verifyEditedValues() {
        verifyNameInput('Family Holidays')

        WebUI.verifyElementText(
            testId('serving-count-select'),
            '6 people'
        )

        WebUI.verifyElementText(
            testId('dietary-lifestyle-select'),
            'Vegan'
        )

        verifyList('allergies', 'Milk')
        verifyList('excluded-ingredients', 'Olives')
    }

    @When('I try to save an empty household name')
    void saveEmptyName() {
        changeName('')
        WebUI.click(testId('submit-profile-button'))
    }

//    @Then('I should see the profile error {string}')
//     void verifyProfileError(String message) {
//         visible(testId('profile-editor-heading'))
//         visible(testId('profile-error'))

//         WebUI.verifyElementText(
//             testId('profile-error'),
//             message
//         )
//     }

    @When('I open the editor for the other saved household')
    void openOtherEditor() {
        WebUI.navigateToUrl(
            baseUrl + '/profiles/us03-household-2/edit'
        )

        editorVisible()
        verifyNameInput('Other Household')
    }

    @Then('only the other household should have the new serving count and lifestyle')
    void verifyOtherEdited() {
        Map state = storedState()

        assert state.activeProfileId == profileId
        assert state.profiles.size() == 2

        assert state.profiles.find {
            it.id == profileId
        } == originalState.profiles[0]

        Map other = state.profiles.find {
            it.id == 'us03-household-2'
        } as Map

        assert other.servingCount == 6
        assert other.dietaryLifestyle == 'Vegan'

        [
            'id',
            'name',
            'allergies',
            'excludedIngredients',
            'noAllergies',
            'noExcludedIngredients',
            'isDefault',
            'createdAt'
        ].each { key ->
            assert other[key] == originalState.profiles[1][key]
        }
    }

    @When('I navigate to the editor of an unknown household')
    void openUnknown() {
        WebUI.navigateToUrl(
            baseUrl + '/profiles/us03-missing/edit'
        )
    }

    @Then('the editor should show {string} as an error')
    void verifyError(String message) {
        visible(testId('profile-error'))

        WebUI.verifyElementText(
            testId('profile-error'),
            message
        )
    }
}