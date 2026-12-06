package importValidation

import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput

import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import selectors.Selectors
import internal.GlobalVariable

class ImportValidationSteps {

    private static final int TIMEOUT = 10

    private String profilesBefore

    private Map validExport() {
        String now = new Date().toInstant().toString()

        Map profile = [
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

        return [
            schema: 'smartpantry-export',
            version: 1,
            exportedAt: now,
            data: [
                profiles: [items: [profile], activeProfileId: 'import-profile'],
                pantry: [products: [], categories: []],
                shoppingList: [items: []],
                recipeBook: [recipes: [], collections: []]
            ]
        ]
    }

    private void pickFile(String fileName, String content) {
        WebUI.executeJavaScript('''
            const input = document.querySelector('[data-testid="import-file-input"]');
            const file = new File([arguments[0]], arguments[1], { type: 'application/json' });
            const transfer = new DataTransfer();
            transfer.items.add(file);
            input.files = transfer.files;
            input.dispatchEvent(new Event('change', { bubbles: true }));
        ''', [content, fileName])
    }
	
	@When('I open the data import settings')
	void openDataImportSettings() {
		WebUI.navigateToUrl(GlobalVariable.G_APP_URL + '/settings')

		assert WebUI.waitForElementVisible(Selectors.byTestId('import-button'), TIMEOUT) :
			'Expected the import button on the settings page'
	}

    @When('I pick a valid SmartPantry export file')
    void pickValidFile() {
        pickFile('smartpantry-export.json', JsonOutput.toJson(validExport()))
    }

    @When('I pick a file that is not valid JSON')
    void pickInvalidJson() {
        pickFile('broken.json', 'this is not json')
    }

    @When('I pick a JSON file that is not a SmartPantry export')
    void pickOtherJson() {
        pickFile('other.json', JsonOutput.toJson([hello: 'world']))
    }

    @When('I pick an export file from a newer version of SmartPantry')
    void pickNewerVersion() {
        Map payload = validExport()
        payload.version = 99
        pickFile('newer.json', JsonOutput.toJson(payload))
    }

    @When('I pick an export file whose active profile is missing')
    void pickMissingActiveProfile() {
        Map payload = validExport()
        payload.data.profiles.activeProfileId = 'ghost-profile'
        pickFile('missing-active.json', JsonOutput.toJson(payload))
    }

    @Given('I remember the saved profiles')
    void rememberProfiles() {
        profilesBefore = WebUI.executeJavaScript('return localStorage.getItem("profiles");', [])
        assert profilesBefore : 'Expected saved profiles in localStorage'
    }

    @Then('the import file should be accepted as valid')
    void importAccepted() {
        assert WebUI.waitForElementVisible(Selectors.byTestId('import-valid'), TIMEOUT) :
            'Expected the valid file message'
    }

    @Then('the import error should say {string}')
    void importErrorSays(String expected) {
        TestObject error = Selectors.byTestId('import-error')

        assert WebUI.waitForElementVisible(error, TIMEOUT) : 'Expected an import error'
        assert WebUI.getText(error).contains(expected) :
            "Expected the error to contain '${expected}' but it was '${WebUI.getText(error)}'"
    }

    @Then('the saved profiles should not have changed')
    void profilesUnchanged() {
        String after = WebUI.executeJavaScript('return localStorage.getItem("profiles");', [])
        assert after == profilesBefore : 'The saved profiles changed after a rejected file'
    }

    @After('@US63')
    void closeBrowser() {
        try {
            WebUI.closeBrowser()
        } catch (Exception ignored) {
        }
    }
}