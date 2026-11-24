
package onboarding

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonSlurper

import io.cucumber.java.en.And
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

class Onboarding {

    private TestObject byTestId(String testId) {
        TestObject object = new TestObject(testId)

        object.addProperty(
            'xpath',
            ConditionType.EQUALS,
            "//*[@data-testid='${testId}']"
        )

        return object
    }

    private def getStoredProfile() {
        def result = WebUI.executeJavaScript("""
            const data = JSON.parse(localStorage.getItem('profiles'));

            if (!data || !Array.isArray(data.profiles)) {
                return null;
            }

            const profile = data.profiles.find(
                profile => profile.id === data.activeProfileId
            );

            return profile ? JSON.stringify(profile) : null;
        """, [])

        assert result != null && result != "null" :
            "Active household profile was not found"

        return new JsonSlurper().parseText(result)
    }

    @Then("I should see the household profile setup before the dashboard")
    def verifyHouseholdProfileSetup() {
        WebUI.verifyElementVisible(byTestId('profile-form-title'))
    }

    @Then("I should see the dashboard")
    def verifyDashboard() {
        WebUI.verifyElementVisible(byTestId('smart_pantry_dashboard'))
    }

    @When("I select {int} servings")
    def selectServings(int servings) {
        WebUI.click(byTestId('serving-count-select'))

        TestObject option = byTestId("serving-count-option-${servings}")

        WebUI.waitForElementVisible(option, 5)
        WebUI.click(option)
    }

    @And("I confirm no excluded ingredients")
    def confirmNoExcludedIngredients() {
        WebUI.click(byTestId('excluded-ingredients-none'))
    }

    @When("I complete the household setup")
    def completeHouseholdSetup() {
        WebUI.click(byTestId('submit-profile-button'))
    }

    @Then("the household profile should have {int} servings")
    def verifyServingCount(int servings) {
        def profile = getStoredProfile()

        int actualServingCount = profile.servingCount.toString().toInteger()

        assert actualServingCount == servings :
            "Expected ${servings} servings, but found ${actualServingCount}"

        println("Verified serving count: ${actualServingCount}")
    }

    @When("I add {string} as a food allergy")
    def addFoodAllergy(String allergy) {
        WebUI.setText(byTestId('allergies-input'), allergy)
        WebUI.click(byTestId('allergies-add'))
    }

    @Then("the household profile should contain the allergy {string}")
    def verifyFoodAllergy(String food) {
        def profile = getStoredProfile()

        assert profile.allergies.contains(food) :
            "Expected allergy '${food}' was not saved"

        println("Verified allergy: ${food}")
    }

    @When("I select {string} as dietary lifestyle")
    def selectDietaryLifestyle(String lifestyle) {
        String option = lifestyle.toLowerCase().replaceAll(/\s+/, '-')

        WebUI.click(byTestId('dietary-lifestyle-select'))

        TestObject lifestyleOption =
            byTestId("dietary-lifestyle-option-${option}")

        WebUI.waitForElementVisible(lifestyleOption, 5)
        WebUI.click(lifestyleOption)
    }

    @Then("the household profile should have {string} dietary lifestyle")
    def verifyDietaryLifestyle(String lifestyle) {
        def profile = getStoredProfile()

        assert profile.dietaryLifestyle == lifestyle :
            "Expected dietary lifestyle '${lifestyle}', but found '${profile.dietaryLifestyle}'"

        println("Verified dietary lifestyle: ${profile.dietaryLifestyle}")
    }

    @Then("the household profile should contain the allergies {string} and {string}")
    def verifyFoodAllergies(String allergy1, String allergy2) {
        def profile = getStoredProfile()

        assert profile.allergies.contains(allergy1) :
            "Expected allergy '${allergy1}' was not found"

        assert profile.allergies.contains(allergy2) :
            "Expected allergy '${allergy2}' was not found"

        println("Verified allergies: ${profile.allergies}")
    }

    @When("I add {string} as an excluded ingredient")
    def addExcludedIngredient(String ingredient) {
        WebUI.setText(byTestId('excluded-ingredients-input'), ingredient)
        WebUI.click(byTestId('excluded-ingredients-add'))
    }

    @Then("the household profile should contain the excluded ingredients {string} and {string}")
    def verifyExcludedIngredients(String ingredient1, String ingredient2) {
        def profile = getStoredProfile()

        assert profile.excludedIngredients.contains(ingredient1) :
            "Expected excluded ingredient '${ingredient1}' was not found"

        assert profile.excludedIngredients.contains(ingredient2) :
            "Expected excluded ingredient '${ingredient2}' was not found"

        println("Verified excluded ingredients: ${profile.excludedIngredients}")
    }

    @Then("the household profile should be saved")
    def verifyHouseholdProfileSaved() {
        def result = WebUI.executeJavaScript("""
            const data = JSON.parse(localStorage.getItem('profiles'));

            return Boolean(
                data &&
                Array.isArray(data.profiles) &&
                data.profiles.length > 0
            );
        """, [])

        assert result == true :
            "Household profile was not saved"

        println("Household profile was successfully saved")
    }

    @And("the household profile should be the active default profile")
    def verifyDefaultProfile() {
        def profile = getStoredProfile()

        assert profile.isDefault == true :
            "Household profile is not marked as the default profile"

        println("Verified that household profile is the default profile")
    }

    @When("I select no food allergies")
    def selectNoFoodAllergies() {
        WebUI.click(byTestId('allergies-none'))
    }

    @Then("the household profile should have no food allergies")
    def verifyNoFoodAllergies() {
        def profile = getStoredProfile()

        assert profile.allergies != null && profile.allergies.isEmpty() :
            "Expected no food allergies, but found: ${profile.allergies}"

        println("Verified that household has no food allergies")
    }

    @When("I enter {string} as the household profile name")
    def enterHouseholdProfileName(String name) {
        WebUI.setText(byTestId('profile-name-input'), name)
    }

    @Then("the household profile should have the name {string}")
    def verifyHouseholdProfileName(String name) {
        def profile = getStoredProfile()

        assert profile.name == name :
            "Expected household profile name '${name}', but found '${profile.name}'"

        println("Verified household profile name: ${profile.name}")
    }

    @Then("the food allergies input should be disabled")
    def verifyAllergiesInputDisabled() {
        TestObject input = byTestId('allergies-input')

        WebUI.verifyElementPresent(input, 5)
        WebUI.verifyElementNotClickable(input)
    }

    @Then("the existing food allergies should be removed")
    def verifyExistingAllergiesRemoved() {
        WebUI.verifyElementNotPresent(
            byTestId('allergies-item-0'),
            5
        )
    }
}
