package profileDeletion

import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.model.FailureHandling

import io.cucumber.java.en.And
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import groovy.json.JsonOutput

class ProfileDeletion {

    static final String BASE_URL = 'http://localhost:5173'
    static final String PROFILE_ID_1 = 'profile-123'
    static final String PROFILE_ID_2 = 'profile-456'

    // Cria um perfil de teste
    def createProfile(String id, String name, boolean isDefault) {

        def now = new Date().toInstant().toString()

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

    // Cria os perfis no localStorage
    def prepareProfiles(boolean multiple) {

        def profiles = [
            createProfile(PROFILE_ID_1, 'My Household', true)
        ]

        if (multiple) {
            profiles.add(
                createProfile(PROFILE_ID_2, 'Second Household', false)
            )
        }

        def data = [
            profiles: profiles,
            activeProfileId: PROFILE_ID_1
        ]

        String json = JsonOutput.toJson(data)

        WebUI.executeJavaScript(
            "localStorage.setItem('profiles', ${JsonOutput.toJson(json)})",
            null
        )

        WebUI.navigateToUrl(BASE_URL + '/dashboard')
        WebUI.waitForPageLoad(10)

        WebUI.waitForElementVisible(
            findByCss('.profile-circle'),
            10
        )
    }

    // Cria um TestObject através de CSS
    TestObject findByCss(String selector) {

        TestObject object = new TestObject()

        object.addProperty(
            'css',
            ConditionType.EQUALS,
            selector
        )

        return object
    }

    // Abre o browser
    def startTest(boolean multiple) {

        WebUI.openBrowser('')
        WebUI.navigateToUrl(BASE_URL)
        WebUI.waitForPageLoad(10)

        prepareProfiles(multiple)
    }

    // GIVEN: dois perfis existentes
    @Given("I am a user with multiple household profiles")
    def userWithMultipleProfiles() {
        startTest(true)
    }

    // GIVEN: um perfil existente
    @Given("I am a user with an existing household profile")
    def userWithExistingProfile() {
        startTest(false)
    }

    // AND: um perfil está ativo
    @And("one household profile is active")
    def oneProfileIsActive() {

        def activeId = WebUI.executeJavaScript(
            "return JSON.parse(localStorage.getItem('profiles')).activeProfileId",
            null
        )

        assert activeId == PROFILE_ID_1:
            "Expected ${PROFILE_ID_1} to be active, but got ${activeId}"
    }

    // WHEN: abre o menu do perfil
    @When("I open the profile menu")
    def openProfileMenu() {

        WebUI.click(
            findByCss('.profile-circle')
        )
    }

    // WHEN: clica no botão eliminar
    @And("I click on the delete button")
    def clickDeleteButton() {

        WebUI.waitForElementVisible(
            findByCss('.btn-delete'),
            5
        )

        WebUI.click(
            findByCss('.btn-delete')
        )
    }

    @And("I confirm the deletion")
		def confirmDeletion() {
		
		    WebUI.waitForAlert(5)
		    WebUI.acceptAlert()
		
		    if (WebUI.waitForAlert(3, FailureHandling.OPTIONAL)) {
		        WebUI.acceptAlert()
		    }
		}

    // THEN: verifica a confirmação
    @Then("a confirmation dialog should be displayed")
		def verifyConfirmationDialog() {
		
		    WebUI.waitForAlert(5)
		
		    WebUI.dismissAlert()
		
		    WebUI.closeBrowser()
		}

    // WHEN: elimina diretamente o perfil ativo
    @When("I delete the active household profile")
    def deleteActiveProfile() {

        WebUI.click(
            findByCss('.profile-circle')
        )

        WebUI.waitForElementVisible(
            findByCss('.btn-delete'),
            5
        )

        WebUI.click(
            findByCss('.btn-delete')
        )
    }

    // THEN: verifica se o perfil foi eliminado
    @Then("the selected household profile should no longer be displayed")
    def verifyProfileDeleted() {

        def remainingProfiles = WebUI.executeJavaScript(
            "return JSON.parse(localStorage.getItem('profiles')).profiles",
            null
        )

        assert remainingProfiles.size() == 1:
            'Expected one remaining profile'

        assert remainingProfiles[0].id == PROFILE_ID_2:
            'Expected Second Household to remain'

        WebUI.closeBrowser()
    }

    // THEN: verifica se outro perfil ficou ativo
    @Then("another available household profile should become active")
    def verifyAnotherProfileIsActive() {

        def activeId = WebUI.executeJavaScript(
            "return JSON.parse(localStorage.getItem('profiles')).activeProfileId",
            null
        )

        assert activeId == PROFILE_ID_2:
            "Expected ${PROFILE_ID_2} to become active, but got ${activeId}"

        def remainingProfiles = WebUI.executeJavaScript(
            "return JSON.parse(localStorage.getItem('profiles')).profiles.length",
            null
        )

        assert remainingProfiles == 1:
            'Expected exactly one remaining profile'

        WebUI.closeBrowser()
    }
}