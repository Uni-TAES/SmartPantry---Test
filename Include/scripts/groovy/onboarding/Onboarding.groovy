package onboarding
import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.checkpoint.Checkpoint
import com.kms.katalon.core.checkpoint.CheckpointFactory
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testcase.TestCase
import com.kms.katalon.core.testcase.TestCaseFactory
import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.testdata.TestDataFactory
import com.kms.katalon.core.testobject.ObjectRepository
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import internal.GlobalVariable

import org.openqa.selenium.WebElement
import org.openqa.selenium.WebDriver
import org.openqa.selenium.By

import com.kms.katalon.core.mobile.keyword.internal.MobileDriverFactory
import com.kms.katalon.core.webui.driver.DriverFactory

import com.kms.katalon.core.testobject.RequestObject
import com.kms.katalon.core.testobject.ResponseObject
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObjectProperty

import com.kms.katalon.core.mobile.helper.MobileElementCommonHelper
import com.kms.katalon.core.util.KeywordUtil

import com.kms.katalon.core.webui.exception.WebElementNotFoundException

import io.cucumber.java.en.And
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When



class Onboarding {
	@Then("I should see the household profile setup before the dashboard")
	def verifyHouseholdProfileSetup() {
		WebUI.verifyElementVisible(
			findTestObject('Page_Smart Pantry/h1_Household Profile Setup')
		)
	}
	
	@Then("I should see the dashboard")
	def I_should_see_the_dashboard() { 
		WebUI.verifyElementVisible(findTestObject("Page_Smart Pantry/h1_Dashboard"))
	}
	
	@When("I select {int} servings")
	def selectFourServings(int servings) {
		WebUI.selectOptionByLabel(
			findTestObject('Page_Smart Pantry/Onboarding/Page_Smart Pantry/select_How many people do you cook for'),
			servings.toString(),
			false
		)
	}
	
	@When("I complete the household setup")
	def completeHouseholdSetup() {
		WebUI.click(
			findTestObject('Page_Smart Pantry/Onboarding/Page_Smart Pantry/button_Complete Household Setup')
		)
	}
	
	
	@Then("the household profile should have {int} servings")
	def verifyServingCount(int servings) {
	
	    def result = WebUI.executeJavaScript("""
	        const profile = JSON.parse(
	            localStorage.getItem('householdProfile')
	        );
	
	        return profile ? profile.servingCount : null;
	    """, [])
	
	    assert result != null : "Household profile was not saved"
	
	    int actualServingCount = result.toString().toInteger()
	
	    assert actualServingCount == servings :
	        "Expected ${servings} servings, but found ${actualServingCount}"
	
	    println("Verified serving count: ${actualServingCount}")
	}
	
	@When("I add {string} as a food allergy")
	def I_type_string_as_a_food_alergy(String string) {
	    WebUI.setText(findTestObject('Object Repository/Page_Smart Pantry/Onboarding/Page_Smart Pantry/input_e.g. Peanuts'), string)
		WebUI.click(findTestObject('Object Repository/Page_Smart Pantry/Onboarding/Page_Smart Pantry/button_Add Allergy'))
	}
	
	@Then("the household profile should contain the allergy {string}")
	def verifyFoodAllergy(String food) {
	
		def result = WebUI.executeJavaScript("""
        const profile = JSON.parse(
            localStorage.getItem('householdProfile')
        );

        return profile ? profile.allergies.includes('${food}') : false;
    """, [])
	
		assert result == true :
			"Expected allergy '${food}' was not saved"
	}
	
	@When("I add {string} as dietary lifestyle")
	def I_add_string_as_dietary_lifestyle(String string) { 
		WebUI.selectOptionByLabel(
			findTestObject('Object Repository/Page_Smart Pantry/Onboarding/Page_Smart Pantry/select_Select dietary lifestyle'),
			string,
			false
		)
	}
	
	@Then("the household profile should have {string} dietary lifestyle")
	def verifyDietaryLifestyle(String lifestyle) {
		def result = WebUI.executeJavaScript("""
        const profile = JSON.parse(localStorage.getItem('householdProfile'));
        return profile ? profile.dietaryLifestyle : null;
    """, [])
	
		assert result == lifestyle :
			"Expected dietary lifestyle '${lifestyle}', but found '${result}'"
	
		println("Verified dietary lifestyle: ${result}")
	}
	
	@Then("the household profile should contain the allergies {string} and {string}")
	def verifyFoodAllergies(String allergy1, String allergy2) {
		def result = WebUI.executeJavaScript("""
        const profile = JSON.parse(localStorage.getItem('householdProfile'));
        return profile ? JSON.stringify(profile.allergies) : null;
    """, [])
	
		assert result != null : "Household profile was not saved"
	
		def allergies = new groovy.json.JsonSlurper().parseText(result)
	
		assert allergies.contains(allergy1) :
			"Expected allergy '${allergy1}' was not found"
	
		assert allergies.contains(allergy2) :
			"Expected allergy '${allergy2}' was not found"
	
		println("Verified allergies: ${allergies}")
	}
	
	
	@When("I add {string} as an excluded ingredient")
	def addExcludedIngredient(String ingredient) {
		WebUI.setText(
			findTestObject('Object Repository/Page_Smart Pantry/Onboarding/Page_Smart Pantry/input_e.g. Mushrooms'),ingredient
		)
	
		WebUI.click(
			
	findTestObject('Object Repository/Page_Smart Pantry/Onboarding/Page_Smart Pantry/button_Add Ingredient')	)
	}
	 
	@Then("the household profile should contain the excluded ingredients {string} and {string}")
	def verifyExcludedIngredients(String ingredient1, String ingredient2) {
		def result = WebUI.executeJavaScript("""
        const profile = JSON.parse(localStorage.getItem('householdProfile'));
        return profile ? JSON.stringify(profile.excludedIngredients) : null;
    """, [])
	
		assert result != null : "Household profile was not saved"
	
		def ingredients = new groovy.json.JsonSlurper().parseText(result)
	
		assert ingredients.contains(ingredient1) :
			"Expected excluded ingredient '${ingredient1}' was not found"
	
		assert ingredients.contains(ingredient2) :
			"Expected excluded ingredient '${ingredient2}' was not found"
	
		println("Verified excluded ingredients: ${ingredients}")
	}
	
	
	@Then("the household profile should be saved")
	def verifyHouseholdProfileSaved() {
		def result = WebUI.executeJavaScript("""
        return localStorage.getItem('householdProfile');
    """, [])
	
		assert result != null :
			"Household profile was not saved"
	
		println("Household profile was successfully saved")
	}
	
	@And("the household profile should be the active default profile")
	def verifyDefaultProfile() {
		def result = WebUI.executeJavaScript("""
        const profile = JSON.parse(localStorage.getItem('householdProfile'));
        return profile ? profile.isDefault : null;
    """, [])
	
		assert result == true :
			"Household profile is not marked as the default profile"
	
		println("Verified that household profile is the default profile")
	}
	
}