
package expiration

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.driver.DriverFactory
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import internal.GlobalVariable

import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import java.time.Duration

import org.openqa.selenium.By
import org.openqa.selenium.Keys
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait

class ExpirationSteps {

    private static final String BASE_URL = GlobalVariable.G_APP_URL
    private static final int TIMEOUT = 8

    private boolean browserOpened = false

    private Map<String, String> dates
    private String editedId
    private String expectedDate
    private int originalCount

    private WebDriver driver() {
        DriverFactory.getWebDriver()
    }

    private WebDriverWait waitForUi() {
        new WebDriverWait(driver(), Duration.ofSeconds(TIMEOUT))
    }

    // Locator helpers

    private String testId(String id) {
        "[data-testid='${id}']"
    }

    private TestObject findByTestId(String id) {
        TestObject object = new TestObject("testid-${id}")
        object.addProperty(
            'css',
            ConditionType.EQUALS,
            testId(id)
        )
        return object
    }

    private WebElement visible(String selector) {
        waitForUi().until(
            ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(selector)
            )
        )
    }

    private WebElement visibleByTestId(String id) {
        visible(testId(id))
    }

    private String card(String id) {
        testId("dashboard-product-${id}") + " [data-expiration-status]"
    }

    private void click(String selector) {
        waitForUi().until(
            ExpectedConditions.elementToBeClickable(
                By.cssSelector(selector)
            )
        ).click()
    }

    private void clickByTestId(String id) {
        TestObject object = findByTestId(id)
        WebUI.waitForElementClickable(object, TIMEOUT)
        WebUI.click(object)
    }

    private void fill(String selector, String value) {
        WebElement input = visible(selector)

        input.sendKeys(Keys.chord(Keys.CONTROL, 'a'))
        input.sendKeys(Keys.BACK_SPACE)

        if (value) {
            input.sendKeys(value)
        }
    }

    // Use the native date-input setter to avoid OS/browser date-format differences.
    private void fillDate(String value) {
        WebUI.executeJavaScript('''
            const input = arguments[0];

            Object.getOwnPropertyDescriptor(
                HTMLInputElement.prototype,
                'value'
            ).set.call(input, arguments[1]);

            input.dispatchEvent(new Event('input', { bubbles: true }));
            input.dispatchEvent(new Event('change', { bubbles: true }));
        ''', [visible('#product-expiration'), value])
    }

    private void dashboardReady() {
        visibleByTestId('smart_pantry_dashboard')
        visibleByTestId('expiration-alerts')
    }

    // Test setup

    private void prepare(boolean withProducts) {
        WebUI.openBrowser('')
        browserOpened = true

        WebUI.setViewPortSize(1280, 900)
        WebUI.navigateToUrl(BASE_URL + '/')

        // Only synthetic fixtures in this WebDriver session.
        // Never reuse a personal Chrome profile.

        dates = (Map<String, String>) WebUI.executeJavaScript('''
            const stamp = d =>
                `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;

            const today = new Date();

            const offset = days =>
                new Date(today.getFullYear(), today.getMonth(), today.getDate() + days);

            const dates = {
                expired: stamp(offset(-1)),
                today: stamp(offset(0)),
                tomorrow: stamp(offset(1)),
                later: stamp(offset(7)),
                summer: stamp(new Date(today.getFullYear() + 1, 6, 15))
            };

            const profile = {
                id: 'us30-household',
                name: 'US30 Household',
                servingCount: 2,
                dietaryLifestyle: 'None',
                allergies: [],
                noAllergies: true,
                excludedIngredients: [],
                noExcludedIngredients: true,
                isDefault: true,
                createdAt: today.toISOString(),
                updatedAt: today.toISOString()
            };

            const categories = [
                { id: 'us30-fridge', name: 'Fridge' }
            ];

            const fixtures = [
                ['us30-expired', 'US30 Expired', dates.expired],
                ['us30-today', 'US30 Today', dates.today],
                ['us30-tomorrow', 'US30 Tomorrow', dates.tomorrow],
                ['us30-later', 'US30 Later', dates.later],
                ['us30-none', 'US30 No date', null]
            ];

            const products = arguments[0]
                ? fixtures.map(([id, name, date]) => ({
                    id,
                    name,
                    categoryId: 'us30-fridge',
                    quantity: '2',
                    measurementUnit: 'liters',
                    imageUrl: null,
                    expirationDate: date
                        ? new Date(date + 'T00:00:00').toISOString()
                        : null
                }))
                : [];

            localStorage.setItem(
                'profiles',
                JSON.stringify({
                    profiles: [profile],
                    activeProfileId: profile.id
                })
            );

            localStorage.setItem(
                'pantry',
                JSON.stringify({ products, categories })
            );

            return dates;
        ''', [withProducts])

        WebUI.navigateToUrl(BASE_URL + '/dashboard')
        dashboardReady()
    }

    @Given('US30 has a household with products covering each expiration state')
    void prepareMatrix() {
        prepare(true)
    }

    @Given('US30 has a household with an empty pantry')
    void prepareEmpty() {
        prepare(false)
    }

    // Expiration status assertions

    private void assertStatus(String id, String status) {
        assert visible(card(id)).getAttribute('data-expiration-status') == status :
            "Unexpected expiration state for ${id}"

        assert driver().findElements(
            By.cssSelector(card(id) + ' ' + testId('product-expired'))
        ).size() == (status == 'expired' ? 1 : 0)

        assert driver().findElements(
            By.cssSelector(card(id) + ' ' + testId('product-expiring-soon'))
        ).size() == (status == 'expiring-soon' ? 1 : 0)
    }

    // Product details

    private void openDetails(String id) {
        click(card(id))
        visibleByTestId('product-details-dialog')
    }

    private void closeDetails() {
        click(
            testId('product-details-dialog') +
            " button[data-slot='dialog-close']"
        )

        waitForUi().until(
            ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector(testId('product-details-dialog'))
            )
        )
    }

    @Then('US30 cards and details show the appropriate expiration indicators')
    void checkMatrix() {

        [
            'us30-expired': 'expired',
            'us30-today': 'expiring-soon',
            'us30-tomorrow': 'expiring-soon',
            'us30-later': 'ok',
            'us30-none': 'none'
        ].each { id, status ->
            assertStatus(id, status)
        }

        [
            'us30-expired': 'expired',
            'us30-tomorrow': 'expiring-soon',
            'us30-none': 'none'
        ].each { id, status ->

            openDetails(id)

            assert driver().findElements(
                By.cssSelector(testId('product-details-expired'))
            ).size() == (status == 'expired' ? 1 : 0)

            assert driver().findElements(
                By.cssSelector(testId('product-details-expiring-soon'))
            ).size() == (status == 'expiring-soon' ? 1 : 0)

            if (status == 'none') {
                assert visibleByTestId('product-details-expiration-date').text ==
                    'No expiration date'
            }

            closeDetails()
        }
    }

    // Dashboard alerts

    private List<String> names(String itemId, String nameId) {
        driver().findElements(
            By.cssSelector(testId(itemId) + ' ' + testId(nameId))
        ).collect { it.text }
    }

    @Then('US30 dashboard alerts separate expiring and expired products')
    void checkAlerts() {
        assert names(
            'expiration-alert-item',
            'expiration-alert-name'
        ) == ['US30 Today', 'US30 Tomorrow']

        assert names(
            'expiration-expired-item',
            'expiration-expired-name'
        ) == ['US30 Expired']

        assert driver().findElements(
            By.cssSelector(testId('expiration-alert-date'))
        ).every { it.text.trim() }
    }

    @When('US30 reloads the dashboard')
    void reload() {
        WebUI.refresh()
        dashboardReady()
    }

    // Product creation

    @When('US30 creates a product with a summer expiration date')
    void createProduct() {
        println('[US30] Starting product creation with summer expiration date')

        originalCount = ((Number) WebUI.executeJavaScript(
            "return JSON.parse(localStorage.getItem('pantry')).products.length",
            []
        )).intValue()

        println("[US30] Original product count: ${originalCount}")

        clickByTestId('dashboard-add-product')
        println('[US30] Opened add product dialog')

        fill('#product-name', 'US30 Editable')
        println('[US30] Product name: US30 Editable')

        WebUI.selectOptionByLabel(
            findByTestId('product-category-select'),
            'Fridge',
            false
        )

        println('[US30] Storage category: Fridge')

        fill('#product-quantity', '2')
        println('[US30] Quantity: 2')

        fill('#product-unit', 'liters')
        println('[US30] Measurement unit: liters')

        expectedDate = dates.summer
        println("[US30] Setting summer expiration date: ${expectedDate}")

        fillDate(expectedDate)

        println('[US30] Submitting product form')
        clickByTestId('add-product-save')

        visibleByTestId('dashboard-product-success')
        println('[US30] Product creation success message is visible')

        editedId = (String) WebUI.executeJavaScript(
            """
            return JSON.parse(localStorage.getItem('pantry'))
                .products.find(p => p.name === 'US30 Editable')?.id ?? null
            """,
            []
        )

        println("[US30] Retrieved product ID: ${editedId}")

        assert editedId != null :
            '[US30] Created product was not found in localStorage'

        int newCount = ((Number) WebUI.executeJavaScript(
            "return JSON.parse(localStorage.getItem('pantry')).products.length",
            []
        )).intValue()

        println("[US30] New product count: ${newCount}")

        assert newCount == originalCount + 1 :
            "[US30] Expected ${originalCount + 1} products, but found ${newCount}"

        visible(card(editedId))
        println('[US30] Product card is visible')
        println('[US30] Product creation test completed successfully')
    }

    // Product editing

    private void openEdit() {
        openDetails(editedId)

        clickByTestId('edit-product-button')
        visibleByTestId('edit-product-form')
    }

    private void saveDate() {
        clickByTestId('save-product-button')

        waitForUi().until(
            ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector(testId('edit-product-form'))
            )
        )

        closeDetails()
    }

    @Then('US30 keeps the selected date after reloading')
    void checkDateAfterReload() {
        reload()

        Map snapshot = (Map) WebUI.executeJavaScript('''
            const products = JSON.parse(localStorage.getItem('pantry')).products;
            const product = products.find(p => p.id === arguments[0]);

            const date = product.expirationDate
                ? new Date(product.expirationDate)
                : null;

            return {
                count: products.length,
                date: date
                    ? `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
                    : ''
            };
        ''', [editedId])

        assert snapshot.count == originalCount + 1 :
            'Editing must preserve the product count and identity'

        assert snapshot.date == expectedDate :
            'Persisted calendar date changed after reloading'

        openEdit()

        assert visible('#product-expiration').getAttribute('value') == expectedDate :
            'Editor changed the selected calendar day'

        clickByTestId('cancel-edit-button')
        closeDetails()
    }

    @When('US30 cancels an expiration date change')
    void cancelDate() {
        openEdit()

        fillDate(dates.later)

        clickByTestId('cancel-edit-button')
        closeDetails()
    }

    @When('US30 saves an expired date')
    void saveExpired() {
        openEdit()

        expectedDate = dates.expired
        fillDate(expectedDate)

        saveDate()
    }

    @Then('US30 shows the edited product as expired in its card and alerts')
    void checkEditedExpired() {
        assertStatus(editedId, 'expired')

        assert names(
            'expiration-expired-item',
            'expiration-expired-name'
        ) == ['US30 Editable']

        assert names(
            'expiration-alert-item',
            'expiration-alert-name'
        ).isEmpty()
    }

    @When('US30 removes the expiration date')
    void removeDate() {
        openEdit()

        expectedDate = ''
        fillDate(expectedDate)

        saveDate()
    }

    @Then('US30 shows no expiration warning for the edited product')
    void checkNoDate() {
        assertStatus(editedId, 'none')

        assert visible(
            card(editedId) + ' ' + testId('product-expiration-date')
        ).text == 'No expiration date'

        assert names(
            'expiration-alert-item',
            'expiration-alert-name'
        ).isEmpty()

        assert names(
            'expiration-expired-item',
            'expiration-expired-name'
        ).isEmpty()
    }

    // Cleanup

    @After('@US30')
    void closeBrowser() {
        if (browserOpened) {
            WebUI.closeBrowser()
            browserOpened = false
        }
    }
}
