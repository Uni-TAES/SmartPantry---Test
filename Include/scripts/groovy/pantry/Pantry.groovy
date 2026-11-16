package pantry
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



class Pantry {
	
	private TestObject getByTestId(String testId) {
		TestObject element = new TestObject(testId)

		element.addProperty(
			'css',
			ConditionType.EQUALS,
			"[data-testid='${testId}']"
		)

		return element
	}

	
	@When('I enter the storage location {string}')
	def enterStorageLocation(String location) {
		TestObject storageInput = getByTestId('barcode-storage')
	
		WebUI.waitForElementVisible(storageInput, 10)
		WebUI.setText(storageInput, location)
	}
	
	
	@When('I add the scanned product to the pantry')
	def addScannedProductToPantry() {
		TestObject addButton = getByTestId('confirm-add-barcode-product')
	
		WebUI.waitForElementClickable(addButton, 10)
		WebUI.click(addButton)
	}
	
	@Then('the product {string} should be added to the pantry')
	def verifyProductAddedToPantry(String productName) {
		List<WebElement> products = WebUI.findWebElements(
			getByTestId('pantry-product-name'),
			10
		)
	
		boolean productFound = products.any {
			it.getText().trim() == productName
		}
	
		WebUI.verifyEqual(productFound, true)
	}
	
	@When('I enter the quantity {string}')
	def enterQuantity(String quantity) {
		TestObject quantityInput = getByTestId('barcode-quantity')
	
		WebUI.waitForElementVisible(quantityInput, 10)
		WebUI.setText(quantityInput, quantity)
	}
	
	@When('I enter the measurement unit {string}')
	def enterMeasurementUnit(String unit) {
		TestObject unitInput = getByTestId('barcode-unit')
	
		WebUI.waitForElementVisible(unitInput, 10)
		WebUI.setText(unitInput, unit)
	}

 
}