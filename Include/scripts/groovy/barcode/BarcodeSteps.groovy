package barcode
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
import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.util.KeywordUtil
import java.nio.file.Paths


class BarcodeSteps {

	private TestObject byTestId(String testId) {
		TestObject object = new TestObject(testId)

		object.addProperty(
			'data-testid',
			ConditionType.EQUALS,
			testId
		)

		return object
	}

	@Given("I open the browser with barcode image {string}")
	def prepareBrowserWithBarcodeImage(String relativePath) {
	    String projectDir = RunConfiguration.getProjectDir()
	    String y4mPath = Paths.get(projectDir, relativePath).toAbsolutePath().toString()
	    y4mPath = y4mPath.replace("\\", "/")
	
	    KeywordUtil.logInfo("Preparing fake camera with: " + y4mPath)
	
	    List<String> chromeArgs = [
	        "--use-fake-ui-for-media-stream",
	        "--use-fake-device-for-media-stream",
	        "--use-file-for-fake-video-capture=" + y4mPath,
	        "--ignore-certificate-errors",
	        "--allow-insecure-localhost"
	    ]
	
	    RunConfiguration.setWebDriverPreferencesProperty("args", chromeArgs)
	    RunConfiguration.setWebDriverPreferencesProperty("acceptInsecureCerts", true)
	}
	
	
	@When("I navigate to the Pantry page")
	def navigateToPantry() {
		WebUI.navigateToUrl('https://localhost:5173/pantry')
	}

	@When("I open the add product menu")
	def openAddProductMenu() {
		TestObject fabButton = byTestId('toggle-add-product-menu')

		WebUI.waitForElementClickable(fabButton, 10)
		WebUI.click(fabButton)

		WebUI.waitForElementVisible(
			byTestId('add-product-menu'),
			5
		)
	}

	@When("I select Scan barcode")
	def selectScanBarcode() {
		TestObject scanBarcodeButton = byTestId('add-product-barcode')

		WebUI.waitForElementClickable(scanBarcodeButton, 5)
		WebUI.click(scanBarcodeButton)
	}

	@Then("the barcode scanner should be visible")
	def verifyBarcodeScannerVisible() {
		WebUI.verifyElementVisible(
			byTestId('barcode-scanner-target')
		)
	}
	
	@Then("the product scanned should match {string}")
	def the_product_matches(String product) {
	    TestObject productBrand = byTestId('product-brand')
	    
	    WebUI.waitForElementVisible(productBrand, 10)
	    WebUI.verifyElementText(productBrand, product)
	}
	
	@Then('no product confirmation should be displayed')
	def verifyNoProductConfirmation() {
		WebUI.verifyElementNotPresent(
			byTestId('product-confirmation'),
			5
		)
	}
	
	@When('I confirm the scanned product')
	def confirmScannedProduct() {
		WebUI.waitForElementClickable(
			byTestId('confirm-product'),
			10
		)

		WebUI.click(byTestId('confirm-product'))
	}
	
	
	@Then('the product not found message should be displayed')
	def verifyProductNotFound() {
		WebUI.verifyElementVisible(
			byTestId('product-not-found')
		)
	}
	
	
}
