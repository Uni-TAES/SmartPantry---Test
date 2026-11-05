package profileUpdate

import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.testobject.SelectorMethod
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.openqa.selenium.Keys

class UpdateProfileSteps {
    private final String baseUrl = (System.getProperty('smartpantry.baseUrl') ?: 'http://localhost:5173').replaceAll('/+$', '')
    private final String profileId = 'us03-household-1'
    private Map originalState
    private boolean browserOpened = false

    private TestObject element(String xpath) {
        TestObject target = new TestObject('US03: ' + xpath)
        target.setSelectorMethod(SelectorMethod.XPATH)
        target.setSelectorValue(SelectorMethod.XPATH, xpath)
        return target
    }

    private TestObject input(String id) {
        element("//*[@id='${id}']")
    }

    private TestObject button(String text) {
        element("//main//button[normalize-space(.)='${text}']")
    }

    private void visible(TestObject target) {
        assert WebUI.waitForElementVisible(target, 10) : 'Expected element to be visible: ' + target.getObjectId()
        WebUI.verifyElementVisible(target)
    }

    private void editorVisible() {
        visible(element("//main/h1[normalize-space(.)='Update Profile']"))
        visible(input('servingCount'))
    }

    private Map storedState() {
        String json = WebUI.executeJavaScript("return localStorage.getItem('profiles');", [])
        assert json != null : 'Household data was not saved'
        new JsonSlurper().parseText(json) as Map
    }

    private Map savedProfile() {
        Map profile = storedState().profiles.find { it.id == profileId } as Map
        assert profile != null : 'Edited household was not found'
        profile
    }

    private List<String> expectedItems(String text) {
        text ? text.split(',').collect { it.trim() } : []
    }

    private String listContainer(String field) {
        "//input[@id='${field}']/parent::*"
    }

    private void addItem(String field, String value, boolean enter) {
        editorVisible()
        WebUI.setText(input(field), value)
        if (enter) {
            WebUI.sendKeys(input(field), Keys.chord(Keys.ENTER))
        } else {
            WebUI.click(button(field == 'allergies' ? 'Add Allergy' : 'Add Ingredient'))
        }
        // Enter and the Add buttons must add an item without submitting the form.
        editorVisible()
        if (value.trim()) {
            WebUI.verifyElementAttributeValue(input(field), 'value', '', 5)
        }
    }

    private void removeItem(String field, String value) {
        // Scenario values contain no quote characters.
        WebUI.click(element(listContainer(field) + "/ul/li[normalize-space(text())='${value}']/button[normalize-space(.)='Remove']"))
        editorVisible()
    }

    private void verifyList(String field, String text) {
        String selector = field == 'allergies' ? '#allergies' : '#excludedIngredients'
        List actual = WebUI.executeJavaScript('''
            return Array.from(document.querySelector(arguments[0]).parentElement.querySelectorAll('ul > li'))
                .map(li => Array.from(li.childNodes)
                    .filter(node => node.nodeType === Node.TEXT_NODE)
                    .map(node => node.textContent).join('').trim());
        ''', [selector]) as List
        assert actual == expectedItems(text) : "Expected ${expectedItems(text)}, found ${actual}"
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
                [id: profileId, name: 'Family Household', servingCount: 4,
                 dietaryLifestyle: 'Vegetarian', allergies: ['Peanuts'],
                 excludedIngredients: ['Mushrooms'], isDefault: true,
                 createdAt: '2026-01-01T10:00:00.000Z', updatedAt: '2026-01-01T10:00:00.000Z'],
                [id: 'us03-household-2', name: 'Other Household', servingCount: 2,
                 dietaryLifestyle: 'None', allergies: ['Shellfish'],
                 excludedIngredients: ['Olives'], isDefault: false,
                 createdAt: '2026-01-02T10:00:00.000Z', updatedAt: '2026-01-02T10:00:00.000Z']
            ]
        ]
        // Fixtures only: all edits and submissions below go through the UI.
        WebUI.executeJavaScript("localStorage.setItem('profiles', arguments[0]);", [JsonOutput.toJson(originalState)])
        WebUI.navigateToUrl(baseUrl + '/profile')
        visible(element("//main/h1[normalize-space(.)='Profile']"))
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
        WebUI.click(element("//main//a[normalize-space(.)='Update Profile']"))
        editorVisible()
    }

    @Then('the editor should display the saved household values')
    void verifyLoadedValues() {
        editorVisible()
        verifyServingInput('4')
        verifyLifestyleInput('Vegetarian')
        verifyList('allergies', 'Peanuts')
        verifyList('excludedIngredients', 'Mushrooms')
    }

    @When('I change the profile serving count to {int}')
    void changeServings(int servings) {
        WebUI.selectOptionByValue(input('servingCount'), servings.toString(), false)
    }

    @When('I change the profile dietary lifestyle to {string}')
    void changeLifestyle(String lifestyle) {
        WebUI.selectOptionByValue(input('dietaryLifestyle'), lifestyle, false)
    }

    @When('I add {string} to the profile allergies using the button')
    void addAllergy(String value) { addItem('allergies', value, false) }

    @When('I add {string} to the profile allergies using Enter')
    void addAllergyWithEnter(String value) { addItem('allergies', value, true) }

    @When('I add {string} to the profile excluded ingredients using the button')
    void addIngredient(String value) { addItem('excludedIngredients', value, false) }

    @When('I add {string} to the profile excluded ingredients using Enter')
    void addIngredientWithEnter(String value) { addItem('excludedIngredients', value, true) }

    @When('I remove {string} from the profile allergies')
    void removeAllergy(String value) { removeItem('allergies', value) }

    @When('I remove {string} from the profile excluded ingredients')
    void removeIngredient(String value) { removeItem('excludedIngredients', value) }

    @Then('the profile allergies editor should contain exactly {string}')
    void verifyAllergiesEditor(String value) { verifyList('allergies', value) }

    @Then('the profile excluded ingredients editor should contain exactly {string}')
    void verifyIngredientsEditor(String value) { verifyList('excludedIngredients', value) }

    @When('I save the edited household')
    void save() {
        WebUI.click(button('Save changes'))
        visible(element("//main/h1[normalize-space(.)='Profile']"))
    }

    @When('I cancel editing the household')
    void cancel() {
        WebUI.click(element("//main//a[normalize-space(.)='Cancel']"))
        visible(element("//main/h1[normalize-space(.)='Profile']"))
    }

    @Then('the profile page should show {string} as {string}')
    void verifyDisplayedField(String label, String expected) {
        TestObject value = element("//main//dt[normalize-space(.)='${label}']/following-sibling::dd[1]")
        visible(value)
        WebUI.verifyElementText(value, expected)
    }

    @Then('the saved household should have {int} servings')
    void verifySavedServings(int expected) { assert savedProfile().servingCount == expected }

    @Then('the saved household should have lifestyle {string}')
    void verifySavedLifestyle(String expected) { assert savedProfile().dietaryLifestyle == expected }

    @Then('the saved profile allergies should be exactly {string}')
    void verifySavedAllergies(String expected) { assert savedProfile().allergies == expectedItems(expected) }

    @Then('the saved profile excluded ingredients should be exactly {string}')
    void verifySavedIngredients(String expected) { assert savedProfile().excludedIngredients == expectedItems(expected) }

    @Then('no household changes should have been persisted yet')
    void verifyUnchanged() { assert storedState() == originalState : 'Unsaved edits changed persisted household data' }

    @Then('the edited household should keep its identity and the other household unchanged')
    void verifyIdentity() {
        Map state = storedState()
        assert state.profiles.size() == 2
        assert state.activeProfileId == profileId
        assert state.profiles.find { it.id == 'us03-household-2' } == originalState.profiles[1]
        Map edited = savedProfile()
        assert edited.id == profileId
        assert edited.name == originalState.profiles[0].name
        assert edited.isDefault == true
        assert edited.createdAt == originalState.profiles[0].createdAt
        assert edited.updatedAt != originalState.profiles[0].updatedAt
        java.time.Instant.parse(edited.updatedAt.toString())
    }

    @Then('a profile update confirmation should be visible')
    void verifyConfirmation() {
        visible(element("//main//*[@role='status' and normalize-space(.)='Profile updated successfully.']"))
    }

    @When('I reload the profile page')
    void reload() {
        WebUI.refresh()
        visible(element("//main/h1[normalize-space(.)='Profile']"))
    }

    @Then('the profile serving count input should be {string}')
    void verifyServingInput(String expected) {
        WebUI.verifyOptionSelectedByValue(input('servingCount'), expected, false, 5)
    }

    @Then('the profile lifestyle input should be {string}')
    void verifyLifestyleInput(String expected) {
        WebUI.verifyOptionSelectedByValue(input('dietaryLifestyle'), expected, false, 5)
    }

    @When('I navigate to the editor of an unknown household')
    void openUnknown() { WebUI.navigateToUrl(baseUrl + '/profiles/us03-missing/edit') }

    @When('I open the editor for the other saved household')
    void openOtherEditor() {
        WebUI.navigateToUrl(baseUrl + '/profiles/us03-household-2/edit')
        editorVisible()
        verifyHeading('Other Household')
    }

    @Then('only the other household should have the new serving count and lifestyle')
    void verifyOtherEdited() {
        Map state = storedState()
        assert state.activeProfileId == profileId
        assert state.profiles.size() == 2
        assert state.profiles.find { it.id == profileId } == originalState.profiles[0]
        Map other = state.profiles.find { it.id == 'us03-household-2' } as Map
        assert other != null
        assert other.servingCount == 6
        assert other.dietaryLifestyle == 'Vegan'
        ['id', 'name', 'allergies', 'excludedIngredients', 'isDefault', 'createdAt'].each { key ->
            assert other[key] == originalState.profiles[1][key]
        }
    }

    @Then('the editor should show {string} as an error')
    void verifyError(String message) {
        TestObject alert = element("//main//*[@role='alert']")
        visible(alert)
        WebUI.verifyElementText(alert, message)
    }

    @When('saving household data is temporarily unavailable')
    void breakStorage() {
        WebUI.executeJavaScript('''
            window.us03OriginalSetItem = Storage.prototype.setItem;
            Storage.prototype.setItem = function(key, value) {
                if (key === 'profiles') throw new Error('Storage unavailable');
                return window.us03OriginalSetItem.call(this, key, value);
            };
        ''', [])
    }

    @When('I submit the household changes without leaving the editor')
    void submitExpectingError() {
        WebUI.click(button('Save changes'))
        editorVisible()
    }

    @When('household storage is available again')
    void restoreStorage() {
        WebUI.executeJavaScript('''
            Storage.prototype.setItem = window.us03OriginalSetItem;
            delete window.us03OriginalSetItem;
        ''', [])
    }

    @When('I change the profile name to {string}')
    void changeName(String name) {
        visible(input('profileName'))
        WebUI.setText(input('profileName'), name)
    }

    @When('I replace the profile name with whitespace only')
    void changeNameToWhitespace() { changeName('   ') }

    @Then('the profile heading should be {string}')
    void verifyHeading(String name) {
        TestObject heading = element('//main/h2')
        visible(heading)
        WebUI.verifyElementText(heading, name)
    }

    @Then('the saved household name should be {string}')
    void verifySavedName(String name) { assert savedProfile().name == name }

    @Then('the profile name input should be {string}')
    void verifyNameInput(String name) {
        visible(input('profileName'))
        WebUI.verifyElementAttributeValue(input('profileName'), 'value', name, 5)
    }
}
