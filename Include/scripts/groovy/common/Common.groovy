package common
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




class Common {
	@Given("I am a new user")
    def I_am_a_new_user() {
        WebUI.openBrowser('')
        WebUI.navigateToUrl('https://localhost:5173')

        WebUI.executeJavaScript('localStorage.clear();', [])
        WebUI.refresh()
    }
	
	@Given("I am a returning user")
    def I_am_a_returning_user() {
        WebUI.openBrowser('')
        WebUI.navigateToUrl('https://localhost:5173')

       WebUI.executeJavaScript('''
	    const profile = {
	        id: crypto.randomUUID(),
	        name: "My Household",
	        servingCount: 4,
	        dietaryLifestyle: "Vegetarian",
	        allergies: ["peanuts", "shellfish"],
	        noAllergies: false,
	        excludedIngredients: ["mushrooms", "olives"],
	        noExcludedIngredients: false,
	        isDefault: true,
	        createdAt: new Date().toISOString(),
	        updatedAt: new Date().toISOString()
	    };
	
	    localStorage.setItem("profiles", JSON.stringify({
	        profiles: [profile],
	        activeProfileId: profile.id
	    }));
	''', []);

        WebUI.refresh()
    }
	
	@When("I launch the application after onboarding")
    def launch_application_after_onboarding() {
        WebUI.refresh()
    }

    @When("I launch the application for the first time")
    def launch_application() {
        WebUI.refresh()
    }
	
	@When("I am on the dashboard page")
	def I_am_on_the_dashboard_page() { 
		WebUI.navigateToUrl('https://localhost:5173/dashboard')
	
	}
}