package importApply

import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import selectors.Selectors

class ImportApplySteps {

    private static final int TIMEOUT = 10

    private String activeProfileBefore

    private Map importedProfile() {
        String now = new Date().toInstant().toString()

        return [
            id: 'import-profile',
            name: 'Imported Household',
            servingCount: 2,
            dietaryLifestyle: 'None',
            allergies: [],
            noAllergies: true,
            excludedIngredients: [],
            noExcludedIngredients: true,
            isDefault: true,
            createdAt: now,
            updatedAt: now
        ]
    }

    private Map exportFile(List profiles, String activeProfileId, List shoppingItems) {
        return [
            schema: 'smartpantry-export',
            version: 1,
            exportedAt: new Date().toInstant().toString(),
            data: [
                profiles: [items: profiles, activeProfileId: activeProfileId],
                pantry: [products: [], categories: []],
                shoppingList: [items: shoppingItems],
                recipeBook: [recipes: [], collections: []]
            ]
        ]
    }

    private void pickFile(Map payload) {
        WebUI.executeJavaScript('''
            const input = document.querySelector('[data-testid="import-file-input"]');
            const file = new File([arguments[0]], 'smartpantry-export.json', { type: 'application/json' });
            const transfer = new DataTransfer();
            transfer.items.add(file);
            input.files = transfer.files;
            input.dispatchEvent(new Event('change', { bubbles: true }));
        ''', [JsonOutput.toJson(payload)])
    }

    private void click(String testId) {
        assert WebUI.waitForElementClickable(Selectors.byTestId(testId), TIMEOUT) : "${testId} is not on the page"
        WebUI.click(Selectors.byTestId(testId))
    }

    private Map saved(String key) {
        WebUI.delay(1)
        String raw = WebUI.executeJavaScript("return localStorage.getItem('${key}');", []) as String
        assert raw : "Nothing was saved under '${key}'"
        return new JsonSlurper().parseText(raw) as Map
    }

    private List savedShoppingItems() {
        return saved('shoppingList').items as List
    }

    @After('@US60 or @US62 or @US81')
    void closeBrowser() {
        try {
            WebUI.closeBrowser()
        } catch (Exception ignored) {
        }
    }

    @Given('the app has the shopping item {string} of {int} {string}')
    void seedShoppingItem(String name, int quantity, String unit) {
        String json = JsonOutput.toJson([items: [[id: 'seed-1', name: name, quantity: quantity, unit: unit, checked: false]]])
        WebUI.executeJavaScript('localStorage.setItem("shoppingList", arguments[0]);', [json])
    }

    @Given('I remember the active profile')
    void rememberActiveProfile() {
        activeProfileBefore = saved('profiles').activeProfileId
        assert activeProfileBefore : 'Expected an active profile'
    }

    @When('I pick an export file with the shopping item {string} of {int} {string}')
    void pickFileWithItem(String name, int quantity, String unit) {
        List items = [[id: 'imported-1', name: name, quantity: quantity, unit: unit, checked: false]]
        pickFile(exportFile([importedProfile()], 'import-profile', items))
    }

    @When('I pick an export file without profiles')
    void pickFileWithoutProfiles() {
        pickFile(exportFile([], null, []))
    }

    @When('I choose the {string} import mode')
    void chooseMode(String mode) {
        click("import-mode-${mode}")
    }

    @When('I choose to use the imported item when both have it')
    void chooseUseImported() {
        click('import-conflict-use-imported')
    }

    @When('I start the import')
    void startImport() {
        click('import-start')
    }

    @When('I confirm replacing my data')
    void confirmReplace() {
        click('import-overwrite-confirm')
    }

    @When('I cancel replacing my data')
    void cancelReplace() {
        click('import-overwrite-cancel')
    }

    @Then('the import button should be disabled')
    void importDisabled() {
        assert WebUI.waitForElementVisible(Selectors.byTestId('import-start'), TIMEOUT) : 'Expected the import button'
        Boolean disabled = WebUI.executeJavaScript('return document.querySelector(\'[data-testid="import-start"]\').disabled;', [])
        assert disabled : 'The import button should be disabled'
    }

    @Then('the import button should be enabled')
    void importEnabled() {
        Boolean disabled = WebUI.executeJavaScript('return document.querySelector(\'[data-testid="import-start"]\').disabled;', [])
        assert !disabled : 'The import button should be enabled'
    }

    @Then('the replace confirmation should be shown')
    void confirmationShown() {
        assert WebUI.waitForElementVisible(Selectors.byTestId('import-overwrite-dialog'), TIMEOUT) :
            'Expected the replace confirmation'
    }

    @Then('the data should be reported as imported')
    void reportedAsImported() {
        assert WebUI.waitForElementVisible(Selectors.byTestId('import-success'), TIMEOUT) : 'Expected the success message'
    }

    @Then('the data should not be reported as imported')
    void notReportedAsImported() {
        WebUI.delay(1)
        assert WebUI.verifyElementNotPresent(Selectors.byTestId('import-success'), 2, com.kms.katalon.core.model.FailureHandling.OPTIONAL) :
            'The data should not have been imported'
    }

    @Then('the import failed message should say {string}')
    void failedMessage(String expected) {
        TestObject failed = Selectors.byTestId('import-failed')

        assert WebUI.waitForElementVisible(failed, TIMEOUT) : 'Expected the import to fail'
        assert WebUI.getText(failed).contains(expected) :
            "Expected '${expected}' but it was '${WebUI.getText(failed)}'"
    }

    @Then('the shopping list should contain only {string}')
    void shoppingOnly(String name) {
        assert savedShoppingItems()*.name == [name] : "The shopping list was ${savedShoppingItems()*.name}"
    }

    @Then('the shopping list should contain {string} and {string}')
    void shoppingBoth(String first, String second) {
        List names = savedShoppingItems()*.name
        assert names.containsAll([first, second]) : "The shopping list was ${names}"
    }

    @Then('the shopping item {string} should have quantity {int}')
    void shoppingQuantity(String name, int quantity) {
        Map item = savedShoppingItems().find { it.name == name } as Map
        assert item : "No shopping item named ${name}"
        assert (item.quantity as int) == quantity : "${name} has quantity ${item.quantity}"
    }

    @Then('the saved profiles should be only {string}')
    void profilesOnly(String name) {
        assert (saved('profiles').profiles as List)*.name == [name] :
            "The profiles were ${(saved('profiles').profiles as List)*.name}"
    }

    @Then('the active profile should be {string}')
    void activeProfileIs(String id) {
        assert saved('profiles').activeProfileId == id : "The active profile was ${saved('profiles').activeProfileId}"
    }

    @Then('the active profile should not have changed')
    void activeProfileUnchanged() {
        assert saved('profiles').activeProfileId == activeProfileBefore : 'The active profile changed after the merge'
    }

    @Then('the merge summary for {string} should say {string}')
    void mergeSummary(String section, String expected) {
        TestObject line = Selectors.byTestId("import-summary-${section}")

        assert WebUI.waitForElementVisible(line, TIMEOUT) : 'Expected the merge summary'
        assert WebUI.getText(line).contains(expected) : "Expected '${expected}' but it was '${WebUI.getText(line)}'"
    }

    @Then('the conflict choice should be offered with the existing item selected')
    void conflictOffered() {
        assert WebUI.waitForElementVisible(Selectors.byTestId('import-conflict'), TIMEOUT) : 'Expected the conflict choice'
        Boolean checked = WebUI.executeJavaScript(
            'return document.querySelector(\'[data-testid="import-conflict-keep-existing"]\').checked;', [])
        assert checked : 'Keeping the existing item should be selected by default'
    }

    @Then('the conflict choice should not be offered')
    void conflictNotOffered() {
        Boolean present = WebUI.executeJavaScript('return !!document.querySelector(\'[data-testid="import-conflict"]\');', [])
        assert !present : 'The conflict choice should only appear when merging'
    }
}