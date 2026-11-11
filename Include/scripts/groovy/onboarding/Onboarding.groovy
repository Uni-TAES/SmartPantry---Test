package onboarding

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.And
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.testobject.ConditionType

class Onboarding {

	private def getStoredProfile() {
		def result = WebUI.executeJavaScript("""
        const data = JSON.parse(localStorage.getItem('profiles'));

        const profile = data.profiles.find(
            profile => profile.id === data.activeProfileId
        );

        return JSON.stringify(profile);
    """, [])
	
		println("STORED PROFILE: ${result}")
	
		assert result != null && result != "null" :
			"Active household profile was not found"
	
		return new groovy.json.JsonSlurper().parseText(result)
	}

    @Then("I should see the household profile setup before the dashboard")
    def verifyHouseholdProfileSetup() {
        WebUI.verifyElementVisible(
            findTestObject('Page_Smart Pantry/Onboarding/Page_Smart Pantry/Onboarding Title')
        )
    }

    @Then("I should see the dashboard")
    def I_should_see_the_dashboard() {
        WebUI.verifyElementVisible(
            findTestObject("Page_Smart Pantry/Dashboard/Page_Smart Pantry/Smart Pantry Dashboard")
        )
    }

    @When("I select {int} servings")
	def selectServings(int servings) {
		WebUI.click(findTestObject(
			'Page_Smart Pantry/Onboarding/Page_Smart Pantry/Serving count'
		))
	
		def option = new TestObject("serving-count-${servings}")
		option.addProperty(
			"css",
			ConditionType.EQUALS,
			"[data-testid='serving-count-${servings}']"
		)
	
		WebUI.click(option)
	}

	@And("I confirm no excluded ingredients")
	def confirmNoExcludedIngredients() {
		WebUI.click(
			findTestObject('Page_Smart Pantry/Onboarding/Page_Smart Pantry/Excluded Ingredients None')
		)
	}
	
    @When("I complete the household setup")
    def completeHouseholdSetup() {
        WebUI.click(
            findTestObject(
                'Page_Smart Pantry/Onboarding/Page_Smart Pantry/button_Complete Household Setup'
            )
        )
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
    def I_type_string_as_a_food_alergy(String allergy) {
         WebUI.setText(
	        findTestObject('Page_Smart Pantry/Onboarding/Page_Smart Pantry/Allergies Input'),
	        allergy
	    )
	
	    WebUI.click(
	        findTestObject('Page_Smart Pantry/Onboarding/Page_Smart Pantry/Allergies Add')
	    )
    }

    @Then("the household profile should contain the allergy {string}")
    def verifyFoodAllergy(String food) {
        def profile = getStoredProfile()

        assert profile.allergies.contains(food) :
            "Expected allergy '${food}' was not saved"

        println("Verified allergy: ${food}")
    }

	@When("I select {string} as dietary lifestyle")
	def I_add_string_as_dietary_lifestyle(String lifestyle) {
		WebUI.click(
			findTestObject(
				'Object Repository/Page_Smart Pantry/Onboarding/Page_Smart Pantry/Dietary Lifestyle Select'
			)
		)
	
		def option = new TestObject("dietary-lifestyle-${lifestyle.toLowerCase()}")
		option.addProperty(
			"xpath",
			ConditionType.EQUALS,
			"//*[@data-testid='dietary-lifestyle-${lifestyle.toLowerCase()}']"
		)
	
		WebUI.click(option)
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
        WebUI.setText(
            findTestObject(
                'Object Repository/Page_Smart Pantry/Onboarding/Page_Smart Pantry/Excluded Ingredient Input'
            ),
            ingredient
        )

        WebUI.click(
            findTestObject(
                'Object Repository/Page_Smart Pantry/Onboarding/Page_Smart Pantry/Add Ingredient Button'
            )
        )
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

            return data &&
                   Array.isArray(data.profiles) &&
                   data.profiles.length > 0;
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
		WebUI.click(
			findTestObject('Object Repository/Page_Smart Pantry/Onboarding/Page_Smart Pantry/No Allergies Checkbox')
		)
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
		WebUI.setText(
			findTestObject('Object Repository/Page_Smart Pantry/Onboarding/Page_Smart Pantry/Profile Name'),
			name
		)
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
		def input = findTestObject(
			'Object Repository/Page_Smart Pantry/Onboarding/Page_Smart Pantry/Allergies Input'
		)
	
		WebUI.verifyElementPresent(input, 5)
		WebUI.verifyElementNotClickable(input)
	}
	
	@Then("the existing food allergies should be removed")
	def verifyExistingAllergiesRemoved() {
		def allergy = new TestObject('allergies-item-0')
		allergy.addProperty(
			'xpath',
			ConditionType.EQUALS,
			"//*[@data-testid='allergies-item-0']"
		)
	
		WebUI.verifyElementNotPresent(allergy, 5)
	}
}
